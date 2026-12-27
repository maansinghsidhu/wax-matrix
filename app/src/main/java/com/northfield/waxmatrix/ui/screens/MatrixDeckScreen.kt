package com.northfield.waxmatrix.ui.screens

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.domain.MatrixParseResult
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict
import com.northfield.waxmatrix.ui.MatrixDeckUiState
import com.northfield.waxmatrix.ui.components.TurntablePlatterDial
import com.northfield.waxmatrix.ui.theme.TabularMetricStyle

@Composable
fun MatrixDeckScreen(
    state: MatrixDeckUiState,
    onSelectRing: (PressingRingProfile) -> Unit,
    onArtistChange: (String) -> Unit,
    onAlbumChange: (String) -> Unit,
    onSideAChange: (String) -> Unit,
    onSideBChange: (String) -> Unit,
    onApplyPreset: (String, String, String, String, PressingRingProfile, Double) -> Unit,
    onDecodeClick: () -> Unit,
    onSaveToVault: () -> Unit,
    onOpenGrader: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TurntablePlatterDial(
            selectedRing = state.selectedRing,
            ringMatchesEra = state.parseResult.ringMatchesEra,
            onSelectRing = onSelectRing,
        )

        PresetStrip(onApplyPreset = onApplyPreset)

        ScratchpadCard(
            state = state,
            onArtistChange = onArtistChange,
            onAlbumChange = onAlbumChange,
            onSideAChange = onSideAChange,
            onSideBChange = onSideBChange,
            onDecodeClick = onDecodeClick,
        )

        MatrixVerdictCard(
            result = state.parseResult,
            onSaveToVault = onSaveToVault,
            onOpenGrader = onOpenGrader,
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetStrip(
    onApplyPreset: (String, String, String, String, PressingRingProfile, Double) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.presets_title),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PresetChip(
                label = "Zeppelin II · RL",
                testTag = "preset_zeppelin_rl",
                onClick = {
                    onApplyPreset(
                        "Led Zeppelin",
                        "Led Zeppelin II",
                        "ST-A-691671-1A RL MR",
                        "ST-A-691672-1A RL LH MR",
                        PressingRingProfile.MONARCH_SPECIALTY,
                        1400.0,
                    )
                },
            )
            PresetChip(
                label = "Kind of Blue · 6-Eye",
                testTag = "preset_miles_6eye",
                onClick = {
                    onApplyPreset(
                        "Miles Davis",
                        "Kind of Blue",
                        "XLP-47324-1A CTH",
                        "XLP-47325-1A CTH",
                        PressingRingProfile.COLUMBIA_SIX_EYE,
                        900.0,
                    )
                },
            )
            PresetChip(
                label = "Club Reissue · CRC",
                testTag = "preset_club_reissue",
                onClick = {
                    onApplyPreset(
                        "Pink Floyd",
                        "Meddle",
                        "SMAS-1-832-RE1 CRC",
                        "SMAS-2-832-RE1 CRC",
                        PressingRingProfile.CAPITOL_SCRANTON,
                        45.0,
                    )
                },
            )
        }
    }
}

@Composable
private fun PresetChip(
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ScratchpadCard(
    state: MatrixDeckUiState,
    onArtistChange: (String) -> Unit,
    onAlbumChange: (String) -> Unit,
    onSideAChange: (String) -> Unit,
    onSideBChange: (String) -> Unit,
    onDecodeClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.scratchpad_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            OutlinedTextField(
                value = state.artist,
                onValueChange = onArtistChange,
                label = { Text(stringResource(R.string.field_artist)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_artist"),
            )
            OutlinedTextField(
                value = state.albumTitle,
                onValueChange = onAlbumChange,
                label = { Text(stringResource(R.string.field_album)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_album"),
            )
            OutlinedTextField(
                value = state.sideAInput,
                onValueChange = onSideAChange,
                label = { Text(stringResource(R.string.field_side_a)) },
                placeholder = { Text("ST-A-691671-1A RL MR") },
                singleLine = true,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_side_a"),
            )
            OutlinedTextField(
                value = state.sideBInput,
                onValueChange = onSideBChange,
                label = { Text(stringResource(R.string.field_side_b)) },
                placeholder = { Text("ST-A-691672-1A LH MR") },
                singleLine = true,
                textStyle = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_side_b"),
            )
            OutlinedButton(
                onClick = onDecodeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_decode_matrix"),
            ) {
                Text(stringResource(R.string.btn_decode_runout))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatrixVerdictCard(
    result: MatrixParseResult,
    onSaveToVault: () -> Unit,
    onOpenGrader: () -> Unit,
) {
    val badgeColor = when (result.pressingVerdict) {
        PressingVerdict.FIRST_PRESS_CANDIDATE -> MaterialTheme.colorScheme.secondary
        PressingVerdict.EARLY_REPRESS -> MaterialTheme.colorScheme.primary
        PressingVerdict.REISSUE_OR_CLUB -> MaterialTheme.colorScheme.error
        PressingVerdict.UNCONFIRMED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("verdict_card")
            .border(1.5.dp, badgeColor.copy(alpha = 0.65f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            VerdictHeaderRow(result = result, badgeColor = badgeColor)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            MetricLine(stringResource(R.string.label_catalog), result.catalogNumber)
            MetricLine(stringResource(R.string.label_plant), result.pressingPlant)
            MetricLine(stringResource(R.string.label_engineer), result.engineer)
            MetricLine(stringResource(R.string.label_stamper), result.stamperInfo)
            MetricLine(stringResource(R.string.label_ring_check), result.ringMatchStatus)
            MetricLine(stringResource(R.string.label_era), result.eraEstimate)

            result.notes.forEach { note ->
                Text(
                    text = "• $note",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            VerdictActionRow(onSaveToVault = onSaveToVault, onOpenGrader = onOpenGrader)
        }
    }
}

@Composable
private fun VerdictHeaderRow(
    result: MatrixParseResult,
    badgeColor: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.verdict_kicker),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = result.pressingVerdict.displayTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = badgeColor,
                modifier = Modifier.testTag("verdict_title"),
            )
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = badgeColor.copy(alpha = 0.14f),
            modifier = Modifier.border(1.dp, badgeColor, RoundedCornerShape(10.dp)),
        ) {
            AnimatedContent(targetState = result.confidencePercent, label = "confidenceRoll") { pct ->
                Text(
                    text = "$pct%",
                    style = TabularMetricStyle.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize,
                        color = badgeColor,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("verdict_confidence"),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerdictActionRow(
    onSaveToVault: () -> Unit,
    onOpenGrader: () -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onSaveToVault,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_save_to_crate"),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(stringResource(R.string.btn_save_crate))
        }
        OutlinedButton(
            onClick = onOpenGrader,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_send_to_grader"),
        ) {
            Text(stringResource(R.string.btn_grade_condition))
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.36f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(0.64f),
        )
    }
}
