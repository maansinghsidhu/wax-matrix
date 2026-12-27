package com.northfield.waxmatrix.data.sync

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.waxmatrix.BuildConfig
import com.northfield.waxmatrix.data.local.PreferencesStore
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.DeadwaxScanResult
import com.northfield.waxmatrix.domain.GoldmineGrade
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncUiState(
    val isFirebaseReady: Boolean = false,
    val signedInEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val statusMessage: String? = null,
)

interface CloudCrateSyncRepository {
    val state: StateFlow<CloudSyncUiState>
    suspend fun refreshAuthState()
    suspend fun signInWithGoogle(activityContext: Context): Result<String>
    suspend fun signOut()
    suspend fun syncCrate(localRecords: List<CrateRecord>): Result<List<CrateRecord>>
    suspend fun logAiScanHistory(scanResult: DeadwaxScanResult)
    fun clearStatusMessage()
}

class FirebaseCloudCrateSyncRepository(
    private val context: Context,
    private val preferencesStore: PreferencesStore,
) : CloudCrateSyncRepository {

    private val _state = MutableStateFlow(CloudSyncUiState())
    override val state: StateFlow<CloudSyncUiState> = _state.asStateFlow()

    override suspend fun refreshAuthState() {
        val prefs = preferencesStore.snapshot()
        val firebaseReady = isFirebaseConfigured()
        val currentEmail = if (firebaseReady) {
            runCatching { tenantAuth().currentUser?.email }.getOrNull()
        } else {
            null
        }
        _state.update {
            it.copy(
                isFirebaseReady = firebaseReady,
                signedInEmail = currentEmail ?: prefs.lastSyncedEmail,
                lastSyncEpochMs = prefs.lastCloudSyncEpochMs,
            )
        }
    }

    override suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            val msg = "Firebase cloud sync is disabled in offline/unprovisioned preview builds."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            val msg = "Google OAuth Web Client ID is not configured yet for this tenant."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        return@withContext runCatching {
            val webClientId = context.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = withContext(Dispatchers.Main) {
                credentialManager.getCredential(activityContext, request)
            }
            val googleIdCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
            val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email ?: googleIdCred.id
            val now = System.currentTimeMillis()
            preferencesStore.updateCloudSyncMeta(email, now)
            _state.update {
                it.copy(
                    isFirebaseReady = true,
                    signedInEmail = email,
                    lastSyncEpochMs = now,
                    statusMessage = "Signed in as $email (Tenant ${BuildConfig.FIREBASE_TENANT_ID}).",
                )
            }
            email
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = "Google Sign-In canceled or unavailable: ${err.localizedMessage ?: "retry"}") }
        }
    }

    override suspend fun signOut() {
        withContext(Dispatchers.IO) {
            if (isFirebaseConfigured()) {
                runCatching { tenantAuth().signOut() }
            }
            preferencesStore.updateCloudSyncMeta(null, 0L)
            _state.update {
                it.copy(
                    signedInEmail = null,
                    lastSyncEpochMs = 0L,
                    statusMessage = "Signed out of Cloud Crate Sync.",
                )
            }
        }
    }

    override suspend fun syncCrate(localRecords: List<CrateRecord>): Result<List<CrateRecord>> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            val msg = "Cloud sync requires Firebase configuration; local Room vault remains active."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }
        val uid = runCatching { tenantAuth().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            val msg = "Sign in with Google first to sync your crate across devices."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        _state.update { it.copy(isSyncing = true, statusMessage = null) }
        return@withContext runCatching {
            val db = namedFirestore()
            val collectionRef = db.collection("users")
                .document(uid)
                .collection("records")
                .document("crate")
                .collection("items")

            val remoteByKey = fetchRemoteRecords(collectionRef.get().await().documents)
            val merged = mergeRecords(remoteByKey, localRecords)
            uploadMergedRecords(collectionRef, merged)

            val now = System.currentTimeMillis()
            preferencesStore.updateCloudSyncMeta(tenantAuth().currentUser?.email, now)
            _state.update {
                it.copy(
                    isSyncing = false,
                    lastSyncEpochMs = now,
                    statusMessage = "Synced ${merged.size} pressings to Cloud Crate (${BuildConfig.FIRESTORE_DATABASE_ID}).",
                )
            }
            merged.values.toList()
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Cloud sync failed: ${err.localizedMessage ?: "network error"}",
                )
            }
        }
    }

    override suspend fun logAiScanHistory(scanResult: DeadwaxScanResult) {
        withContext(Dispatchers.IO) {
            if (!isFirebaseConfigured()) return@withContext
            val uid = runCatching { tenantAuth().currentUser?.uid }.getOrNull() ?: return@withContext
            runCatching {
                val doc = namedFirestore()
                    .collection("users")
                    .document(uid)
                    .collection("ai_history")
                    .document("${System.currentTimeMillis()}")
                doc.set(
                    mapOf(
                        "sideAMatrix" to scanResult.sideAMatrix,
                        "pressingPlant" to scanResult.pressingPlant,
                        "confidencePercent" to scanResult.confidencePercent,
                        "sourceLabel" to scanResult.sourceLabel,
                        "createdAtEpochMs" to System.currentTimeMillis(),
                    ),
                ).await()
            }
        }
    }

    override fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    private fun isFirebaseConfigured(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth =
        FirebaseAuth.getInstance().apply { setTenantId(BuildConfig.FIREBASE_TENANT_ID) }

    private fun namedFirestore(): FirebaseFirestore =
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)

    private fun syncKey(artist: String, album: String, catalog: String): String =
        "${artist.lowercase()}_${album.lowercase()}_${catalog.lowercase()}"
            .replace(Regex("""[^a-z0-9_]+"""), "_")
            .trim('_')
            .take(80)
            .ifBlank { "record_${System.currentTimeMillis()}" }

    private fun fetchRemoteRecords(
        docs: List<com.google.firebase.firestore.DocumentSnapshot>,
    ): Map<String, CrateRecord> {
        val remoteByKey = mutableMapOf<String, CrateRecord>()
        for (doc in docs) {
            val artist = doc.getString("artist").orEmpty()
            val album = doc.getString("albumTitle").orEmpty()
            if (artist.isBlank() && album.isBlank()) continue
            val key = syncKey(artist, album, doc.getString("catalogNumber").orEmpty())
            remoteByKey[key] = CrateRecord(
                id = doc.getLong("localId") ?: 0L,
                artist = artist,
                albumTitle = album,
                catalogNumber = doc.getString("catalogNumber").orEmpty(),
                sideAMatrix = doc.getString("sideAMatrix").orEmpty(),
                sideBMatrix = doc.getString("sideBMatrix").orEmpty(),
                pressingPlant = doc.getString("pressingPlant").orEmpty(),
                engineer = doc.getString("engineer").orEmpty(),
                eraEstimate = doc.getString("eraEstimate").orEmpty(),
                ringProfile = PressingRingProfile.entries.firstOrNull {
                    it.name == doc.getString("ringProfile")
                } ?: PressingRingProfile.CAPITOL_SCRANTON,
                pressingVerdict = PressingVerdict.entries.firstOrNull {
                    it.name == doc.getString("pressingVerdict")
                } ?: PressingVerdict.UNCONFIRMED,
                mediaGrade = GoldmineGrade.fromCode(doc.getString("mediaGrade").orEmpty()),
                sleeveGrade = GoldmineGrade.fromCode(doc.getString("sleeveGrade").orEmpty()),
                baseMintValueUsd = doc.getDouble("baseMintValueUsd") ?: 30.0,
                estimatedValueUsd = doc.getDouble("estimatedValueUsd") ?: 15.0,
                notes = doc.getString("notes").orEmpty(),
                isNowSpinning = doc.getBoolean("isNowSpinning") ?: false,
                updatedAtEpochMs = doc.getLong("updatedAtEpochMs") ?: 0L,
            )
        }
        return remoteByKey
    }

    private fun mergeRecords(
        remoteByKey: Map<String, CrateRecord>,
        localRecords: List<CrateRecord>,
    ): Map<String, CrateRecord> {
        val merged = LinkedHashMap<String, CrateRecord>()
        remoteByKey.forEach { (k, v) -> merged[k] = v }
        for (local in localRecords) {
            val key = syncKey(local.artist, local.albumTitle, local.catalogNumber)
            val existing = merged[key]
            if (existing == null || local.updatedAtEpochMs >= existing.updatedAtEpochMs) {
                merged[key] = local
            }
        }
        return merged
    }

    private suspend fun uploadMergedRecords(
        collectionRef: com.google.firebase.firestore.CollectionReference,
        merged: Map<String, CrateRecord>,
    ) {
        for ((key, record) in merged) {
            val payload = hashMapOf(
                "localId" to record.id,
                "artist" to record.artist,
                "albumTitle" to record.albumTitle,
                "catalogNumber" to record.catalogNumber,
                "sideAMatrix" to record.sideAMatrix,
                "sideBMatrix" to record.sideBMatrix,
                "pressingPlant" to record.pressingPlant,
                "engineer" to record.engineer,
                "eraEstimate" to record.eraEstimate,
                "ringProfile" to record.ringProfile.name,
                "pressingVerdict" to record.pressingVerdict.name,
                "mediaGrade" to record.mediaGrade.code,
                "sleeveGrade" to record.sleeveGrade.code,
                "baseMintValueUsd" to record.baseMintValueUsd,
                "estimatedValueUsd" to record.estimatedValueUsd,
                "notes" to record.notes,
                "isNowSpinning" to record.isNowSpinning,
                "updatedAtEpochMs" to record.updatedAtEpochMs,
            )
            collectionRef.document(key).set(payload, SetOptions.merge()).await()
        }
    }
}
