package com.northfield.waxmatrix.domain

import kotlin.math.roundToInt

/**
 * Pure-Kotlin Crate Valuation & Era Distribution Analytics Engine.
 */
object CrateValuationCalculator {

    fun summarize(records: List<CrateRecord>): CrateAnalytics {
        if (records.isEmpty()) {
            return CrateAnalytics(
                recordCount = 0,
                totalValueUsd = 0.0,
                medianValueUsd = 0.0,
                firstPressCount = 0,
                eraBreakdown = emptyList(),
                gradeBreakdown = emptyList(),
            )
        }

        val sortedValues = records.map { it.estimatedValueUsd.coerceAtLeast(0.0) }.sorted()
        val total = sortedValues.sum()
        val mid = sortedValues.size / 2
        val median = if (sortedValues.size % 2 == 1) {
            sortedValues[mid]
        } else {
            (sortedValues[mid - 1] + sortedValues[mid]) / 2.0
        }

        val firstPressCount = records.count { it.pressingVerdict == PressingVerdict.FIRST_PRESS_CANDIDATE }

        val eraGroups = records.groupBy { classifyEra(it.eraEstimate) }
            .map { (bucketLabel, items) ->
                EraBucket(
                    label = bucketLabel,
                    count = items.size,
                    totalValueUsd = roundCents(items.sumOf { it.estimatedValueUsd }),
                )
            }
            .sortedByDescending { it.totalValueUsd }

        val gradeGroups = records.groupBy { it.mediaGrade }
            .map { (grade, items) -> GradeBucket(grade = grade, count = items.size) }
            .sortedByDescending { it.grade.rank }

        return CrateAnalytics(
            recordCount = records.size,
            totalValueUsd = roundCents(total),
            medianValueUsd = roundCents(median),
            firstPressCount = firstPressCount,
            eraBreakdown = eraGroups,
            gradeBreakdown = gradeGroups,
        )
    }

    private fun classifyEra(era: String): String {
        val yearMatch = Regex("""(19\d\d|20\d\d)""").find(era)?.value?.toIntOrNull()
        return when {
            yearMatch == null -> "Unclassified Era"
            yearMatch < 1965 -> "1950s–1964 Mono/Early"
            yearMatch < 1975 -> "1965–1974 Analog Golden"
            yearMatch < 1985 -> "1975–1984 Late Analog"
            else -> "1985–Present Modern"
        }
    }

    private fun roundCents(value: Double): Double = (value * 100.0).roundToInt() / 100.0
}
