package com.northfield.waxmatrix.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.northfield.waxmatrix.AppContainer
import com.northfield.waxmatrix.data.ai.DeadwaxAiRepository
import com.northfield.waxmatrix.data.billing.BillingRepository
import com.northfield.waxmatrix.data.billing.BillingUiState
import com.northfield.waxmatrix.data.export.PdfAppraisalGenerator
import com.northfield.waxmatrix.data.local.CrateRecordDao
import com.northfield.waxmatrix.data.local.CrateRecordEntity
import com.northfield.waxmatrix.data.local.PreferencesStore
import com.northfield.waxmatrix.data.local.WaxPreferences
import com.northfield.waxmatrix.data.sync.CloudCrateSyncRepository
import com.northfield.waxmatrix.data.sync.CloudSyncUiState
import com.northfield.waxmatrix.domain.CrateAnalytics
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.CrateSanitizer
import com.northfield.waxmatrix.domain.CrateValuationCalculator
import com.northfield.waxmatrix.domain.DeadwaxMatrixParser
import com.northfield.waxmatrix.domain.DeadwaxScanResult
import com.northfield.waxmatrix.domain.GoldmineGradingEngine
import com.northfield.waxmatrix.domain.GoldmineResult
import com.northfield.waxmatrix.domain.MatrixParseResult
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict
import com.northfield.waxmatrix.domain.VinylDefect
import com.northfield.waxmatrix.ui.components.WaxDestination
import com.northfield.waxmatrix.widget.NowSpinningGlanceWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class MatrixDeckUiState(
    val artist: String = "",
    val albumTitle: String = "",
    val sideAInput: String = "",
    val sideBInput: String = "",
    val selectedRing: PressingRingProfile = PressingRingProfile.CAPITOL_SCRANTON,
    val parseResult: MatrixParseResult = DeadwaxMatrixParser.parse("", "", PressingRingProfile.CAPITOL_SCRANTON),
)

data class GoldmineLabUiState(
    val baseMintValueInput: String = "60",
    val selectedDefects: Set<VinylDefect> = emptySet(),
    val gradeResult: GoldmineResult = GoldmineGradingEngine.evaluate(emptySet(), 60.0),
    val selectedPhotoUri: Uri? = null,
    val isScanningAi: Boolean = false,
    val aiScanResult: DeadwaxScanResult? = null,
    val aiError: String? = null,
)

data class CrateVaultUiState(
    val searchQuery: String = "",
    val verdictFilter: PressingVerdict? = null,
    val records: List<CrateRecord> = emptyList(),
    val analytics: CrateAnalytics = CrateValuationCalculator.summarize(emptyList()),
    val pendingDeleteRecord: CrateRecord? = null,
    val lastGeneratedPdfUri: Uri? = null,
    val lastGeneratedCsvUri: Uri? = null,
    val plainTextExportPreview: String? = null,
)

data class WaxMatrixUiState(
    val currentDestination: WaxDestination = WaxDestination.DECK,
    val showSettingsSheet: Boolean = false,
    val preferences: WaxPreferences = WaxPreferences(),
    val deck: MatrixDeckUiState = MatrixDeckUiState(),
    val lab: GoldmineLabUiState = GoldmineLabUiState(),
    val vault: CrateVaultUiState = CrateVaultUiState(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncUiState = CloudSyncUiState(),
    val bannerMessage: String? = null,
)

class WaxMatrixViewModel(
    private val dao: CrateRecordDao,
    private val preferencesStore: PreferencesStore,
    private val billingRepository: BillingRepository,
    private val aiRepository: DeadwaxAiRepository,
    private val cloudSyncRepository: CloudCrateSyncRepository,
    private val pdfGenerator: PdfAppraisalGenerator,
) : ViewModel() {

    private val navState = MutableStateFlow(WaxDestination.DECK)
    private val showSettingsState = MutableStateFlow(false)
    private val deckState = MutableStateFlow(MatrixDeckUiState())
    private val labState = MutableStateFlow(GoldmineLabUiState())
    private val searchState = MutableStateFlow("")
    private val filterState = MutableStateFlow<PressingVerdict?>(null)
    private val pendingDeleteState = MutableStateFlow<CrateRecord?>(null)
    private val exportArtifactsState = MutableStateFlow<Triple<Uri?, Uri?, String?>>(Triple(null, null, null))
    private val bannerState = MutableStateFlow<String?>(null)

    private val allRecordsFlow = dao.observeAll()
    private val vaultCoreFlow = combine(
        allRecordsFlow,
        searchState,
        filterState,
        pendingDeleteState,
        exportArtifactsState,
    ) { entities, query, filter, pendingDelete, exports ->
        val domainList = entities.map { it.toDomain() }
        val filtered = domainList.filter { rec ->
            val matchesFilter = filter == null || rec.pressingVerdict == filter
            val q = query.trim()
            val matchesQuery = q.isBlank() ||
                rec.artist.contains(q, ignoreCase = true) ||
                rec.albumTitle.contains(q, ignoreCase = true) ||
                rec.catalogNumber.contains(q, ignoreCase = true) ||
                rec.sideAMatrix.contains(q, ignoreCase = true) ||
                rec.pressingPlant.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
        CrateVaultUiState(
            searchQuery = query,
            verdictFilter = filter,
            records = filtered,
            analytics = CrateValuationCalculator.summarize(domainList),
            pendingDeleteRecord = pendingDelete,
            lastGeneratedPdfUri = exports.first,
            lastGeneratedCsvUri = exports.second,
            plainTextExportPreview = exports.third,
        )
    }

    private val topFlow = combine(
        navState,
        showSettingsState,
        preferencesStore.preferencesFlow,
        deckState,
        labState,
    ) { dest, showSettings, prefs, deck, lab ->
        TopSnapshot(dest, showSettings, prefs, deck, lab)
    }

    val uiState: StateFlow<WaxMatrixUiState> = combine(
        topFlow,
        vaultCoreFlow,
        billingRepository.state,
        cloudSyncRepository.state,
        bannerState,
    ) { top, vault, billing, sync, banner ->
        WaxMatrixUiState(
            currentDestination = top.dest,
            showSettingsSheet = top.showSettings,
            preferences = top.prefs,
            deck = top.deck,
            lab = top.lab,
            vault = vault,
            billing = billing,
            cloudSync = sync,
            bannerMessage = banner ?: billing.statusMessage ?: sync.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WaxMatrixUiState(),
    )

    init {
        viewModelScope.launch {
            val prefs = preferencesStore.snapshot()
            deckState.update { current ->
                current.copy(
                    selectedRing = prefs.selectedRingProfile,
                    parseResult = DeadwaxMatrixParser.parse(
                        current.sideAInput,
                        current.sideBInput,
                        prefs.selectedRingProfile,
                    ),
                )
            }
            cloudSyncRepository.refreshAuthState()
        }
    }

    fun selectDestination(dest: WaxDestination) {
        navState.value = dest
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        showSettingsState.value = visible
    }

    fun updateArtist(value: String) {
        deckState.update { it.copy(artist = value.take(120)) }
    }

    fun updateAlbumTitle(value: String) {
        deckState.update { it.copy(albumTitle = value.take(120)) }
    }

    fun updateSideA(value: String) {
        deckState.update { current ->
            val clipped = value.take(140)
            current.copy(
                sideAInput = clipped,
                parseResult = DeadwaxMatrixParser.parse(clipped, current.sideBInput, current.selectedRing),
            )
        }
    }

    fun updateSideB(value: String) {
        deckState.update { current ->
            val clipped = value.take(140)
            current.copy(
                sideBInput = clipped,
                parseResult = DeadwaxMatrixParser.parse(current.sideAInput, clipped, current.selectedRing),
            )
        }
    }

    fun selectRingProfile(ring: PressingRingProfile) {
        deckState.update { current ->
            current.copy(
                selectedRing = ring,
                parseResult = DeadwaxMatrixParser.parse(current.sideAInput, current.sideBInput, ring),
            )
        }
        viewModelScope.launch {
            preferencesStore.setSelectedRingProfile(ring)
        }
    }

    fun applyQuickPreset(
        artist: String,
        album: String,
        sideA: String,
        sideB: String,
        ring: PressingRingProfile,
        baseMintUsd: Double,
    ) {
        deckState.value = MatrixDeckUiState(
            artist = artist,
            albumTitle = album,
            sideAInput = sideA,
            sideBInput = sideB,
            selectedRing = ring,
            parseResult = DeadwaxMatrixParser.parse(sideA, sideB, ring),
        )
        updateBaseMintValue(baseMintUsd.toInt().toString())
        bannerState.value = "Loaded pressing preset: $artist — $album"
    }

    fun decodeCurrentMatrix() {
        deckState.update { current ->
            current.copy(
                parseResult = DeadwaxMatrixParser.parse(
                    current.sideAInput,
                    current.sideBInput,
                    current.selectedRing,
                ),
            )
        }
    }

    fun updateBaseMintValue(raw: String) {
        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(9)
        val parsed = cleaned.toDoubleOrNull() ?: 0.0
        labState.update { current ->
            current.copy(
                baseMintValueInput = cleaned,
                gradeResult = GoldmineGradingEngine.evaluate(current.selectedDefects, parsed),
            )
        }
    }

    fun toggleDefect(defect: VinylDefect) {
        labState.update { current ->
            val next = current.selectedDefects.toMutableSet().apply {
                if (!add(defect)) remove(defect)
            }
            val baseVal = current.baseMintValueInput.toDoubleOrNull() ?: 0.0
            current.copy(
                selectedDefects = next,
                gradeResult = GoldmineGradingEngine.evaluate(next, baseVal),
            )
        }
    }

    fun setSelectedPhoto(uri: Uri?) {
        labState.update { it.copy(selectedPhotoUri = uri, aiError = null) }
    }

    fun runDeadwaxAiScan(requireProGate: Boolean = true) {
        val currentState = uiState.value
        if (requireProGate && !currentState.billing.isPro) {
            showSettingsState.value = true
            bannerState.value = "Pro Pass unlocks Gemini 2.5 Flash macro deadwax decoding."
            return
        }
        val uri = currentState.lab.selectedPhotoUri
        val ring = currentState.deck.selectedRing
        val hint = currentState.deck.sideAInput
        labState.update { it.copy(isScanningAi = true, aiError = null) }
        viewModelScope.launch {
            val result = aiRepository.analyzeDeadwaxPhoto(uri, ring, hint)
            result.onSuccess { scan ->
                labState.update {
                    it.copy(
                        isScanningAi = false,
                        aiScanResult = scan,
                        aiError = null,
                    )
                }
                cloudSyncRepository.logAiScanHistory(scan)
            }.onFailure { err ->
                labState.update {
                    it.copy(
                        isScanningAi = false,
                        aiError = err.localizedMessage ?: "Unable to decode deadwax photo.",
                    )
                }
            }
        }
    }

    fun applyAiScanToDeck() {
        val scan = labState.value.aiScanResult ?: return
        val matchedRing = PressingRingProfile.entries.minByOrNull {
            kotlin.math.abs(it.diameterInches - scan.detectedRingInches)
        } ?: deckState.value.selectedRing
        deckState.update { current ->
            current.copy(
                sideAInput = scan.sideAMatrix,
                sideBInput = scan.sideBMatrix,
                selectedRing = matchedRing,
                parseResult = DeadwaxMatrixParser.parse(scan.sideAMatrix, scan.sideBMatrix, matchedRing),
            )
        }
        navState.value = WaxDestination.DECK
        bannerState.value = "Applied ${scan.sourceLabel} matrix to scratchpad."
    }

    fun saveCurrentPressingToVault(context: Context? = null, openVaultAfter: Boolean = false) {
        val deck = deckState.value
        val lab = labState.value
        val parse = deck.parseResult
        if (deck.artist.isBlank() && deck.albumTitle.isBlank() && deck.sideAInput.isBlank()) {
            bannerState.value = "Enter an artist, title, or Side A runout matrix before saving."
            return
        }
        val record = CrateRecord(
            artist = deck.artist.trim().ifBlank { "Unknown Artist" },
            albumTitle = deck.albumTitle.trim().ifBlank { "Catalog ${parse.catalogNumber}" },
            catalogNumber = parse.catalogNumber,
            sideAMatrix = parse.normalizedSideA,
            sideBMatrix = parse.normalizedSideB,
            pressingPlant = parse.pressingPlant,
            engineer = parse.engineer,
            eraEstimate = parse.eraEstimate,
            ringProfile = deck.selectedRing,
            pressingVerdict = parse.pressingVerdict,
            mediaGrade = lab.gradeResult.mediaGrade,
            sleeveGrade = lab.gradeResult.sleeveGrade,
            baseMintValueUsd = lab.baseMintValueInput.toDoubleOrNull() ?: 60.0,
            estimatedValueUsd = lab.gradeResult.estimatedValueUsd,
            photoUri = lab.selectedPhotoUri?.toString().orEmpty(),
            notes = lab.gradeResult.defectSummary,
            isNowSpinning = true,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            dao.clearNowSpinning()
            dao.upsert(CrateRecordEntity.fromDomain(record))
            syncWidgetSnapshot(context)
            bannerState.value = "Saved ${record.artist} — ${record.albumTitle} (${record.mediaGrade.code}) to Crate Vault."
            if (openVaultAfter) {
                navState.value = WaxDestination.VAULT
            }
        }
    }

    fun seedSampleCrate(context: Context? = null) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val samples = listOf(
                CrateRecord(
                    artist = "Led Zeppelin",
                    albumTitle = "Led Zeppelin II",
                    catalogNumber = "SD-8236",
                    sideAMatrix = "ST-A-691671-1A RL SS MR",
                    sideBMatrix = "ST-A-691672-1A RL LH MR",
                    pressingPlant = "Monarch Record Mfg. (Los Angeles, CA)",
                    engineer = "Robert Ludwig (Sterling Sound)",
                    eraEstimate = "1964–1986",
                    ringProfile = PressingRingProfile.MONARCH_SPECIALTY,
                    pressingVerdict = PressingVerdict.FIRST_PRESS_CANDIDATE,
                    mediaGrade = com.northfield.waxmatrix.domain.GoldmineGrade.VG_PLUS,
                    sleeveGrade = com.northfield.waxmatrix.domain.GoldmineGrade.VG_PLUS,
                    baseMintValueUsd = 1400.0,
                    estimatedValueUsd = 700.0,
                    notes = "RL Hot Mix Monarch Δ13456",
                    isNowSpinning = true,
                    updatedAtEpochMs = now,
                ),
                CrateRecord(
                    artist = "Miles Davis",
                    albumTitle = "Kind of Blue",
                    catalogNumber = "CL-1355",
                    sideAMatrix = "XLP-47324-1A CTH",
                    sideBMatrix = "XLP-47325-1A CTH",
                    pressingPlant = "Columbia Records (Terre Haute, IN)",
                    engineer = "Unsigned / House Cut",
                    eraEstimate = "1958–1982",
                    ringProfile = PressingRingProfile.COLUMBIA_SIX_EYE,
                    pressingVerdict = PressingVerdict.FIRST_PRESS_CANDIDATE,
                    mediaGrade = com.northfield.waxmatrix.domain.GoldmineGrade.VG,
                    sleeveGrade = com.northfield.waxmatrix.domain.GoldmineGrade.VG_PLUS,
                    baseMintValueUsd = 900.0,
                    estimatedValueUsd = 281.25,
                    notes = "Six-Eye mono Terre Haute",
                    isNowSpinning = false,
                    updatedAtEpochMs = now - 10_000,
                ),
                CrateRecord(
                    artist = "Pink Floyd",
                    albumTitle = "Meddle (Club Reissue)",
                    catalogNumber = "SMAS-832",
                    sideAMatrix = "SMAS-1-832-RE1 CRC",
                    sideBMatrix = "SMAS-2-832-RE1 CRC",
                    pressingPlant = "Capitol Pressing Plant (Jacksonville, IL)",
                    engineer = "Unsigned / House Cut",
                    eraEstimate = "1965–1988",
                    ringProfile = PressingRingProfile.CAPITOL_SCRANTON,
                    pressingVerdict = PressingVerdict.REISSUE_OR_CLUB,
                    mediaGrade = com.northfield.waxmatrix.domain.GoldmineGrade.NM,
                    sleeveGrade = com.northfield.waxmatrix.domain.GoldmineGrade.NM,
                    baseMintValueUsd = 45.0,
                    estimatedValueUsd = 45.0,
                    notes = "Columbia Record Club edition",
                    isNowSpinning = false,
                    updatedAtEpochMs = now - 20_000,
                ),
            )
            dao.upsertAll(samples.map { CrateRecordEntity.fromDomain(it) })
            syncWidgetSnapshot(context)
            bannerState.value = "Loaded 3 archival reference pressings into Crate Vault."
        }
    }

    fun updateSearchQuery(query: String) {
        searchState.value = query
    }

    fun updateVerdictFilter(verdict: PressingVerdict?) {
        filterState.value = verdict
    }

    fun pinNowSpinning(record: CrateRecord, context: Context? = null) {
        viewModelScope.launch {
            dao.setNowSpinning(record.id)
            syncWidgetSnapshot(context)
            bannerState.value = "Pinned '${record.albumTitle}' to Now Spinning Widget."
        }
    }

    fun requestDeleteRecord(record: CrateRecord) {
        pendingDeleteState.value = record
    }

    fun dismissDeleteDialog() {
        pendingDeleteState.value = null
    }

    fun confirmDeleteRecord(context: Context? = null) {
        val target = pendingDeleteState.value ?: return
        pendingDeleteState.value = null
        viewModelScope.launch {
            dao.deleteById(target.id)
            syncWidgetSnapshot(context)
            bannerState.value = "Removed '${target.albumTitle}' from Crate Vault."
        }
    }

    fun exportCsv() {
        viewModelScope.launch {
            val all = dao.getAllOnce().map { it.toDomain() }
            pdfGenerator.writeCsvExportFile(all).onSuccess { uri ->
                exportArtifactsState.update { it.copy(second = uri) }
                bannerState.value = "CSV crate export ready (${all.size} pressings, formula-safe)."
            }.onFailure { err ->
                bannerState.value = "CSV export failed: ${err.localizedMessage}"
            }
        }
    }

    fun generatePlainTextPreview() {
        viewModelScope.launch {
            val all = dao.getAllOnce().map { it.toDomain() }
            exportArtifactsState.update { it.copy(third = CrateSanitizer.exportPlainText(all)) }
        }
    }

    fun dismissPlainTextPreview() {
        exportArtifactsState.update { it.copy(third = null) }
    }

    fun generateProAppraisalPdf() {
        if (!uiState.value.billing.isPro) {
            showSettingsState.value = true
            bannerState.value = "Pro Pass unlocks branded insurance & trade-in PDF appraisal sheets."
            return
        }
        viewModelScope.launch {
            val all = dao.getAllOnce().map { it.toDomain() }
            if (all.isEmpty()) {
                bannerState.value = "Save at least one record in Crate Vault before generating an appraisal PDF."
                return@launch
            }
            pdfGenerator.generateAppraisalPdf(all).onSuccess { uri ->
                exportArtifactsState.update { it.copy(first = uri) }
                bannerState.value = "Appraisal PDF generated (${all.size} pressings)."
            }.onFailure { err ->
                bannerState.value = "PDF generation failed: ${err.localizedMessage}"
            }
        }
    }

    fun clearExportedUris() {
        exportArtifactsState.update { Triple(null, null, it.third) }
    }

    fun importCsvText(csvText: String, context: Context? = null) {
        viewModelScope.launch {
            CrateSanitizer.parseCsvImport(csvText).onSuccess { imported ->
                if (imported.isEmpty()) {
                    bannerState.value = "No valid vinyl records found in CSV import."
                    return@onSuccess
                }
                dao.upsertAll(imported.map { CrateRecordEntity.fromDomain(it) })
                syncWidgetSnapshot(context)
                bannerState.value = "Imported ${imported.size} pressings into Crate Vault."
            }.onFailure { err ->
                bannerState.value = "Import rejected: ${err.localizedMessage}"
            }
        }
    }

    fun handleIncomingShareText(sharedText: String) {
        val cleaned = sharedText.trim().take(240)
        if (cleaned.isBlank()) return
        val looksLikeUrl = cleaned.contains("discogs.com", ignoreCase = true) || cleaned.startsWith("http")
        if (looksLikeUrl) {
            val slug = cleaned.substringAfterLast('/').replace('-', ' ').take(80)
            deckState.update { it.copy(albumTitle = slug) }
            bannerState.value = "Imported Discogs link metadata into Matrix Scratchpad."
        } else {
            updateSideA(cleaned)
            bannerState.value = "Imported shared runout matrix into Side A."
        }
        navState.value = WaxDestination.DECK
    }

    fun handleIncomingShareImage(imageUri: Uri) {
        setSelectedPhoto(imageUri)
        navState.value = WaxDestination.GRADER
        bannerState.value = "Loaded shared photo into Deadwax Photo Scanner."
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingRepository.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingRepository.restorePurchases()
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingRepository.setDebugProPreview(enabled)
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setUseDynamicColor(enabled)
        }
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudSyncRepository.signInWithGoogle(activityContext)
        }
    }

    fun signOutCloud() {
        viewModelScope.launch {
            cloudSyncRepository.signOut()
        }
    }

    fun syncCloudCrate(context: Context? = null) {
        if (!uiState.value.billing.isPro) {
            bannerState.value = "Pro Pass unlocks multi-device Cloud Firestore crate sync."
            return
        }
        viewModelScope.launch {
            val local = dao.getAllOnce().map { it.toDomain() }
            cloudSyncRepository.syncCrate(local).onSuccess { merged ->
                dao.upsertAll(merged.map { CrateRecordEntity.fromDomain(it) })
                syncWidgetSnapshot(context)
            }
        }
    }

    fun refreshWidget(context: Context) {
        viewModelScope.launch {
            syncWidgetSnapshot(context)
            bannerState.value = "Refreshed Now Spinning home widget."
        }
    }

    fun clearBanner() {
        bannerState.value = null
        billingRepository.clearStatusMessage()
        cloudSyncRepository.clearStatusMessage()
    }

    private suspend fun syncWidgetSnapshot(context: Context?) {
        val all = dao.getAllOnce().map { it.toDomain() }
        val summary = CrateValuationCalculator.summarize(all)
        val pinned = all.firstOrNull { it.isNowSpinning } ?: all.firstOrNull()
        val title = if (pinned != null) "${pinned.artist} — ${pinned.albumTitle}" else "No record pinned"
        val meta = if (pinned != null) {
            "${pinned.mediaGrade.code}/${pinned.sleeveGrade.code} · ${pinned.pressingVerdict.displayTitle} · \$${
                String.format(Locale.US, "%.2f", pinned.estimatedValueUsd)
            }"
        } else {
            "Decode a deadwax matrix to pin"
        }
        preferencesStore.updateWidgetSnapshot(
            nowTitle = title,
            nowMeta = meta,
            crateTotalUsd = summary.totalValueUsd,
            crateCount = summary.recordCount,
        )
        if (context != null) {
            runCatching { NowSpinningGlanceWidget().updateAll(context) }
        }
    }

    private data class TopSnapshot(
        val dest: WaxDestination,
        val showSettings: Boolean,
        val prefs: WaxPreferences,
        val deck: MatrixDeckUiState,
        val lab: GoldmineLabUiState,
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    WaxMatrixViewModel(
                        dao = container.database.crateRecordDao(),
                        preferencesStore = container.preferencesStore,
                        billingRepository = container.billingRepository,
                        aiRepository = container.deadwaxAiRepository,
                        cloudSyncRepository = container.cloudSyncRepository,
                        pdfGenerator = container.pdfAppraisalGenerator,
                    ) as T
            }
    }
}
