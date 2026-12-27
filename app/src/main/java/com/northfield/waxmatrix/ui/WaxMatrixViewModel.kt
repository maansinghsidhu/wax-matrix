package com.northfield.waxmatrix.ui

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
import com.northfield.waxmatrix.domain.SamplePressingCatalog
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

    private val vaultCoreFlow = combine(
        dao.observeAll(),
        searchState,
        filterState,
        pendingDeleteState,
        exportArtifactsState,
    ) { entities, query, filter, pendingDelete, exports ->
        val domainList = entities.map { it.toDomain() }
        val q = query.trim()
        val filtered = domainList.filter { rec ->
            (filter == null || rec.pressingVerdict == filter) &&
                (
                    q.isBlank() ||
                        rec.artist.contains(q, ignoreCase = true) ||
                        rec.albumTitle.contains(q, ignoreCase = true) ||
                        rec.catalogNumber.contains(q, ignoreCase = true) ||
                        rec.sideAMatrix.contains(q, ignoreCase = true) ||
                        rec.pressingPlant.contains(q, ignoreCase = true)
                    )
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
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WaxMatrixUiState())

    init {
        viewModelScope.launch {
            val prefs = preferencesStore.snapshot()
            deckState.update { current ->
                current.copy(
                    selectedRing = prefs.selectedRingProfile,
                    parseResult = DeadwaxMatrixParser.parse(current.sideAInput, current.sideBInput, prefs.selectedRingProfile),
                )
            }
            cloudSyncRepository.refreshAuthState()
        }
    }

    fun dispatch(action: WaxAction) {
        when (action) {
            is WaxAction.SelectDestination -> navState.value = action.destination
            is WaxAction.SetSettingsVisible -> showSettingsState.value = action.visible
            is WaxAction.UpdateArtist -> deckState.update { it.copy(artist = action.value.take(120)) }
            is WaxAction.UpdateAlbum -> deckState.update { it.copy(albumTitle = action.value.take(120)) }
            is WaxAction.UpdateSideA -> updateSideInput(sideA = action.value.take(140), sideB = null)
            is WaxAction.UpdateSideB -> updateSideInput(sideA = null, sideB = action.value.take(140))
            is WaxAction.SelectRing -> selectRing(action.ring)
            is WaxAction.ApplyPreset -> applyPreset(action)
            WaxAction.DecodeMatrix -> updateSideInput(sideA = null, sideB = null)
            is WaxAction.UpdateBaseMintValue -> updateBaseMint(action.raw)
            is WaxAction.ToggleDefect -> toggleDefect(action.defect)
            is WaxAction.SelectPhoto -> labState.update { it.copy(selectedPhotoUri = action.uri, aiError = null) }
            WaxAction.RunAiScan -> runDeadwaxAiScan()
            WaxAction.ApplyAiScanToDeck -> applyAiScanToDeck()
            is WaxAction.SavePressing -> savePressing(action.context, action.openVaultAfter)
            is WaxAction.SeedSampleCrate -> seedSampleCrate(action.context)
            is WaxAction.UpdateSearch -> searchState.value = action.query
            is WaxAction.UpdateFilter -> filterState.value = action.verdict
            is WaxAction.PinNowSpinning -> pinNowSpinning(action.record, action.context)
            is WaxAction.RequestDelete -> pendingDeleteState.value = action.record
            WaxAction.DismissDelete -> pendingDeleteState.value = null
            is WaxAction.ConfirmDelete -> confirmDelete(action.context)
            WaxAction.ExportCsv -> exportCsv()
            WaxAction.PreviewPlainText -> previewPlainText()
            WaxAction.DismissPlainText -> exportArtifactsState.update { it.copy(third = null) }
            WaxAction.GeneratePdf -> generateProPdf()
            WaxAction.ClearExportUris -> exportArtifactsState.update { Triple(null, null, it.third) }
            is WaxAction.ImportCsv -> importCsv(action.csvText, action.context)
            is WaxAction.LaunchPurchase -> billingRepository.launchPurchase(action.activity, action.productId)
            WaxAction.RestorePurchases -> billingRepository.restorePurchases()
            is WaxAction.ToggleDebugPro -> billingRepository.setDebugProPreview(action.enabled)
            is WaxAction.ToggleDynamicColor -> viewModelScope.launch { preferencesStore.setUseDynamicColor(action.enabled) }
            is WaxAction.SignInGoogle -> viewModelScope.launch { cloudSyncRepository.signInWithGoogle(action.context) }
            WaxAction.SignOutCloud -> viewModelScope.launch { cloudSyncRepository.signOut() }
            is WaxAction.SyncCloud -> syncCloud(action.context)
            is WaxAction.RefreshWidget -> refreshWidget(action.context)
            WaxAction.ClearBanner -> clearBanner()
        }
    }

    fun handleIncomingShareText(sharedText: String) {
        val cleaned = sharedText.trim().take(240)
        if (cleaned.isBlank()) return
        if (cleaned.contains("discogs.com", ignoreCase = true) || cleaned.startsWith("http")) {
            val slug = cleaned.substringAfterLast('/').replace('-', ' ').take(80)
            deckState.update { it.copy(albumTitle = slug) }
            bannerState.value = "Imported Discogs link metadata into Matrix Scratchpad."
        } else {
            updateSideInput(sideA = cleaned, sideB = null)
            bannerState.value = "Imported shared runout matrix into Side A."
        }
        navState.value = WaxDestination.DECK
    }

    fun handleIncomingShareImage(imageUri: Uri) {
        labState.update { it.copy(selectedPhotoUri = imageUri, aiError = null) }
        navState.value = WaxDestination.GRADER
        bannerState.value = "Loaded shared photo into Deadwax Photo Scanner."
    }

    private fun updateSideInput(sideA: String?, sideB: String?) {
        deckState.update { cur ->
            val a = sideA ?: cur.sideAInput
            val b = sideB ?: cur.sideBInput
            cur.copy(sideAInput = a, sideBInput = b, parseResult = DeadwaxMatrixParser.parse(a, b, cur.selectedRing))
        }
    }

    private fun selectRing(ring: PressingRingProfile) {
        deckState.update { cur ->
            cur.copy(selectedRing = ring, parseResult = DeadwaxMatrixParser.parse(cur.sideAInput, cur.sideBInput, ring))
        }
        viewModelScope.launch { preferencesStore.setSelectedRingProfile(ring) }
    }

    private fun applyPreset(preset: WaxAction.ApplyPreset) {
        deckState.value = MatrixDeckUiState(
            artist = preset.artist,
            albumTitle = preset.album,
            sideAInput = preset.sideA,
            sideBInput = preset.sideB,
            selectedRing = preset.ring,
            parseResult = DeadwaxMatrixParser.parse(preset.sideA, preset.sideB, preset.ring),
        )
        updateBaseMint(preset.baseMintUsd.toInt().toString())
        bannerState.value = "Loaded pressing preset: ${preset.artist} — ${preset.album}"
    }

    private fun updateBaseMint(raw: String) {
        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(9)
        val parsed = cleaned.toDoubleOrNull() ?: 0.0
        labState.update { cur ->
            cur.copy(baseMintValueInput = cleaned, gradeResult = GoldmineGradingEngine.evaluate(cur.selectedDefects, parsed))
        }
    }

    private fun toggleDefect(defect: VinylDefect) {
        labState.update { cur ->
            val next = cur.selectedDefects.toMutableSet().apply { if (!add(defect)) remove(defect) }
            val baseVal = cur.baseMintValueInput.toDoubleOrNull() ?: 0.0
            cur.copy(selectedDefects = next, gradeResult = GoldmineGradingEngine.evaluate(next, baseVal))
        }
    }

    private fun runDeadwaxAiScan() {
        val currentState = uiState.value
        if (!currentState.billing.isPro) {
            showSettingsState.value = true
            bannerState.value = "Pro Pass unlocks Gemini 2.5 Flash macro deadwax decoding."
            return
        }
        labState.update { it.copy(isScanningAi = true, aiError = null) }
        viewModelScope.launch {
            val result = aiRepository.analyzeDeadwaxPhoto(
                currentState.lab.selectedPhotoUri,
                currentState.deck.selectedRing,
                currentState.deck.sideAInput,
            )
            result.onSuccess { scan ->
                labState.update { it.copy(isScanningAi = false, aiScanResult = scan, aiError = null) }
                cloudSyncRepository.logAiScanHistory(scan)
            }.onFailure { err ->
                labState.update {
                    it.copy(isScanningAi = false, aiError = err.localizedMessage ?: "Unable to decode deadwax photo.")
                }
            }
        }
    }

    private fun applyAiScanToDeck() {
        val scan = labState.value.aiScanResult ?: return
        val matchedRing = PressingRingProfile.entries.minByOrNull {
            kotlin.math.abs(it.diameterInches - scan.detectedRingInches)
        } ?: deckState.value.selectedRing
        deckState.update { cur ->
            cur.copy(
                sideAInput = scan.sideAMatrix,
                sideBInput = scan.sideBMatrix,
                selectedRing = matchedRing,
                parseResult = DeadwaxMatrixParser.parse(scan.sideAMatrix, scan.sideBMatrix, matchedRing),
            )
        }
        navState.value = WaxDestination.DECK
        bannerState.value = "Applied ${scan.sourceLabel} matrix to scratchpad."
    }

    private fun savePressing(context: Context?, openVaultAfter: Boolean) {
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
            if (openVaultAfter) navState.value = WaxDestination.VAULT
        }
    }

    private fun seedSampleCrate(context: Context?) {
        viewModelScope.launch {
            val samples = SamplePressingCatalog.defaultRecords(System.currentTimeMillis())
            dao.upsertAll(samples.map { CrateRecordEntity.fromDomain(it) })
            syncWidgetSnapshot(context)
            bannerState.value = "Loaded 3 archival reference pressings into Crate Vault."
        }
    }

    private fun pinNowSpinning(record: CrateRecord, context: Context?) {
        viewModelScope.launch {
            dao.setNowSpinning(record.id)
            syncWidgetSnapshot(context)
            bannerState.value = "Pinned '${record.albumTitle}' to Now Spinning Widget."
        }
    }

    private fun confirmDelete(context: Context?) {
        val target = pendingDeleteState.value ?: return
        pendingDeleteState.value = null
        viewModelScope.launch {
            dao.deleteById(target.id)
            syncWidgetSnapshot(context)
            bannerState.value = "Removed '${target.albumTitle}' from Crate Vault."
        }
    }

    private fun exportCsv() {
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

    private fun previewPlainText() {
        viewModelScope.launch {
            val all = dao.getAllOnce().map { it.toDomain() }
            exportArtifactsState.update { it.copy(third = CrateSanitizer.exportPlainText(all)) }
        }
    }

    private fun generateProPdf() {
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

    private fun importCsv(csvText: String, context: Context?) {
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

    private fun syncCloud(context: Context?) {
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

    private fun refreshWidget(context: Context) {
        viewModelScope.launch {
            syncWidgetSnapshot(context)
            bannerState.value = "Refreshed Now Spinning home widget."
        }
    }

    private fun clearBanner() {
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
        preferencesStore.updateWidgetSnapshot(title, meta, summary.totalValueUsd, summary.recordCount)
        if (context != null) runCatching { NowSpinningGlanceWidget().updateAll(context) }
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
