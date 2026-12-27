package com.northfield.waxmatrix.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.waxmatrix.BuildConfig
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.data.billing.BillingProductOffer
import com.northfield.waxmatrix.data.billing.BillingUiState
import com.northfield.waxmatrix.data.sync.CloudSyncUiState
import com.northfield.waxmatrix.ui.WaxAction
import com.northfield.waxmatrix.ui.theme.TabularMetricStyle

@Composable
fun SettingsAndProSheet(
    billing: BillingUiState,
    cloudSync: CloudSyncUiState,
    useDynamicColor: Boolean,
    onAction: (WaxAction) -> Unit,
) {
    BackHandler { onAction(WaxAction.SetSettingsVisible(false)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onAction(WaxAction.SetSettingsVisible(false)) },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {},
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = MaterialTheme.colorScheme.surface,
        ) {
            SettingsSheetBody(
                billing = billing,
                cloudSync = cloudSync,
                useDynamicColor = useDynamicColor,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun SettingsSheetBody(
    billing: BillingUiState,
    cloudSync: CloudSyncUiState,
    useDynamicColor: Boolean,
    onAction: (WaxAction) -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ProSheetHeader(isPro = billing.isPro, onDismiss = { onAction(WaxAction.SetSettingsVisible(false)) })
        if (billing.isPendingPurchase) PendingPurchaseNotice()
        billing.offers.forEach { offer ->
            OfferCard(
                offer = offer,
                isActive = billing.activeProductId == offer.productId,
                onClick = { if (activity != null) onAction(WaxAction.LaunchPurchase(activity, offer.productId)) },
            )
        }
        SheetUtilityButtons(
            onRestorePurchases = { onAction(WaxAction.RestorePurchases) },
            onRefreshWidget = { onAction(WaxAction.RefreshWidget(context)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        SettingToggleRow(
            title = stringResource(R.string.debug_pro_title),
            subtitle = stringResource(R.string.debug_pro_subtitle),
            checked = billing.debugProPreview,
            testTag = "switch_debug_pro_preview",
            onCheckedChange = { onAction(WaxAction.ToggleDebugPro(it)) },
        )
        SettingToggleRow(
            title = stringResource(R.string.dynamic_color_title),
            subtitle = stringResource(R.string.dynamic_color_subtitle),
            checked = useDynamicColor,
            testTag = "switch_dynamic_color",
            onCheckedChange = { onAction(WaxAction.ToggleDynamicColor(it)) },
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        CloudSyncSection(
            cloudSync = cloudSync,
            isPro = billing.isPro,
            onSignInGoogle = { onAction(WaxAction.SignInGoogle(context)) },
            onSyncCloud = { onAction(WaxAction.SyncCloud(context)) },
            onSignOutCloud = { onAction(WaxAction.SignOutCloud) },
        )
        PrivacyFooter(onOpenPrivacy = {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix"),
            )
            runCatching { context.startActivity(intent) }
        })
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SheetUtilityButtons(
    onRestorePurchases: () -> Unit,
    onRefreshWidget: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            onClick = onRestorePurchases,
            modifier = Modifier.height(48.dp).testTag("btn_restore_purchases"),
        ) {
            Text(stringResource(R.string.btn_restore_purchases))
        }
        OutlinedButton(
            onClick = onRefreshWidget,
            modifier = Modifier.height(48.dp).testTag("btn_refresh_widget"),
        ) {
            Text(stringResource(R.string.btn_refresh_widget))
        }
    }
}

@Composable
private fun ProSheetHeader(isPro: Boolean, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.pro_sheet_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = if (isPro) stringResource(R.string.pro_status_unlocked) else stringResource(R.string.pro_status_free),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(onClick = onDismiss, modifier = Modifier.testTag("btn_close_settings")) {
            Text(stringResource(R.string.btn_close))
        }
    }
}

@Composable
private fun PendingPurchaseNotice() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.billing_pending_notice),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp),
        )
    }
}

@Composable
private fun PrivacyFooter(onOpenPrivacy: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        TextButton(onClick = onOpenPrivacy, modifier = Modifier.height(48.dp)) {
            Text(stringResource(R.string.btn_privacy_policy))
        }
        Text(
            text = "WaxMatrix v${BuildConfig.VERSION_NAME} · Northfield Software LTD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OfferCard(
    offer: BillingProductOffer,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = when {
        isActive -> MaterialTheme.colorScheme.secondary
        offer.isBestValue -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("offer_${offer.productId}")
            .clickable(onClick = onClick)
            .border(
                width = if (offer.isBestValue || isActive) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(14.dp),
            ),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = offer.title, style = MaterialTheme.typography.titleMedium)
                    if (offer.isBestValue) {
                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = stringResource(R.string.badge_best_value),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = if (isActive) "Active Plan" else offer.productId,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = offer.displayPrice,
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    color = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CloudSyncSection(
    cloudSync: CloudSyncUiState,
    isPro: Boolean,
    onSignInGoogle: () -> Unit,
    onSyncCloud: () -> Unit,
    onSignOutCloud: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = stringResource(R.string.cloud_sync_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = cloudSync.signedInEmail?.let { "Connected: $it" } ?: stringResource(R.string.cloud_sync_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (cloudSync.signedInEmail == null) {
                OutlinedButton(
                    onClick = onSignInGoogle,
                    modifier = Modifier.height(48.dp).testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.btn_google_signin))
                }
            } else {
                Button(
                    onClick = onSyncCloud,
                    enabled = !cloudSync.isSyncing && isPro,
                    modifier = Modifier.height(48.dp).testTag("btn_cloud_sync_now"),
                ) {
                    Text(stringResource(R.string.btn_sync_now))
                }
                OutlinedButton(onClick = onSignOutCloud, modifier = Modifier.height(48.dp)) {
                    Text(stringResource(R.string.btn_sign_out))
                }
            }
        }
    }
}
