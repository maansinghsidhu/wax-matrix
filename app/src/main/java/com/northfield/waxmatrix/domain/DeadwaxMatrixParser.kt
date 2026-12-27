package com.northfield.waxmatrix.domain

import java.util.Locale

/**
 * Pure-Kotlin offline decoder for deadwax runout-groove matrix etchings,
 * pressing-plant identifiers, lacquer engineer signatures, and pressing-ring compatibility.
 */
object DeadwaxMatrixParser {

    private data class PlantRule(
        val tokens: List<String>,
        val plantName: String,
        val code: String,
        val era: String,
        val expectedRings: Set<PressingRingProfile>,
    )

    private data class EngineerRule(
        val tokens: List<String>,
        val engineerName: String,
        val code: String,
        val eraHint: String,
        val premiumSignal: Boolean,
    )

    private val plantRules = listOf(
        PlantRule(
            tokens = listOf("MR", "MONARCH", "△", "Δ"),
            plantName = "Monarch Record Mfg. (Los Angeles, CA)",
            code = "MR / Δ",
            era = "1964–1986",
            expectedRings = setOf(PressingRingProfile.MONARCH_SPECIALTY, PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("SRC", "SP", "SPECIALTY"),
            plantName = "Specialty Records Corp. (Olyphant, PA)",
            code = "SP / SRC",
            era = "1968–1992",
            expectedRings = setOf(PressingRingProfile.MONARCH_SPECIALTY),
        ),
        PlantRule(
            tokens = listOf("IAM", "SCRANTON", "ANVIL"),
            plantName = "Capitol Pressing Plant (Scranton, PA)",
            code = "IAM",
            era = "1955–1973",
            expectedRings = setOf(PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("WINCHESTER", "WW", "─◁"),
            plantName = "Capitol Pressing Plant (Winchester, VA)",
            code = "WW",
            era = "1969–1988",
            expectedRings = setOf(PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("JAX", "JACKSONVILLE"),
            plantName = "Capitol Pressing Plant (Jacksonville, IL)",
            code = "0 / JAX",
            era = "1965–1988",
            expectedRings = setOf(PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("CTH", "TERRE HAUTE", "1T", "2T", "T1"),
            plantName = "Columbia Records (Terre Haute, IN)",
            code = "CTH / T1",
            era = "1958–1982",
            expectedRings = setOf(PressingRingProfile.COLUMBIA_SIX_EYE, PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("CSM", "SANTA MARIA"),
            plantName = "Columbia Records (Santa Maria, CA)",
            code = "CSM",
            era = "1963–1981",
            expectedRings = setOf(PressingRingProfile.CAPITOL_SCRANTON, PressingRingProfile.COLUMBIA_SIX_EYE),
        ),
        PlantRule(
            tokens = listOf("PITMAN", "P1", "1P", "CP"),
            plantName = "Columbia Records (Pitman, NJ)",
            code = "CP / P",
            era = "1960–1987",
            expectedRings = setOf(PressingRingProfile.COLUMBIA_SIX_EYE, PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("RCA", "INDIANAPOLIS", "ROCKAWAY", "HOLLYWOOD", "LSP", "LPM"),
            plantName = "RCA Victor Pressing Plant",
            code = "I / R / H",
            era = "1955–1976",
            expectedRings = setOf(PressingRingProfile.RCA_DEEP_GROOVE, PressingRingProfile.CAPITOL_SCRANTON),
        ),
        PlantRule(
            tokens = listOf("PR", "PRC", "RICHMOND"),
            plantName = "PRC Recording Corp. (Richmond, IN)",
            code = "PR / RI",
            era = "1972–1986",
            expectedRings = setOf(PressingRingProfile.MONARCH_SPECIALTY),
        ),
        PlantRule(
            tokens = listOf("RTI", "RECORD TECH"),
            plantName = "Record Technology Inc. (Camarillo, CA)",
            code = "RTI",
            era = "1985–Present",
            expectedRings = setOf(PressingRingProfile.MODERN_FLAT, PressingRingProfile.MONARCH_SPECIALTY),
        ),
        PlantRule(
            tokens = listOf("QRP", "QUALITY RECORD"),
            plantName = "Quality Record Pressings (Salina, KS)",
            code = "QRP",
            era = "2011–Present",
            expectedRings = setOf(PressingRingProfile.MODERN_FLAT),
        ),
        PlantRule(
            tokens = listOf("GZ", "GZL", "OPTIMAL"),
            plantName = "GZ Media / Optimal EU Plant",
            code = "GZ / OPT",
            era = "1998–Present",
            expectedRings = setOf(PressingRingProfile.MODERN_FLAT),
        ),
    )

    private val engineerRules = listOf(
        EngineerRule(listOf("RL", "ROBERT LUDWIG"), "Robert Ludwig (Sterling Sound)", "RL", "1969–1979", true),
        EngineerRule(listOf("PORKY", "PECKO", "PECKO DUCK"), "George Peckham (Porky Prime Cut)", "PORKY", "1970–1985", true),
        EngineerRule(listOf("RVG", "VAN GELDER"), "Rudy Van Gelder", "RVG", "1955–1972", true),
        EngineerRule(listOf("WALLY", "WLY"), "Wally Traugott (Capitol Mastering)", "WALLY", "1973–1988", true),
        EngineerRule(listOf("BG", "GRUNDMAN"), "Bernie Grundman (A&M / BG)", "BG", "1971–Present", true),
        EngineerRule(listOf("KPG", "KEVIN GRAY"), "Kevin Gray (Cohearent / AcousTech)", "KPG", "1995–Present", true),
        EngineerRule(listOf("TML", "DOUG SAX"), "Doug Sax (The Mastering Lab)", "TML", "1971–1992", true),
        EngineerRule(listOf("GP", "PIROS"), "George Piros (Atlantic Studios)", "AT/GP", "1969–1981", true),
        EngineerRule(listOf("LH", "STERLING"), "Lee Hulko / Sterling Sound", "STERLING", "1969–1986", false),
        EngineerRule(listOf("KENDUN"), "Kendun Recorders (Burbank)", "KENDUN", "1973–1983", false),
        EngineerRule(listOf("BELL SOUND"), "Bell Sound Studios (NYC)", "BELL", "1961–1976", false),
        EngineerRule(listOf("MASTERDISK", "GK", "HW"), "Masterdisk (Kong / Weinberg)", "MASTERDISK", "1974–1991", false),
    )

    private val catalogRegex = Regex("""\b([A-Z]{1,4}[-\s]?\d{3,6})\b""")
    private val firstStamperRegex = Regex("""(-1[A-E]|\b1[AB]\b|\bA-?1\b|\b-1S\b|\bPR-1\b)""")
    private val recutRegex = Regex("""(\bRE-?\d\b|\b-2[A-Z]\b|\b-3[A-Z]\b|\b180G\b|\bDMM\b)""")
    private val clubRegex = Regex("""(\bCRC\b|\bBMG\b|\bR-?1\d{5}\b|\bCLUB\b)""")

    fun parse(
        sideA: String,
        sideB: String,
        selectedRing: PressingRingProfile,
    ): MatrixParseResult {
        val normA = sideA.trim().uppercase(Locale.US)
        val normB = sideB.trim().uppercase(Locale.US)
        val combined = "$normA $normB".trim()
        val tokens = combined.split(Regex("""[\s,;/()]+""")).filter { it.isNotBlank() }.toSet()

        if (combined.isBlank()) {
            return emptyResult(selectedRing)
        }

        val catalog = catalogRegex.find(combined)?.value?.replace(" ", "-") ?: "Custom / Unlisted"
        val plantMatch = plantRules.firstOrNull { rule ->
            rule.tokens.any { token -> token in tokens || combined.contains(token) }
        }
        val engineerMatch = engineerRules.firstOrNull { rule ->
            rule.tokens.any { token -> token in tokens || (token.length > 2 && combined.contains(token)) }
        }

        val isClubOrReissue = clubRegex.containsMatchIn(combined) || recutRegex.containsMatchIn(combined)
        val isFirstStamper = firstStamperRegex.containsMatchIn(combined) && !isClubOrReissue
        val ringMatches = plantMatch == null || selectedRing in plantMatch.expectedRings

        val (verdict, confidence) = computeVerdictAndConfidence(
            plantMatched = plantMatch != null,
            engineerMatched = engineerMatch != null,
            engineerPremium = engineerMatch?.premiumSignal == true,
            isFirstStamper = isFirstStamper,
            isClubOrReissue = isClubOrReissue,
            ringMatches = ringMatches,
        )

        val stamperInfo = resolveStamperInfo(combined, isClubOrReissue, isFirstStamper)
        val ringStatus = resolveRingStatus(ringMatches, selectedRing, plantMatch)
        val eraEstimate = plantMatch?.era ?: engineerMatch?.eraHint ?: selectedRing.eraHint
        val notes = buildNotes(plantMatch, engineerMatch, isFirstStamper, isClubOrReissue, ringMatches, selectedRing)

        return MatrixParseResult(
            normalizedSideA = normA,
            normalizedSideB = normB,
            catalogNumber = catalog,
            pressingPlant = plantMatch?.plantName ?: "Unidentified Plant (Use Dial Hint)",
            plantCode = plantMatch?.code ?: "—",
            engineer = engineerMatch?.engineerName ?: "Unsigned / House Cut",
            engineerCode = engineerMatch?.code ?: "—",
            stamperInfo = stamperInfo,
            ringMatchStatus = ringStatus,
            ringMatchesEra = ringMatches,
            eraEstimate = eraEstimate,
            pressingVerdict = verdict,
            confidencePercent = confidence,
            notes = notes,
        )
    }

    private fun resolveStamperInfo(
        combined: String,
        isClubOrReissue: Boolean,
        isFirstStamper: Boolean,
    ): String = when {
        isClubOrReissue && clubRegex.containsMatchIn(combined) -> "Record Club / Direct Market Press"
        isClubOrReissue -> "Later Recut / Reissue Stamper"
        isFirstStamper -> "Early -1A / 1S Mother Stamper"
        else -> "Standard Production Stamper"
    }

    private fun resolveRingStatus(
        ringMatches: Boolean,
        selectedRing: PressingRingProfile,
        plantMatch: PlantRule?,
    ): String = if (ringMatches) {
        "Ring ${selectedRing.shortCode} aligns with ${plantMatch?.code ?: selectedRing.eraHint}"
    } else {
        "Mismatch: ${selectedRing.shortCode} ring unusual for ${plantMatch?.code}"
    }

    private fun emptyResult(selectedRing: PressingRingProfile): MatrixParseResult = MatrixParseResult(
        normalizedSideA = "",
        normalizedSideB = "",
        catalogNumber = "—",
        pressingPlant = "Enter Side A / B runout etchings",
        plantCode = "NONE",
        engineer = "Not identified",
        engineerCode = "—",
        stamperInfo = "Awaiting etching input",
        ringMatchStatus = "Dial set to ${selectedRing.label}",
        ringMatchesEra = true,
        eraEstimate = selectedRing.eraHint,
        pressingVerdict = PressingVerdict.UNCONFIRMED,
        confidencePercent = 0,
        notes = listOf("Type stamped or hand-etched deadwax tokens (e.g. SD-8236-1A RL MR △13456)."),
    )

    private fun computeVerdictAndConfidence(
        plantMatched: Boolean,
        engineerMatched: Boolean,
        engineerPremium: Boolean,
        isFirstStamper: Boolean,
        isClubOrReissue: Boolean,
        ringMatches: Boolean,
    ): Pair<PressingVerdict, Int> {
        var score = 38
        if (plantMatched) score += 24
        if (engineerMatched) score += 16
        if (engineerPremium) score += 6
        if (isFirstStamper) score += 12
        if (ringMatches) score += 6 else score -= 14

        val verdict = when {
            isClubOrReissue -> PressingVerdict.REISSUE_OR_CLUB
            isFirstStamper && (plantMatched || engineerMatched) && ringMatches -> PressingVerdict.FIRST_PRESS_CANDIDATE
            plantMatched || engineerMatched -> PressingVerdict.EARLY_REPRESS
            else -> PressingVerdict.UNCONFIRMED
        }
        return verdict to score.coerceIn(18, 98)
    }

    private fun buildNotes(
        plantMatch: PlantRule?,
        engineerMatch: EngineerRule?,
        isFirstStamper: Boolean,
        isClubOrReissue: Boolean,
        ringMatches: Boolean,
        selectedRing: PressingRingProfile,
    ): List<String> {
        val list = mutableListOf<String>()
        if (plantMatch != null) {
            list += "Matched ${plantMatch.code} (${plantMatch.plantName}) active ${plantMatch.era}."
        }
        if (engineerMatch != null) {
            list += "Lacquer cut signature '${engineerMatch.code}' attributed to ${engineerMatch.engineerName}."
        }
        if (isFirstStamper) {
            list += "Early stamper suffix (-1A / 1S) suggests initial lacquer batch."
        }
        if (isClubOrReissue) {
            list += "Club or recut marker detected (CRC / BMG / RE-x) — verify label rim text before paying 1st-press prices."
        }
        if (!ringMatches && plantMatch != null) {
            list += "Selected ${selectedRing.shortCode} pressing ring conflicts with ${plantMatch.code}; re-measure label groove."
        }
        if (list.isEmpty()) {
            list += "No standard plant/engineer token matched; check Side B runout or use Pro Macro Deadwax Scanner."
        }
        return list
    }
}
