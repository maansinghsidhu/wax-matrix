package com.northfield.waxmatrix.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.northfield.waxmatrix.domain.PressingRingProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class WaxPreferences(
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val activeBillingProductId: String? = null,
    val selectedRingProfile: PressingRingProfile = PressingRingProfile.CAPITOL_SCRANTON,
    val lastSyncedEmail: String? = null,
    val lastCloudSyncEpochMs: Long = 0L,
    val nowSpinningTitle: String = "No record pinned",
    val nowSpinningMeta: String = "Decode a deadwax matrix to pin",
    val crateTotalValueUsd: Double = 0.0,
    val crateCount: Int = 0,
)

class PreferencesStore(context: Context) {

    private val dataStore: DataStore<Preferences> = getOrCreateDataStore(context.applicationContext)

    private object Keys {
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
        val ACTIVE_PRODUCT_ID = stringPreferencesKey("active_product_id")
        val SELECTED_RING = stringPreferencesKey("selected_ring")
        val LAST_SYNCED_EMAIL = stringPreferencesKey("last_synced_email")
        val LAST_SYNC_EPOCH = longPreferencesKey("last_sync_epoch")
        val WIDGET_NOW_TITLE = stringPreferencesKey("widget_now_title")
        val WIDGET_NOW_META = stringPreferencesKey("widget_now_meta")
        val WIDGET_CRATE_VALUE = doublePreferencesKey("widget_crate_value")
        val WIDGET_CRATE_COUNT = intPreferencesKey("widget_crate_count")
    }

    val preferencesFlow: Flow<WaxPreferences> = dataStore.data
        .map { prefs -> mapPrefs(prefs) }
        .catch { emit(WaxPreferences()) }
        .flowOn(Dispatchers.IO)

    suspend fun snapshot(): WaxPreferences = withContext(Dispatchers.IO) {
        runCatching { mapPrefs(dataStore.data.first()) }.getOrDefault(WaxPreferences())
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setActiveBillingProductId(productId: String?) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                if (productId == null) {
                    it.remove(Keys.ACTIVE_PRODUCT_ID)
                } else {
                    it[Keys.ACTIVE_PRODUCT_ID] = productId
                }
            }
        }
    }

    suspend fun setSelectedRingProfile(profile: PressingRingProfile) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[Keys.SELECTED_RING] = profile.name }
        }
    }

    suspend fun updateCloudSyncMeta(email: String?, syncEpochMs: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                if (email == null) {
                    it.remove(Keys.LAST_SYNCED_EMAIL)
                } else {
                    it[Keys.LAST_SYNCED_EMAIL] = email
                }
                it[Keys.LAST_SYNC_EPOCH] = syncEpochMs
            }
        }
    }

    suspend fun updateWidgetSnapshot(
        nowTitle: String,
        nowMeta: String,
        crateTotalUsd: Double,
        crateCount: Int,
    ) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[Keys.WIDGET_NOW_TITLE] = nowTitle
                it[Keys.WIDGET_NOW_META] = nowMeta
                it[Keys.WIDGET_CRATE_VALUE] = crateTotalUsd
                it[Keys.WIDGET_CRATE_COUNT] = crateCount
            }
        }
    }

    private fun mapPrefs(prefs: Preferences): WaxPreferences = WaxPreferences(
        useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
        debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
        activeBillingProductId = prefs[Keys.ACTIVE_PRODUCT_ID],
        selectedRingProfile = PressingRingProfile.entries
            .firstOrNull { it.name == prefs[Keys.SELECTED_RING] }
            ?: PressingRingProfile.CAPITOL_SCRANTON,
        lastSyncedEmail = prefs[Keys.LAST_SYNCED_EMAIL],
        lastCloudSyncEpochMs = prefs[Keys.LAST_SYNC_EPOCH] ?: 0L,
        nowSpinningTitle = prefs[Keys.WIDGET_NOW_TITLE] ?: "No record pinned",
        nowSpinningMeta = prefs[Keys.WIDGET_NOW_META] ?: "Decode a deadwax matrix to pin",
        crateTotalValueUsd = prefs[Keys.WIDGET_CRATE_VALUE] ?: 0.0,
        crateCount = prefs[Keys.WIDGET_CRATE_COUNT] ?: 0,
    )

    companion object {
        private val stores = ConcurrentHashMap<String, DataStore<Preferences>>()

        private fun getOrCreateDataStore(appContext: Context): DataStore<Preferences> {
            val file = appContext.preferencesDataStoreFile("wax_matrix_prefs")
            return stores.computeIfAbsent(file.canonicalPath) {
                PreferenceDataStoreFactory.create(produceFile = { file })
            }
        }
    }
}
