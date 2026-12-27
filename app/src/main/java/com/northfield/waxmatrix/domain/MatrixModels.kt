package com.northfield.waxmatrix.domain

import kotlinx.serialization.Serializable

@Serializable
enum class PressingRingProfile(
    val diameterInches: Double,
    val label: String,
    val shortCode: String,
    val eraHint: String,
    val referencePlants: String,
    val dialAngleDegrees: Float,
) {
    RCA_DEEP_GROOVE(
        diameterInches = 1.00,
        label = "1.00\" RCA Deep Groove",
        shortCode = "1.00\"",
        eraHint = "1955–1963",
        referencePlants = "RCA Indianapolis / Rockaway / Hollywood",
        dialAngleDegrees = 35f,
    ),
    COLUMBIA_SIX_EYE(
        diameterInches = 1.375,
        label = "1.375\" Columbia Eye",
        shortCode = "1.375\"",
        eraHint = "1955–1962",
        referencePlants = "Columbia Bridgeport / Terre Haute / Pitman",
        dialAngleDegrees = 120f,
    ),
    CAPITOL_SCRANTON(
        diameterInches = 2.75,
        label = "2.75\" Capitol Press Ring",
        shortCode = "2.75\"",
        eraHint = "1958–1976",
        referencePlants = "Capitol Scranton / Los Angeles / Jacksonville",
        dialAngleDegrees = 215f,
    ),
    MONARCH_SPECIALTY(
        diameterInches = 2.875,
        label = "2.875\" Monarch / Specialty",
        shortCode = "2.875\"",
        eraHint = "1966–1984",
        referencePlants = "Monarch LA / Specialty Olyphant / PRC",
        dialAngleDegrees = 285f,
    ),
    MODERN_FLAT(
        diameterInches = 0.00,
        label = "Flat / DMM Modern Label",
        shortCode = "FLAT",
        eraHint = "1983–Present",
        referencePlants = "GZ Media / Optimal / RTI / QRP",
        dialAngleDegrees = 335f,
    ),
}

enum class PressingVerdict(val displayTitle: String) {
    FIRST_PRESS_CANDIDATE("First-Press Candidate"),
    EARLY_REPRESS("Early Analog Repress"),
    REISSUE_OR_CLUB("Club / Later Reissue"),
    UNCONFIRMED("Unconfirmed Matrix"),
}

data class MatrixParseResult(
    val normalizedSideA: String,
    val normalizedSideB: String,
    val catalogNumber: String,
    val pressingPlant: String,
    val plantCode: String,
    val engineer: String,
    val engineerCode: String,
    val stamperInfo: String,
    val ringMatchStatus: String,
    val ringMatchesEra: Boolean,
    val eraEstimate: String,
    val pressingVerdict: PressingVerdict,
    val confidencePercent: Int,
    val notes: List<String>,
)

@Serializable
enum class GoldmineGrade(
    val code: String,
    val displayName: String,
    val rank: Int,
    val valueMultiplier: Double,
) {
    M(code = "M", displayName = "Mint (M)", rank = 6, valueMultiplier = 1.35),
    NM(code = "NM", displayName = "Near Mint (NM)", rank = 5, valueMultiplier = 1.00),
    VG_PLUS(code = "VG+", displayName = "Very Good Plus (VG+)", rank = 4, valueMultiplier = 0.50),
    VG(code = "VG", displayName = "Very Good (VG)", rank = 3, valueMultiplier = 0.25),
    G_PLUS(code = "G+", displayName = "Good Plus (G+)", rank = 2, valueMultiplier = 0.15),
    G(code = "G", displayName = "Good (G)", rank = 1, valueMultiplier = 0.10),
    P(code = "P", displayName = "Poor / Fair (P)", rank = 0, valueMultiplier = 0.05),
    ;

    companion object {
        fun fromCode(code: String): GoldmineGrade =
            entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) } ?: VG_PLUS
    }
}

enum class DefectCategory {
    MEDIA,
    SLEEVE,
}

enum class VinylDefect(
    val label: String,
    val category: DefectCategory,
    val pointDeduction: Int,
    val maxAllowedGrade: GoldmineGrade,
) {
    SPINDLE_TRAILS("Light spindle trails", DefectCategory.MEDIA, 6, GoldmineGrade.NM),
    HAIRLINE_SCUFF("Paper sleeve hairline", DefectCategory.MEDIA, 12, GoldmineGrade.VG_PLUS),
    LIGHT_SURFACE_MARKS("Non-feelable surface marks", DefectCategory.MEDIA, 18, GoldmineGrade.VG_PLUS),
    EDGE_WARP("Dish / edge warp (plays)", DefectCategory.MEDIA, 24, GoldmineGrade.VG),
    GROOVE_WEAR("Light groove wear / greying", DefectCategory.MEDIA, 32, GoldmineGrade.VG),
    AUDIBLE_SCRATCH("Feelable audible scratch", DefectCategory.MEDIA, 40, GoldmineGrade.G_PLUS),
    LABEL_WRITING("Name / sticker on label", DefectCategory.MEDIA, 10, GoldmineGrade.VG_PLUS),

    CORNER_DING("Light corner ding", DefectCategory.SLEEVE, 8, GoldmineGrade.NM),
    RING_WEAR("Moderate ring wear", DefectCategory.SLEEVE, 18, GoldmineGrade.VG_PLUS),
    SEAM_SPLIT("Seam split (>1 in)", DefectCategory.SLEEVE, 26, GoldmineGrade.VG),
    CUTOUT_NOTCH("Promo cutout / saw mark", DefectCategory.SLEEVE, 16, GoldmineGrade.VG_PLUS),
    TAPE_REPAIR("Taped spine / edges", DefectCategory.SLEEVE, 38, GoldmineGrade.G_PLUS),
    WATER_STAIN("Water stain / mold odor", DefectCategory.SLEEVE, 48, GoldmineGrade.G),
}

data class GoldmineResult(
    val mediaGrade: GoldmineGrade,
    val sleeveGrade: GoldmineGrade,
    val overallGrade: GoldmineGrade,
    val mediaScore: Int,
    val sleeveScore: Int,
    val valueMultiplier: Double,
    val estimatedValueUsd: Double,
    val defectSummary: String,
)

enum class AiScanSource(val label: String) {
    GEMINI_2_5_FLASH("Gemini 2.5 Flash"),
    OFFLINE_HEURISTIC("Offline Preview Decoder"),
}

@Serializable
data class DeadwaxScanResult(
    val sideAMatrix: String,
    val sideBMatrix: String,
    val pressingPlant: String,
    val engineer: String,
    val estimatedYear: String,
    val detectedRingInches: Double,
    val confidencePercent: Int,
    val sourceLabel: String,
    val rawNotes: String,
)

data class CrateRecord(
    val id: Long = 0L,
    val artist: String,
    val albumTitle: String,
    val catalogNumber: String,
    val sideAMatrix: String,
    val sideBMatrix: String,
    val pressingPlant: String,
    val engineer: String,
    val eraEstimate: String,
    val ringProfile: PressingRingProfile,
    val pressingVerdict: PressingVerdict,
    val mediaGrade: GoldmineGrade,
    val sleeveGrade: GoldmineGrade,
    val baseMintValueUsd: Double,
    val estimatedValueUsd: Double,
    val photoUri: String = "",
    val notes: String = "",
    val isNowSpinning: Boolean = false,
    val updatedAtEpochMs: Long = 0L,
)

data class EraBucket(
    val label: String,
    val count: Int,
    val totalValueUsd: Double,
)

data class GradeBucket(
    val grade: GoldmineGrade,
    val count: Int,
)

data class CrateAnalytics(
    val recordCount: Int,
    val totalValueUsd: Double,
    val medianValueUsd: Double,
    val firstPressCount: Int,
    val eraBreakdown: List<EraBucket>,
    val gradeBreakdown: List<GradeBucket>,
)
