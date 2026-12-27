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
    sealed interface NavAndDeck : WaxAction
    sealed interface Lab : WaxAction
    sealed interface Vault : WaxAction
    sealed interface Settings : WaxAction

    data class SelectDestination(val destination: WaxDestination) : NavAndDeck
    data class SetSettingsVisible(val visible: Boolean) : NavAndDeck
    data class UpdateArtist(val value: String) : NavAndDeck
    data class UpdateAlbum(val value: String) : NavAndDeck
    data class UpdateSideA(val value: String) : NavAndDeck
    data class UpdateSideB(val value: String) : NavAndDeck
    data class SelectRing(val ring: PressingRingProfile) : NavAndDeck
    data class ApplyPreset(
        val artist: String,
        val album: String,
        val sideA: String,
        val sideB: String,
        val ring: PressingRingProfile,
        val baseMintUsd: Double,
    ) : NavAndDeck
    data object DecodeMatrix : NavAndDeck

    data class UpdateBaseMintValue(val raw: String) : Lab
    data class ToggleDefect(val defect: VinylDefect) : Lab
    data class SelectPhoto(val uri: Uri?) : Lab
    data object RunAiScan : Lab
    data object ApplyAiScanToDeck : Lab

    data class SavePressing(val context: Context?, val openVaultAfter: Boolean) : Vault
    data class SeedSampleCrate(val context: Context?) : Vault
    data class UpdateSearch(val query: String) : Vault
    data class UpdateFilter(val verdict: PressingVerdict?) : Vault
    data class PinNowSpinning(val record: CrateRecord, val context: Context?) : Vault
    data class RequestDelete(val record: CrateRecord) : Vault
    data object DismissDelete : Vault
    data class ConfirmDelete(val context: Context?) : Vault
    data object ExportCsv : Vault
    data object PreviewPlainText : Vault
    data object DismissPlainText : Vault
    data object GeneratePdf : Vault
    data object ClearExportUris : Vault
    data class ImportCsv(val csvText: String, val context: Context?) : Vault
    data class ImportCsvUri(val uri: Uri, val context: Context) : Vault

    data class LaunchPurchase(val activity: Activity, val productId: String) : Settings
    data object RestorePurchases : Settings
    data class ToggleDebugPro(val enabled: Boolean) : Settings
    data class ToggleDynamicColor(val enabled: Boolean) : Settings
    data class SignInGoogle(val context: Context) : Settings
    data object SignOutCloud : Settings
    data class SyncCloud(val context: Context?) : Settings
    data class RefreshWidget(val context: Context) : Settings
    data object ClearBanner : Settings
}
