package com.northfield.waxmatrix.domain

import kotlin.math.roundToInt

/**
 * Deterministic Goldmine Record Grading & Valuation Engine.
 * Applies strict collector ceilings so severe defects (audible scratches, groove wear,
 * seam splits, water stains) always cap the resulting Goldmine tier conservatively.
 */
object GoldmineGradingEngine {

    fun evaluate(
        selectedDefects: Set<VinylDefect>,
        baseMintValueUsd: Double,
    ): GoldmineResult {
        val safeBase = baseMintValueUsd.coerceIn(0.0, 250_000.0)
        val mediaDefects = selectedDefects.filter { it.category == DefectCategory.MEDIA }
        val sleeveDefects = selectedDefects.filter { it.category == DefectCategory.SLEEVE }

        val mediaScore = (100 - mediaDefects.sumOf { it.pointDeduction }).coerceIn(0, 100)
        val sleeveScore = (100 - sleeveDefects.sumOf { it.pointDeduction }).coerceIn(0, 100)

        val mediaRaw = scoreToGrade(mediaScore, allowMint = mediaDefects.isEmpty())
        val sleeveRaw = scoreToGrade(sleeveScore, allowMint = sleeveDefects.isEmpty())

        val mediaCap = mediaDefects.minByOrNull { it.maxAllowedGrade.rank }?.maxAllowedGrade ?: GoldmineGrade.M
        val sleeveCap = sleeveDefects.minByOrNull { it.maxAllowedGrade.rank }?.maxAllowedGrade ?: GoldmineGrade.M

        val mediaGrade = if (mediaRaw.rank <= mediaCap.rank) mediaRaw else mediaCap
        val sleeveGrade = if (sleeveRaw.rank <= sleeveCap.rank) sleeveRaw else sleeveCap

        // Goldmine dealer rule: overall grade follows media heavily, pulled down by severe sleeve damage.
        val overallRank = if (sleeveGrade.rank + 1 < mediaGrade.rank) {
            (mediaGrade.rank - 1).coerceAtLeast(sleeveGrade.rank)
        } else {
            mediaGrade.rank
        }
        val overallGrade = GoldmineGrade.entries.first { it.rank == overallRank }

        val multiplier = (mediaGrade.valueMultiplier * 0.75) + (sleeveGrade.valueMultiplier * 0.25)
        val estimatedUsd = ((safeBase * multiplier) * 100.0).roundToInt() / 100.0

        val summary = if (selectedDefects.isEmpty()) {
            "Unblemished Mint/Near-Mint inspection"
        } else {
            selectedDefects.joinToString(" · ") { it.label }
        }

        return GoldmineResult(
            mediaGrade = mediaGrade,
            sleeveGrade = sleeveGrade,
            overallGrade = overallGrade,
            mediaScore = mediaScore,
            sleeveScore = sleeveScore,
            valueMultiplier = (multiplier * 1000.0).roundToInt() / 1000.0,
            estimatedValueUsd = estimatedUsd,
            defectSummary = summary,
        )
    }

    private fun scoreToGrade(score: Int, allowMint: Boolean): GoldmineGrade = when {
        score >= 98 && allowMint -> GoldmineGrade.NM
        score >= 90 -> GoldmineGrade.NM
        score >= 76 -> GoldmineGrade.VG_PLUS
        score >= 56 -> GoldmineGrade.VG
        score >= 38 -> GoldmineGrade.G_PLUS
        score >= 20 -> GoldmineGrade.G
        else -> GoldmineGrade.P
    }
}
