package com.northfield.waxmatrix.ui

import android.app.Activity
import android.content.Context
import android.net.Uri
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict
import com.northfield.waxmatrix.domain.VinylDefect
import com.northfield.waxmatrix.ui.components.WaxDestination

sealed interface WaxAction {
    data class SelectDestination(val destination: WaxDestination) : WaxAction
    data class SetSettingsVisible(val visible: Boolean) : WaxAction
    data class UpdateArtist(val value: String) : WaxAction
    data class UpdateAlbum(val value: String) : WaxAction
    data class UpdateSideA(val value: String) : WaxAction
    data class UpdateSideB(val value: String) : WaxAction
    data class SelectRing(val ring: PressingRingProfile) : WaxAction
    data class ApplyPreset(
        val artist: String,
        val album: String,
        val sideA: String,
        val sideB: String,
        val ring: PressingRingProfile,
        val baseMintUsd: Double,
    ) : WaxAction
    data object DecodeMatrix : WaxAction
    data class UpdateBaseMintValue(val raw: String) : WaxAction
    data class ToggleDefect(val defect: VinylDefect) : WaxAction
    data class SelectPhoto(val uri: Uri?) : WaxAction
    data object RunAiScan : WaxAction
    data object ApplyAiScanToDeck : WaxAction
    data class SavePressing(val context: Context?, val openVaultAfter: Boolean) : WaxAction
    data class SeedSampleCrate(val context: Context?) : WaxAction
    data class UpdateSearch(val query: String) : WaxAction
    data class UpdateFilter(val verdict: PressingVerdict?) : WaxAction
    data class PinNowSpinning(val record: CrateRecord, val context: Context?) : WaxAction
    data class RequestDelete(val record: CrateRecord) : WaxAction
    data object DismissDelete : WaxAction
    data class ConfirmDelete(val context: Context?) : WaxAction
    data object ExportCsv : WaxAction
    data object PreviewPlainText : WaxAction
    data object DismissPlainText : WaxAction
    data object GeneratePdf : WaxAction
    data object ClearExportUris : WaxAction
    data class ImportCsv(val csvText: String, val context: Context?) : WaxAction
    data class LaunchPurchase(val activity: Activity, val productId: String) : WaxAction
    data object RestorePurchases : WaxAction
    data class ToggleDebugPro(val enabled: Boolean) : WaxAction
    data class ToggleDynamicColor(val enabled: Boolean) : WaxAction
    data class SignInGoogle(val context: Context) : WaxAction
    data object SignOutCloud : WaxAction
    data class SyncCloud(val context: Context?) : WaxAction
    data class RefreshWidget(val context: Context) : WaxAction
    data object ClearBanner : WaxAction
}
