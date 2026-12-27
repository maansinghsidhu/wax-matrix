package com.northfield.waxmatrix.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
    pdfGenerator: PdfAppraisalGenerator,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    private val coordinator = CrateCoordinator(dao, preferencesStore, cloudSyncRepository, pdfGenerator)
    private val navState = MutableStateFlow(
        WaxDestination.entries.firstOrNull { it.name == savedStateHandle.get<String>(KEY_NAV) } ?: WaxDestination.DECK,
    )
    private val showSettingsState = MutableStateFlow(false)
    private val deckState = MutableStateFlow(
        MatrixDeckUiState(
            artist = savedStateHandle.get<String>(KEY_ARTIST).orEmpty(),
            albumTitle = savedStateHandle.get<String>(KEY_ALBUM).orEmpty(),
            sideAInput = savedStateHandle.get<String>(KEY_SIDE_A).orEmpty(),
            sideBInput = savedStateHandle.get<String>(KEY_SIDE_B).orEmpty(),
        ),
    )
    private val labState = MutableStateFlow(
        GoldmineLabUiState(
            baseMintValueInput = savedStateHandle.get<String>(KEY_BASE_NM) ?: "60",
        ),
    )
    private val searchState = MutableStateFlow("")
    private val filterState = MutableStateFlow<PressingVerdict?>(null)
    private val pendingDeleteState = MutableStateFlow<CrateRecord?>(null)
    private val exportArtifactsState = MutableStateFlow<Triple<Uri?, Uri?, String?>>(Triple(null, null, null))
    private val bannerState = MutableStateFlow<String?>(null)

    private val vaultCoreFlow = combine(
        dao.observeAll().onStart { emit(emptyList()) },
        searchState,
        filterState,
        pendingDeleteState,
        exportArtifactsState,
    ) { entities, query, filter, pendingDelete, exports ->
        val domainList = entities.map { it.toDomain() }
        val q = query.trim()
        val filtered = domainList.filter { rec ->
            (filter == null || rec.pressingVerdict == filter) &&
                (q.isBlank() || matchesQuery(rec, q))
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
        preferencesStore.preferencesFlow.onStart { emit(WaxPreferences()) },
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
                if (current.sideAInput.isNotBlank() || current.artist.isNotBlank()) {
                    current
                } else {
                    current.copy(
                        selectedRing = prefs.selectedRingProfile,
                        parseResult = DeadwaxMatrixParser.parse(current.sideAInput, current.sideBInput, prefs.selectedRingProfile),
                    )
                }
            }
            cloudSyncRepository.refreshAuthState()
        }
    }

    fun dispatch(action: WaxAction) {
        when (action) {
            is WaxAction.NavAndDeck -> handleNavAndDeck(action)
            is WaxAction.Lab -> handleLab(action)
            is WaxAction.Vault -> handleVault(action)
            is WaxAction.Settings -> handleSettings(action)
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

    private fun handleNavAndDeck(action: WaxAction.NavAndDeck) {
        when (action) {
            is WaxAction.SelectDestination -> {
                navState.value = action.destination
                savedStateHandle[KEY_NAV] = action.destination.name
            }
            is WaxAction.SetSettingsVisible -> showSettingsState.value = action.visible
            is WaxAction.UpdateArtist -> {
                val v = action.value.take(120)
                savedStateHandle[KEY_ARTIST] = v
                deckState.update { it.copy(artist = v) }
            }
            is WaxAction.UpdateAlbum -> {
                val v = action.value.take(120)
                savedStateHandle[KEY_ALBUM] = v
                deckState.update { it.copy(albumTitle = v) }
            }
            is WaxAction.UpdateSideA -> updateSideInput(sideA = action.value.take(140), sideB = null)
            is WaxAction.UpdateSideB -> updateSideInput(sideA = null, sideB = action.value.take(140))
            is WaxAction.SelectRing -> {
                deckState.update { cur ->
                    val parsed = DeadwaxMatrixParser.parse(cur.sideAInput, cur.sideBInput, action.ring)
                    cur.copy(selectedRing = action.ring, parseResult = parsed)
                }
                viewModelScope.launch { preferencesStore.setSelectedRingProfile(action.ring) }
            }
            is WaxAction.ApplyPreset -> {
                deckState.value = MatrixDeckUiState(
                    artist = action.artist,
                    albumTitle = action.album,
                    sideAInput = action.sideA,
                    sideBInput = action.sideB,
                    selectedRing = action.ring,
                    parseResult = DeadwaxMatrixParser.parse(action.sideA, action.sideB, action.ring),
                )
                updateBaseMint(action.baseMintUsd.toInt().toString())
                bannerState.value = "Loaded pressing preset: ${action.artist} — ${action.album}"
            }
            WaxAction.DecodeMatrix -> updateSideInput(sideA = null, sideB = null)
        }
    }

    private fun handleLab(action: WaxAction.Lab) {
        when (action) {
            is WaxAction.UpdateBaseMintValue -> updateBaseMint(action.raw)
            is WaxAction.ToggleDefect -> labState.update { cur ->
                val next = cur.selectedDefects.toMutableSet().apply { if (!add(action.defect)) remove(action.defect) }
                val baseVal = cur.baseMintValueInput.toDoubleOrNull() ?: 0.0
                cur.copy(selectedDefects = next, gradeResult = GoldmineGradingEngine.evaluate(next, baseVal))
            }
            is WaxAction.SelectPhoto -> labState.update { it.copy(selectedPhotoUri = action.uri, aiError = null) }
            WaxAction.RunAiScan -> runDeadwaxAiScan()
            WaxAction.ApplyAiScanToDeck -> applyAiScanToDeck()
        }
    }

    private fun handleVault(action: WaxAction.Vault) {
        when (action) {
            is WaxAction.SavePressing -> savePressing(action.context, action.openVaultAfter)
            is WaxAction.SeedSampleCrate -> viewModelScope.launch { bannerState.value = coordinator.seedSamples(action.context) }
            is WaxAction.UpdateSearch -> searchState.value = action.query
            is WaxAction.UpdateFilter -> filterState.value = action.verdict
            is WaxAction.PinNowSpinning -> viewModelScope.launch {
                dao.setNowSpinning(action.record.id)
                coordinator.syncWidgetSnapshot(action.context)
                bannerState.value = "Pinned '${action.record.albumTitle}' to Now Spinning Widget."
            }
            is WaxAction.RequestDelete -> pendingDeleteState.value = action.record
            WaxAction.DismissDelete -> pendingDeleteState.value = null
            is WaxAction.ConfirmDelete -> confirmDelete(action.context)
            WaxAction.ExportCsv -> exportCsv()
            WaxAction.PreviewPlainText -> viewModelScope.launch {
                val txt = coordinator.exportPlainText()
                exportArtifactsState.update { it.copy(third = txt) }
            }
            WaxAction.DismissPlainText -> exportArtifactsState.update { it.copy(third = null) }
            WaxAction.GeneratePdf -> generateProPdf()
            WaxAction.ClearExportUris -> exportArtifactsState.update { Triple(null, null, it.third) }
            is WaxAction.ImportCsv -> launchImport { coordinator.importCsv(action.csvText, action.context) }
            is WaxAction.ImportCsvUri -> launchImport { coordinator.importCsvUri(action.uri, action.context) }
        }
    }

    private fun handleSettings(action: WaxAction.Settings) {
        when (action) {
            is WaxAction.LaunchPurchase -> billingRepository.launchPurchase(action.activity, action.productId)
            WaxAction.RestorePurchases -> billingRepository.restorePurchases()
            is WaxAction.ToggleDebugPro -> billingRepository.setDebugProPreview(action.enabled)
            is WaxAction.ToggleDynamicColor -> viewModelScope.launch { preferencesStore.setUseDynamicColor(action.enabled) }
            is WaxAction.SignInGoogle -> viewModelScope.launch { cloudSyncRepository.signInWithGoogle(action.context) }
            WaxAction.SignOutCloud -> viewModelScope.launch { cloudSyncRepository.signOut() }
            is WaxAction.SyncCloud -> syncCloud(action.context)
            is WaxAction.RefreshWidget -> viewModelScope.launch {
                coordinator.syncWidgetSnapshot(action.context)
                bannerState.value = "Refreshed Now Spinning home widget."
            }
            WaxAction.ClearBanner -> {
                bannerState.value = null
                billingRepository.clearStatusMessage()
                cloudSyncRepository.clearStatusMessage()
            }
        }
    }

    private fun matchesQuery(rec: CrateRecord, q: String): Boolean =
        rec.artist.contains(q, ignoreCase = true) ||
            rec.albumTitle.contains(q, ignoreCase = true) ||
            rec.catalogNumber.contains(q, ignoreCase = true) ||
            rec.sideAMatrix.contains(q, ignoreCase = true) ||
            rec.pressingPlant.contains(q, ignoreCase = true)

    private fun updateSideInput(sideA: String?, sideB: String?) {
        deckState.update { cur ->
            val a = sideA ?: cur.sideAInput
            val b = sideB ?: cur.sideBInput
            savedStateHandle[KEY_SIDE_A] = a
            savedStateHandle[KEY_SIDE_B] = b
            cur.copy(sideAInput = a, sideBInput = b, parseResult = DeadwaxMatrixParser.parse(a, b, cur.selectedRing))
        }
    }

    private fun updateBaseMint(raw: String) {
        val cleaned = raw.filter { it.isDigit() || it == '.' }.take(9)
        savedStateHandle[KEY_BASE_NM] = cleaned
        val parsed = cleaned.toDoubleOrNull() ?: 0.0
        labState.update { cur ->
            cur.copy(baseMintValueInput = cleaned, gradeResult = GoldmineGradingEngine.evaluate(cur.selectedDefects, parsed))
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
            coordinator.syncWidgetSnapshot(context)
            bannerState.value = "Saved ${record.artist} — ${record.albumTitle} (${record.mediaGrade.code}) to Crate Vault."
            if (openVaultAfter) navState.value = WaxDestination.VAULT
        }
    }

    private fun confirmDelete(context: Context?) {
        val target = pendingDeleteState.value ?: return
        pendingDeleteState.value = null
        viewModelScope.launch {
            dao.deleteById(target.id)
            coordinator.syncWidgetSnapshot(context)
            bannerState.value = "Removed '${target.albumTitle}' from Crate Vault."
        }
    }

    private fun exportCsv() {
        viewModelScope.launch {
            coordinator.exportCsv().onSuccess { uri ->
                exportArtifactsState.update { it.copy(second = uri) }
                bannerState.value = "CSV crate export ready (formula-safe)."
            }.onFailure { err ->
                bannerState.value = "CSV export failed: ${err.localizedMessage}"
            }
        }
    }

    private fun generateProPdf() {
        if (!uiState.value.billing.isPro) {
            showSettingsState.value = true
            bannerState.value = "Pro Pass unlocks branded insurance & trade-in PDF appraisal sheets."
            return
        }
        viewModelScope.launch {
            coordinator.generatePdf().onSuccess { (uri, count) ->
                exportArtifactsState.update { it.copy(first = uri) }
                bannerState.value = "Appraisal PDF generated ($count pressings)."
            }.onFailure { err ->
                bannerState.value = err.localizedMessage ?: "PDF generation failed."
            }
        }
    }

    private fun launchImport(block: suspend () -> Result<Int>) {
        viewModelScope.launch {
            block().onSuccess { count ->
                bannerState.value = if (count == 0) {
                    "No valid vinyl records found in CSV import."
                } else {
                    "Imported $count pressings into Crate Vault."
                }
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
        viewModelScope.launch { coordinator.syncCloud(context) }
    }

    private data class TopSnapshot(
        val dest: WaxDestination,
        val showSettings: Boolean,
        val prefs: WaxPreferences,
        val deck: MatrixDeckUiState,
        val lab: GoldmineLabUiState,
    )

    companion object {
        private const val KEY_NAV = "nav_dest"
        private const val KEY_ARTIST = "deck_artist"
        private const val KEY_ALBUM = "deck_album"
        private const val KEY_SIDE_A = "deck_side_a"
        private const val KEY_SIDE_B = "deck_side_b"
        private const val KEY_BASE_NM = "lab_base_nm"

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WaxMatrixViewModel(
                    dao = container.database.crateRecordDao(),
                    preferencesStore = container.preferencesStore,
                    billingRepository = container.billingRepository,
                    aiRepository = container.deadwaxAiRepository,
                    cloudSyncRepository = container.cloudSyncRepository,
                    pdfGenerator = container.pdfAppraisalGenerator,
                    savedStateHandle = createSavedStateHandle(),
                )
            }
        }
    }
}
