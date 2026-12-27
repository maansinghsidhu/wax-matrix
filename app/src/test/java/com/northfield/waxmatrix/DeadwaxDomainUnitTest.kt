package com.northfield.waxmatrix

import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.CrateSanitizer
import com.northfield.waxmatrix.domain.CrateValuationCalculator
import com.northfield.waxmatrix.domain.DeadwaxMatrixParser
import com.northfield.waxmatrix.domain.GoldmineGrade
import com.northfield.waxmatrix.domain.GoldmineGradingEngine
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict
import com.northfield.waxmatrix.domain.VinylDefect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeadwaxDomainUnitTest {

    @Test
    fun `blank matrix returns unconfirmed verdict and zero confidence`() {
        val result = DeadwaxMatrixParser.parse("", "   ", PressingRingProfile.CAPITOL_SCRANTON)
        assertEquals(PressingVerdict.UNCONFIRMED, result.pressingVerdict)
        assertEquals(0, result.confidencePercent)
        assertTrue(result.ringMatchesEra)
    }

    @Test
    fun `robert ludwig monarch first stamper resolves as first press candidate`() {
        val result = DeadwaxMatrixParser.parse(
            sideA = "ST-A-691671-1A RL MR",
            sideB = "ST-A-691672-1A RL LH MR",
            selectedRing = PressingRingProfile.MONARCH_SPECIALTY,
        )
        assertEquals(PressingVerdict.FIRST_PRESS_CANDIDATE, result.pressingVerdict)
        assertTrue(result.pressingPlant.contains("Monarch"))
        assertTrue(result.engineer.contains("Robert Ludwig"))
        assertTrue(result.ringMatchesEra)
        assertTrue(result.confidencePercent >= 80)
    }

    @Test
    fun `club reissue marker overrides early stamper heuristics`() {
        val result = DeadwaxMatrixParser.parse(
            sideA = "SMAS-1-832-RE1 CRC",
            sideB = "SMAS-2-832-RE1 CRC",
            selectedRing = PressingRingProfile.CAPITOL_SCRANTON,
        )
        assertEquals(PressingVerdict.REISSUE_OR_CLUB, result.pressingVerdict)
    }

    @Test
    fun `mismatched deep groove ring on modern pressing flags ring conflict`() {
        val result = DeadwaxMatrixParser.parse(
            sideA = "B0034812-01-A GZ",
            sideB = "B0034812-01-B GZ",
            selectedRing = PressingRingProfile.RCA_DEEP_GROOVE,
        )
        assertFalse(result.ringMatchesEra)
        assertTrue(result.ringMatchStatus.contains("Mismatch"))
    }

    @Test
    fun `goldmine grading caps media and sleeve strictly on severe defects`() {
        val clean = GoldmineGradingEngine.evaluate(emptySet(), 100.0)
        assertEquals(GoldmineGrade.NM, clean.mediaGrade)
        assertEquals(GoldmineGrade.NM, clean.sleeveGrade)
        assertEquals(100.0, clean.estimatedValueUsd, 0.01)

        val scratched = GoldmineGradingEngine.evaluate(
            setOf(VinylDefect.AUDIBLE_SCRATCH, VinylDefect.SEAM_SPLIT),
            100.0,
        )
        assertTrue(scratched.mediaGrade.rank <= GoldmineGrade.G_PLUS.rank)
        assertTrue(scratched.sleeveGrade.rank <= GoldmineGrade.VG.rank)
        assertTrue(scratched.estimatedValueUsd < 25.0)
    }

    @Test
    fun `goldmine clamps negative and extreme base values`() {
        val neg = GoldmineGradingEngine.evaluate(emptySet(), -25.0)
        assertEquals(0.0, neg.estimatedValueUsd, 0.001)

        val max = GoldmineGradingEngine.evaluate(emptySet(), 9_000_000.0)
        assertEquals(250_000.0, max.estimatedValueUsd, 0.01)
    }

    @Test
    fun `crate valuation calculates total median and first press counts`() {
        val sample = listOf(
            sampleRecord("A", 100.0, PressingVerdict.FIRST_PRESS_CANDIDATE),
            sampleRecord("B", 40.0, PressingVerdict.EARLY_REPRESS),
            sampleRecord("C", 10.0, PressingVerdict.REISSUE_OR_CLUB),
        )
        val summary = CrateValuationCalculator.summarize(sample)
        assertEquals(3, summary.recordCount)
        assertEquals(150.0, summary.totalValueUsd, 0.01)
        assertEquals(40.0, summary.medianValueUsd, 0.01)
        assertEquals(1, summary.firstPressCount)
    }

    @Test
    fun `csv sanitizer neutralizes formula injection and round-trips imports`() {
        assertEquals("\"'=CMD('calc')\"", CrateSanitizer.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+1\"", CrateSanitizer.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-2*3\"", CrateSanitizer.sanitizeCsvCell("-2*3"))
        assertEquals("\"'@SUM(A1)\"", CrateSanitizer.sanitizeCsvCell("@SUM(A1)"))

        val original = listOf(sampleRecord("=EvilArtist", 55.0, PressingVerdict.FIRST_PRESS_CANDIDATE))
        val csv = CrateSanitizer.exportCsv(original)
        val parsed = CrateSanitizer.parseCsvImport(csv).getOrThrow()
        assertEquals(1, parsed.size)
        assertEquals("=EvilArtist", parsed.first().artist)
        assertEquals(55.0, parsed.first().estimatedValueUsd, 0.01)
    }

    @Test
    fun `csv import rejects oversized files above 2MB limit`() {
        val huge = "a".repeat(CrateSanitizer.MAX_IMPORT_BYTES + 10)
        val result = CrateSanitizer.parseCsvImport(huge)
        assertTrue(result.isFailure)
    }

    private fun sampleRecord(
        artist: String,
        estUsd: Double,
        verdict: PressingVerdict,
    ): CrateRecord = CrateRecord(
        artist = artist,
        albumTitle = "Test LP",
        catalogNumber = "SD-100",
        sideAMatrix = "SD-100-1A RL MR",
        sideBMatrix = "SD-100-1B RL MR",
        pressingPlant = "Monarch",
        engineer = "RL",
        eraEstimate = "1971",
        ringProfile = PressingRingProfile.MONARCH_SPECIALTY,
        pressingVerdict = verdict,
        mediaGrade = GoldmineGrade.VG_PLUS,
        sleeveGrade = GoldmineGrade.VG_PLUS,
        baseMintValueUsd = estUsd * 2.0,
        estimatedValueUsd = estUsd,
    )
}
