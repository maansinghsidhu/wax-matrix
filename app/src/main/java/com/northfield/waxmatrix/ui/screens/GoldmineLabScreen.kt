package com.northfield.waxmatrix.ui.screens

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.domain.DeadwaxScanResult
import com.northfield.waxmatrix.domain.DefectCategory
import com.northfield.waxmatrix.domain.GoldmineResult
import com.northfield.waxmatrix.domain.VinylDefect
import com.northfield.waxmatrix.ui.GoldmineLabUiState
import com.northfield.waxmatrix.ui.theme.TabularMetricStyle
import java.io.File
import java.util.Locale

@Composable
fun GoldmineLabScreen(
    state: GoldmineLabUiState,
    isPro: Boolean,
    onBaseValueChange: (String) -> Unit,
    onToggleDefect: (VinylDefect) -> Unit,
    onSelectPhoto: (Uri?) -> Unit,
    onRunAiScan: () -> Unit,
    onApplyAiScan: () -> Unit,
    onOpenProPass: () -> Unit,
    onSaveGradedRecord: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GoldmineLedgerCard(
            result = state.gradeResult,
            baseMintInput = state.baseMintValueInput,
            onBaseValueChange = onBaseValueChange,
            onSaveGradedRecord = onSaveGradedRecord,
        )

        DefectChecklistSection(
            title = stringResource(R.string.media_defects_title),
            defects = VinylDefect.entries.filter { it.category == DefectCategory.MEDIA },
            selectedDefects = state.selectedDefects,
            onToggleDefect = onToggleDefect,
        )

        DefectChecklistSection(
            title = stringResource(R.string.sleeve_defects_title),
            defects = VinylDefect.entries.filter { it.category == DefectCategory.SLEEVE },
            selectedDefects = state.selectedDefects,
            onToggleDefect = onToggleDefect,
        )

        AiDeadwaxScannerCard(
            state = state,
            isPro = isPro,
            onSelectPhoto = onSelectPhoto,
            onRunAiScan = onRunAiScan,
            onApplyAiScan = onApplyAiScan,
            onOpenProPass = onOpenProPass,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun GoldmineLedgerCard(
    result: GoldmineResult,
    baseMintInput: String,
    onBaseValueChange: (String) -> Unit,
    onSaveGradedRecord: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GoldmineHeaderRow(result = result)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GradeSubBadge(
                    label = stringResource(R.string.label_media),
                    gradeCode = result.mediaGrade.code,
                    score = result.mediaScore,
                    testTag = "goldmine_media_badge",
                    modifier = Modifier.weight(1f),
                )
                GradeSubBadge(
                    label = stringResource(R.string.label_sleeve),
                    gradeCode = result.sleeveGrade.code,
                    score = result.sleeveScore,
                    testTag = "goldmine_sleeve_badge",
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = baseMintInput,
                onValueChange = onBaseValueChange,
                label = { Text(stringResource(R.string.field_base_nm_usd)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_base_nm_value"),
            )

            Button(
                onClick = onSaveGradedRecord,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_graded_record"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(stringResource(R.string.btn_save_graded_to_vault))
            }
        }
    }
}

@Composable
private fun GoldmineHeaderRow(result: GoldmineResult) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.goldmine_kicker),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedContent(targetState = result.overallGrade.displayName, label = "gradeTitle") { title ->
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.testTag("goldmine_overall_grade"),
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.secondary,
        ) {
            Text(
                text = "\$${String.format(Locale.US, "%.2f", result.estimatedValueUsd)}",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.titleMedium.fontSize,
                    color = MaterialTheme.colorScheme.onSecondary,
                ),
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("goldmine_estimated_value"),
            )
        }
    }
}

@Composable
private fun GradeSubBadge(
    label: String,
    gradeCode: String,
    score: Int,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "$gradeCode ($score/100)",
                style = TabularMetricStyle.copy(
                    fontSize = MaterialTheme.typography.titleSmall.fontSize,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier.testTag("${testTag}_value"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DefectChecklistSection(
    title: String,
    defects: List<VinylDefect>,
    selectedDefects: Set<VinylDefect>,
    onToggleDefect: (VinylDefect) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                defects.forEach { defect ->
                    val selected = defect in selectedDefects
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("defect_${defect.name}")
                            .clickable { onToggleDefect(defect) }
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(12.dp),
                            ),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${defect.label} (-${defect.pointDeduction})",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiDeadwaxScannerCard(
    state: GoldmineLabUiState,
    isPro: Boolean,
    onSelectPhoto: (Uri?) -> Unit,
    onRunAiScan: () -> Unit,
    onApplyAiScan: () -> Unit,
    onOpenProPass: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AiScannerHeader(isPro = isPro)
            Text(
                text = stringResource(R.string.ai_scanner_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AiPhotoActionRow(onSelectPhoto = onSelectPhoto)
            if (state.selectedPhotoUri != null) {
                Text(
                    text = stringResource(R.string.photo_staged_hint),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            AiAnalyzeButton(
                isPro = isPro,
                isScanning = state.isScanningAi,
                onClick = if (isPro) onRunAiScan else onOpenProPass,
            )
            state.aiError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            state.aiScanResult?.let { scan ->
                AiResultPreview(scan = scan, onApplyAiScan = onApplyAiScan)
            }
        }
    }
}

@Composable
private fun AiScannerHeader(isPro: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.ai_scanner_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = if (isPro) "PRO ACTIVE" else "PRO",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPro) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiPhotoActionRow(onSelectPhoto: (Uri?) -> Unit) {
    val context = LocalContext.current
    var pendingCaptureUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onSelectPhoto(uri) }
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { ok -> if (ok && pendingCaptureUri != null) onSelectPhoto(pendingCaptureUri) }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            val uri = createTempCaptureUri(context)
            pendingCaptureUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_pick_deadwax_photo"),
        ) { Text(stringResource(R.string.btn_pick_photo)) }
        OutlinedButton(
            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_capture_deadwax_photo"),
        ) { Text(stringResource(R.string.btn_capture_photo)) }
    }
}

@Composable
private fun AiAnalyzeButton(
    isPro: Boolean,
    isScanning: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isScanning,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("btn_run_ai_scan"),
    ) {
        if (isScanning) {
            CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Text(
            if (isPro) stringResource(R.string.btn_analyze_deadwax_ai) else stringResource(R.string.btn_unlock_ai_scanner),
        )
    }
}

@Composable
private fun AiResultPreview(
    scan: DeadwaxScanResult,
    onApplyAiScan: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_scan_result_card")
            .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${scan.sourceLabel} · ${scan.confidencePercent}% confidence",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Text(
                text = "Side A: ${scan.sideAMatrix}",
                style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
            )
            Text(
                text = "Side B: ${scan.sideBMatrix}",
                style = TabularMetricStyle.copy(fontSize = MaterialTheme.typography.bodyMedium.fontSize),
            )
            Text(
                text = "${scan.pressingPlant} · ${scan.engineer} (${scan.estimatedYear})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = scan.rawNotes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onApplyAiScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_apply_ai_scan"),
            ) {
                Text(stringResource(R.string.btn_apply_to_deck))
            }
        }
    }
}

private fun createTempCaptureUri(context: Context): Uri {
    val dir = File(context.cacheDir, "captures").apply { mkdirs() }
    val file = File(dir, "deadwax_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
