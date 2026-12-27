package com.northfield.waxmatrix.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.waxmatrix.R
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.ui.theme.TabularMetricStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Interactive Compose Canvas Turntable Platter Radial Dial with concentric pressing-ring
 * overlay (1.00" RCA Deep Groove through 2.875" Monarch/Specialty) and spring-detent haptics.
 */
@Composable
fun TurntablePlatterDial(
    selectedRing: PressingRingProfile,
    ringMatchesEra: Boolean,
    onSelectRing: (PressingRingProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val animatedAngle by animateFloatAsState(
        targetValue = selectedRing.dialAngleDegrees,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "platterAngle",
    )
    val accentTeal = MaterialTheme.colorScheme.secondary
    val statusRingColor = if (ringMatchesEra) accentTeal else MaterialTheme.colorScheme.error

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                RoundedCornerShape(20.dp),
            ),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DialHeaderRow(selectedRing = selectedRing, statusRingColor = statusRingColor)
            Spacer(modifier = Modifier.height(12.dp))
            PlatterCanvasBox(
                selectedRing = selectedRing,
                animatedAngle = animatedAngle,
                statusRingColor = statusRingColor,
                onRingSnap = { snapped ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectRing(snapped)
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            RingDetentChipStrip(
                selectedRing = selectedRing,
                onSelect = { profile ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelectRing(profile)
                },
            )
        }
    }
}

@Composable
private fun DialHeaderRow(
    selectedRing: PressingRingProfile,
    statusRingColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.dial_header_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedContent(targetState = selectedRing, label = "ringReadout") { ring ->
                Text(
                    text = ring.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = statusRingColor.copy(alpha = 0.14f),
            modifier = Modifier.border(1.dp, statusRingColor, RoundedCornerShape(10.dp)),
        ) {
            AnimatedContent(targetState = selectedRing.shortCode, label = "ringCodeMetric") { code ->
                Text(
                    text = code,
                    style = TabularMetricStyle.copy(
                        fontSize = MaterialTheme.typography.titleSmall.fontSize,
                        color = statusRingColor,
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun PlatterCanvasBox(
    selectedRing: PressingRingProfile,
    animatedAngle: Float,
    statusRingColor: Color,
    onRingSnap: (PressingRingProfile) -> Unit,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentTerracotta = MaterialTheme.colorScheme.primaryContainer
    val surfaceColor = MaterialTheme.colorScheme.surface
    val dialCd = stringResource(R.string.cd_turntable_dial, selectedRing.label)
    val currentRing by rememberUpdatedState(selectedRing)
    val currentOnSnap by rememberUpdatedState(onRingSnap)

    Box(
        modifier = Modifier
            .size(196.dp)
            .testTag("turntable_platter_dial")
            .semantics { contentDescription = dialCd }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val snapped = angleToNearestRing(Offset(size.width / 2f, size.height / 2f), offset)
                    if (snapped != currentRing) currentOnSnap(snapped)
                }
            }
            .pointerInput(Unit) {
                handlePlatterScrubGesture(
                    currentRing = { currentRing },
                    onRingSnap = { currentOnSnap(it) },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(192.dp)) {
            drawPlatterGroovesAndRings(
                selectedRing = selectedRing,
                animatedAngle = animatedAngle,
                accentTerracotta = accentTerracotta,
                statusRingColor = statusRingColor,
                surfaceColor = surfaceColor,
                primaryColor = primaryColor,
            )
        }
    }
}

private suspend fun PointerInputScope.handlePlatterScrubGesture(
    currentRing: () -> PressingRingProfile,
    onRingSnap: (PressingRingProfile) -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        var decided = false
        var tracking = true
        while (tracking) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
            if (change == null || !change.pressed) {
                tracking = false
            } else {
                if (!decided) {
                    val dx = abs(change.position.x - down.position.x)
                    val dy = abs(change.position.y - down.position.y)
                    if (dx > viewConfiguration.touchSlop || dy > viewConfiguration.touchSlop) {
                        decided = true
                        tracking = dx >= dy * 0.75f
                    }
                }
                if (decided && tracking) {
                    change.consume()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val snapped = angleToNearestRing(center, change.position)
                    if (snapped != currentRing()) onRingSnap(snapped)
                }
            }
        }
    }
}

private fun DrawScope.drawPlatterGroovesAndRings(
    selectedRing: PressingRingProfile,
    animatedAngle: Float,
    accentTerracotta: Color,
    statusRingColor: Color,
    surfaceColor: Color,
    primaryColor: Color,
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerRadius = size.minDimension * 0.47f
    drawCircle(color = Color(0xFF1A1614), radius = outerRadius, center = center)

    for (deg in 0 until 360 step 15) {
        val rad = deg * (PI / 180.0)
        val p1 = Offset(center.x + (outerRadius - 6f) * cos(rad).toFloat(), center.y + (outerRadius - 6f) * sin(rad).toFloat())
        val p2 = Offset(center.x + (outerRadius - 1.5f) * cos(rad).toFloat(), center.y + (outerRadius - 1.5f) * sin(rad).toFloat())
        drawLine(
            color = if (deg % 45 == 0) accentTerracotta else Color(0xFF4E463F),
            start = p1,
            end = p2,
            strokeWidth = if (deg % 45 == 0) 2.5f else 1.2f,
        )
    }

    listOf(0.88f, 0.77f, 0.66f).forEach { factor ->
        drawCircle(color = Color(0xFF332C27), radius = outerRadius * factor, center = center, style = Stroke(width = 1.4f))
    }
    drawCircle(color = Color(0xFF28221E), radius = outerRadius * 0.56f, center = center, style = Stroke(width = 10f))

    val labelRadius = outerRadius * 0.47f
    drawCircle(color = accentTerracotta, radius = labelRadius, center = center)

    val ringRadii = listOf(
        PressingRingProfile.RCA_DEEP_GROOVE to labelRadius * 0.34f,
        PressingRingProfile.COLUMBIA_SIX_EYE to labelRadius * 0.50f,
        PressingRingProfile.CAPITOL_SCRANTON to labelRadius * 0.74f,
        PressingRingProfile.MONARCH_SPECIALTY to labelRadius * 0.88f,
        PressingRingProfile.MODERN_FLAT to labelRadius * 0.97f,
    )
    ringRadii.forEach { (profile, radius) ->
        val isSelected = profile == selectedRing
        drawCircle(
            color = if (isSelected) statusRingColor else Color(0xFF14110F).copy(alpha = 0.45f),
            radius = radius,
            center = center,
            style = Stroke(
                width = if (isSelected) 4.2f else 1.5f,
                pathEffect = if (profile == PressingRingProfile.MODERN_FLAT) PathEffect.dashPathEffect(floatArrayOf(6f, 6f)) else null,
            ),
        )
    }

    val needleRad = (animatedAngle - 90f) * (PI / 180.0)
    val needleStart = Offset(
        center.x + (labelRadius * 0.25f) * cos(needleRad).toFloat(),
        center.y + (labelRadius * 0.25f) * sin(needleRad).toFloat(),
    )
    val needleEnd = Offset(
        center.x + (outerRadius * 0.93f) * cos(needleRad).toFloat(),
        center.y + (outerRadius * 0.93f) * sin(needleRad).toFloat(),
    )
    drawLine(color = surfaceColor, start = needleStart, end = needleEnd, strokeWidth = 3.5f, cap = StrokeCap.Round)
    drawCircle(color = primaryColor, radius = 7f, center = needleEnd)
    drawCircle(color = surfaceColor, radius = 9f, center = center)
    drawCircle(color = Color(0xFF14110F), radius = 3.5f, center = center)
}

@Composable
private fun RingDetentChipStrip(
    selectedRing: PressingRingProfile,
    onSelect: (PressingRingProfile) -> Unit,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PressingRingProfile.entries.forEach { profile ->
            val selected = profile == selectedRing
            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ring_chip_${profile.name}")
                    .clickable { if (profile != selectedRing) onSelect(profile) }
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) primaryColor else outlineColor.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                    ),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) primaryColor else MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = profile.shortCode,
                        style = TabularMetricStyle.copy(
                            fontSize = MaterialTheme.typography.labelLarge.fontSize,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                    Text(
                        text = profile.eraHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

private fun angleToNearestRing(center: Offset, pointer: Offset): PressingRingProfile {
    val dx = pointer.x - center.x
    val dy = pointer.y - center.y
    val rawDeg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() + 90f
    val normalized = ((rawDeg % 360f) + 360f) % 360f
    return PressingRingProfile.entries.minByOrNull { profile ->
        val diff = abs(profile.dialAngleDegrees - normalized)
        minOf(diff, 360f - diff)
    } ?: PressingRingProfile.CAPITOL_SCRANTON
}
