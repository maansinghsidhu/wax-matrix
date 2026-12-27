package com.northfield.waxmatrix.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.ui.components.TurntableSpindleNavBar
import com.northfield.waxmatrix.ui.components.WaxDestination
import com.northfield.waxmatrix.ui.screens.CrateVaultScreen
import com.northfield.waxmatrix.ui.screens.GoldmineLabScreen
import com.northfield.waxmatrix.ui.screens.MatrixDeckScreen
import com.northfield.waxmatrix.ui.screens.SettingsAndProSheet
import com.northfield.waxmatrix.ui.theme.WaxMatrixTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun WaxMatrixRoot(
    viewModel: WaxMatrixViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    WaxMatrixTheme(useDynamicColor = state.preferences.useDynamicColor) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .semantics { testTagsAsResourceId = true },
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                EditorialMasthead(
                    isPro = state.billing.isPro,
                    onOpenSettings = { viewModel.dispatch(WaxAction.SetSettingsVisible(true)) },
                )

                state.bannerMessage?.let { msg ->
                    StatusBanner(
                        message = msg,
                        onDismiss = { viewModel.dispatch(WaxAction.ClearBanner) },
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    WaxDestinationContent(state = state, onAction = viewModel::dispatch)
                }

                TurntableSpindleNavBar(
                    current = state.currentDestination,
                    crateCount = state.vault.analytics.recordCount,
                    onSelect = { viewModel.dispatch(WaxAction.SelectDestination(it)) },
                )
            }

            if (state.showSettingsSheet) {
                SettingsAndProSheet(
                    billing = state.billing,
                    cloudSync = state.cloudSync,
                    useDynamicColor = state.preferences.useDynamicColor,
                    onAction = viewModel::dispatch,
                )
            }
        }
    }
}

@Composable
private fun WaxDestinationContent(
    state: WaxMatrixUiState,
    onAction: (WaxAction) -> Unit,
) {
    val context = LocalContext.current
    when (state.currentDestination) {
        WaxDestination.DECK -> MatrixDeckScreen(
            state = state.deck,
            onSelectRing = { onAction(WaxAction.SelectRing(it)) },
            onArtistChange = { onAction(WaxAction.UpdateArtist(it)) },
            onAlbumChange = { onAction(WaxAction.UpdateAlbum(it)) },
            onSideAChange = { onAction(WaxAction.UpdateSideA(it)) },
            onSideBChange = { onAction(WaxAction.UpdateSideB(it)) },
            onApplyPreset = { a, al, sa, sb, r, v ->
                onAction(WaxAction.ApplyPreset(a, al, sa, sb, r, v))
            },
            onDecodeClick = { onAction(WaxAction.DecodeMatrix) },
            onSaveToVault = { onAction(WaxAction.SavePressing(context, openVaultAfter = true)) },
            onOpenGrader = { onAction(WaxAction.SelectDestination(WaxDestination.GRADER)) },
        )

        WaxDestination.GRADER -> GoldmineLabScreen(
            state = state.lab,
            isPro = state.billing.isPro,
            onBaseValueChange = { onAction(WaxAction.UpdateBaseMintValue(it)) },
            onToggleDefect = { onAction(WaxAction.ToggleDefect(it)) },
            onSelectPhoto = { onAction(WaxAction.SelectPhoto(it)) },
            onRunAiScan = { onAction(WaxAction.RunAiScan) },
            onApplyAiScan = { onAction(WaxAction.ApplyAiScanToDeck) },
            onOpenProPass = { onAction(WaxAction.SetSettingsVisible(true)) },
            onSaveGradedRecord = { onAction(WaxAction.SavePressing(context, openVaultAfter = true)) },
        )

        WaxDestination.VAULT -> CrateVaultScreen(
            state = state.vault,
            isPro = state.billing.isPro,
            onAction = onAction,
        )
    }
}

@Composable
private fun EditorialMasthead(
    isPro: Boolean,
    onOpenSettings: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProPassBadgeButton(isPro = isPro, onClick = onOpenSettings)
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("btn_open_settings")) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = stringResource(R.string.cd_open_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        }
    }
}

@Composable
private fun ProPassBadgeButton(isPro: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("btn_pro_badge")
            .clickable(onClick = onClick)
            .border(
                1.dp,
                if (isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                RoundedCornerShape(12.dp),
            ),
        shape = RoundedCornerShape(12.dp),
        color = if (isPro) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                text = if (isPro) "PRO" else stringResource(R.string.btn_pro_pass),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (isPro) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("btn_pro_badge_text"),
            )
        }
    }
}

@Composable
private fun StatusBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("status_banner")
            .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.btn_ok), color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
    }
}
