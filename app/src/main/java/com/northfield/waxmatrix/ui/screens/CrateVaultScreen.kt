package com.northfield.waxmatrix.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.domain.CrateAnalytics
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.CrateSanitizer
import com.northfield.waxmatrix.domain.PressingVerdict
import com.northfield.waxmatrix.ui.CrateVaultUiState
import com.northfield.waxmatrix.ui.theme.TabularMetricStyle
import java.util.Locale

@Composable
fun CrateVaultScreen(
    state: CrateVaultUiState,
    isPro: Boolean,
    onSearchChange: (String) -> Unit,
    onFilterChange: (PressingVerdict?) -> Unit,
    onPinNowSpinning: (CrateRecord) -> Unit,
    onRequestDelete: (CrateRecord) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    onGoToDeck: () -> Unit,
    onSeedSampleCrate: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onDismissPlainText: () -> Unit,
    onGeneratePdf: () -> Unit,
    onClearExportUris: () -> Unit,
    onImportCsvText: (String) -> Unit,
    onOpenProPass: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val importCsvLauncher = rememberCsvImportLauncher(onImportCsvText = onImportCsvText)

    VaultShareEffects(
        pdfUri = state.lastGeneratedPdfUri,
        csvUri = state.lastGeneratedCsvUri,
        onClearExportUris = onClearExportUris,
    )

    state.pendingDeleteRecord?.let { target ->
        DeletePressingDialog(target = target, onDismiss = onDismissDelete, onConfirm = onConfirmDelete)
    }

    state.plainTextExportPreview?.let { text ->
        PlainTextExportDialog(text = text, onDismiss = onDismissPlainText)
    }

    VaultRecordList(
        state = state,
        isPro = isPro,
        modifier = modifier,
        onSearchChange = onSearchChange,
        onFilterChange = onFilterChange,
        onPinNowSpinning = onPinNowSpinning,
        onRequestDelete = onRequestDelete,
        onGoToDeck = onGoToDeck,
        onSeedSampleCrate = onSeedSampleCrate,
        onExportCsv = onExportCsv,
        onExportPlainText = onExportPlainText,
        onGeneratePdf = onGeneratePdf,
        onImportCsv = {
            importCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
        },
        onOpenProPass = onOpenProPass,
    )
}

@Composable
private fun rememberCsvImportLauncher(onImportCsvText: (String) -> Unit) =
    LocalContext.current.let { context ->
        rememberLauncherForActivityResult(contract = ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        if (bytes.size > CrateSanitizer.MAX_IMPORT_BYTES) {
                            onImportCsvText(String(bytes, 0, CrateSanitizer.MAX_IMPORT_BYTES + 1, Charsets.UTF_8))
                        } else {
                            onImportCsvText(bytes.toString(Charsets.UTF_8))
                        }
                    }
                }
            }
        }
    }

@Composable
private fun VaultRecordList(
    state: CrateVaultUiState,
    isPro: Boolean,
    modifier: Modifier,
    onSearchChange: (String) -> Unit,
    onFilterChange: (PressingVerdict?) -> Unit,
    onPinNowSpinning: (CrateRecord) -> Unit,
    onRequestDelete: (CrateRecord) -> Unit,
    onGoToDeck: () -> Unit,
    onSeedSampleCrate: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onGeneratePdf: () -> Unit,
    onImportCsv: () -> Unit,
    onOpenProPass: () -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CrateSummaryCard(
                analytics = state.analytics,
                isPro = isPro,
                onExportCsv = onExportCsv,
                onExportPlainText = onExportPlainText,
                onGeneratePdf = onGeneratePdf,
                onImportCsv = onImportCsv,
                onOpenProPass = onOpenProPass,
            )
        }
        if (state.analytics.recordCount > 0) {
            item {
                VaultSearchAndFilter(
                    query = state.searchQuery,
                    selectedFilter = state.verdictFilter,
                    onSearchChange = onSearchChange,
                    onFilterChange = onFilterChange,
                )
            }
        }
        if (state.records.isEmpty()) {
            item {
                EmptyVaultCard(
                    hasAnyRecords = state.analytics.recordCount > 0,
                    onGoToDeck = onGoToDeck,
                    onSeedSampleCrate = onSeedSampleCrate,
                )
            }
        } else {
            items(state.records, key = { it.id }) { record ->
                CrateRecordCard(
                    record = record,
                    onPinNowSpinning = { onPinNowSpinning(record) },
                    onDeleteClick = { onRequestDelete(record) },
                )
            }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrateSummaryCard(
    analytics: CrateAnalytics,
    isPro: Boolean,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onGeneratePdf: () -> Unit,
    onImportCsv: () -> Unit,
    onOpenProPass: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryHeaderRow(analytics = analytics)
            if (isPro && analytics.eraBreakdown.isNotEmpty()) {
                EraBreakdownSection(analytics = analytics)
            }
            SummaryActionButtons(
                isPro = isPro,
                onExportCsv = onExportCsv,
                onExportPlainText = onExportPlainText,
                onImportCsv = onImportCsv,
                onGeneratePdf = onGeneratePdf,
                onOpenProPass = onOpenProPass,
            )
        }
    }
}

@Composable
private fun SummaryHeaderRow(analytics: CrateAnalytics) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = stringResource(R.string.vault_valuation_kicker),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "\$${String.format(Locale.US, "%.2f", analytics.totalValueUsd)}",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.headlineMedium.fontSize,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.testTag("vault_total_value"),
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${analytics.recordCount} LPs · ${analytics.firstPressCount} 1st-Press",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.labelLarge.fontSize,
                    color = MaterialTheme.colorScheme.secondary,
                ),
                modifier = Modifier.testTag("vault_record_counts"),
            )
            Text(
                text = "Median \$${String.format(Locale.US, "%.2f", analytics.medianValueUsd)}",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun EraBreakdownSection(analytics: CrateAnalytics) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    Text(
        text = stringResource(R.string.era_matrix_title),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
    )
    analytics.eraBreakdown.forEach { bucket ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(bucket.label, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = "${bucket.count} LP · \$${String.format(Locale.US, "%.0f", bucket.totalValueUsd)}",
                style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.labelLarge.fontSize),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SummaryActionButtons(
    isPro: Boolean,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onImportCsv: () -> Unit,
    onGeneratePdf: () -> Unit,
    onOpenProPass: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(onClick = onExportCsv, modifier = Modifier.height(48.dp).testTag("btn_export_csv")) {
            Text(stringResource(R.string.btn_export_csv))
        }
        OutlinedButton(onClick = onExportPlainText, modifier = Modifier.height(48.dp).testTag("btn_export_txt")) {
            Text(stringResource(R.string.btn_export_txt))
        }
        OutlinedButton(onClick = onImportCsv, modifier = Modifier.height(48.dp).testTag("btn_import_csv")) {
            Text(stringResource(R.string.btn_import_csv))
        }
        Button(
            onClick = if (isPro) onGeneratePdf else onOpenProPass,
            modifier = Modifier.height(48.dp).testTag("btn_export_pdf"),
        ) {
            Text(if (isPro) stringResource(R.string.btn_pdf_appraisal) else stringResource(R.string.btn_pdf_appraisal_pro))
        }
    }
}

@Composable
private fun VaultSearchAndFilter(
    query: String,
    selectedFilter: PressingVerdict?,
    onSearchChange: (String) -> Unit,
    onFilterChange: (PressingVerdict?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onSearchChange,
            label = { Text(stringResource(R.string.search_vault_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_vault_search"),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text(stringResource(R.string.filter_all)) },
            )
            PressingVerdict.entries.take(3).forEach { verdict ->
                FilterChip(
                    selected = selectedFilter == verdict,
                    onClick = { onFilterChange(if (selectedFilter == verdict) null else verdict) },
                    label = { Text(verdict.displayTitle) },
                )
            }
        }
    }
}

@Composable
private fun EmptyVaultCard(
    hasAnyRecords: Boolean,
    onGoToDeck: () -> Unit,
    onSeedSampleCrate: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_vault_card")
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (hasAnyRecords) {
                    stringResource(R.string.vault_no_matches_title)
                } else {
                    stringResource(R.string.vault_empty_title)
                },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = if (hasAnyRecords) {
                    stringResource(R.string.vault_no_matches_body)
                } else {
                    stringResource(R.string.vault_empty_body)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!hasAnyRecords) {
                Button(
                    onClick = onGoToDeck,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_empty_go_deck"),
                ) {
                    Text(stringResource(R.string.btn_decode_first_pressing))
                }
                OutlinedButton(
                    onClick = onSeedSampleCrate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_seed_sample_crate"),
                ) {
                    Text(stringResource(R.string.btn_load_sample_crate))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrateRecordCard(
    record: CrateRecord,
    onPinNowSpinning: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("crate_record_${record.id}")
            .border(
                width = if (record.isNowSpinning) 1.5.dp else 1.dp,
                color = if (record.isNowSpinning) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                },
                shape = RoundedCornerShape(18.dp),
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RecordHeaderRow(record = record)
            if (record.sideAMatrix.isNotBlank()) {
                Text(
                    text = "A: ${record.sideAMatrix}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            RecordBadgeRow(record = record)
            RecordActionsRow(
                isNowSpinning = record.isNowSpinning,
                recordId = record.id,
                onPinNowSpinning = onPinNowSpinning,
                onDeleteClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun RecordHeaderRow(record: CrateRecord) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${record.artist} — ${record.albumTitle}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "${record.catalogNumber} · ${record.pressingPlant}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = "\$${String.format(Locale.US, "%.2f", record.estimatedValueUsd)}",
            style = TabularMetricStyle.copy(
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
                color = MaterialTheme.colorScheme.secondary,
            ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordBadgeRow(record: CrateRecord) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                text = "${record.mediaGrade.code} / ${record.sleeveGrade.code}",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.labelSmall.fontSize,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
                text = "${record.ringProfile.shortCode} · ${record.pressingVerdict.displayTitle}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun RecordActionsRow(
    isNowSpinning: Boolean,
    recordId: Long,
    onPinNowSpinning: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = onPinNowSpinning, modifier = Modifier.height(48.dp)) {
            Text(
                if (isNowSpinning) stringResource(R.string.badge_now_spinning) else stringResource(R.string.btn_pin_spinning),
                fontWeight = if (isNowSpinning) FontWeight.Bold else FontWeight.Medium,
            )
        }
        TextButton(
            onClick = onDeleteClick,
            modifier = Modifier.height(48.dp).testTag("btn_delete_record_$recordId"),
        ) {
            Text(text = stringResource(R.string.btn_delete), color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun VaultShareEffects(
    pdfUri: android.net.Uri?,
    csvUri: android.net.Uri?,
    onClearExportUris: () -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(pdfUri) {
        val target = pdfUri ?: return@LaunchedEffect
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, target)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Appraisal PDF")) }
        onClearExportUris()
    }
    LaunchedEffect(csvUri) {
        val target = csvUri ?: return@LaunchedEffect
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, target)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Export Crate CSV")) }
        onClearExportUris()
    }
}

@Composable
private fun DeletePressingDialog(
    target: CrateRecord,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.delete_dialog_title)) },
        text = { Text(stringResource(R.string.delete_dialog_body, "${target.artist} — ${target.albumTitle}")) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.testTag("btn_confirm_delete"),
            ) {
                Text(stringResource(R.string.btn_delete))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_cancel)) }
        },
    )
}

@Composable
private fun PlainTextExportDialog(text: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.txt_preview_title)) },
        text = { Text(text = text.take(1500), style = MaterialTheme.typography.labelSmall) },
        confirmButton = {
            Button(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, "Share Crate Ledger")) }
                    onDismiss()
                },
            ) {
                Text(stringResource(R.string.btn_share_text))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.btn_close)) }
        },
    )
}
