package com.northfield.waxmatrix.domain

import java.util.Locale

/**
 * Security-hardened CSV/TXT serializer and bounded importer.
 * Neutralizes spreadsheet formula injection (=, +, -, @, \t, \r) and enforces strict
 * payload/row limits on imported files.
 */
object CrateSanitizer {

    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_ROWS = 5_000
    private const val MAX_FIELD_LEN = 180

    private val formulaTriggers = charArrayOf('=', '+', '-', '@', '\t', '\r')

    fun sanitizeCsvCell(raw: String): String {
        val trimmed = raw.replace('\n', ' ').trim().take(MAX_FIELD_LEN)
        val neutralized = if (trimmed.isNotEmpty() && trimmed[0] in formulaTriggers) {
            "'$trimmed"
        } else {
            trimmed
        }
        val escaped = neutralized.replace("\"", "\"\"")
        val needsQuotes = neutralized != trimmed || escaped.contains(',') || escaped.contains('"')
        return if (needsQuotes) "\"$escaped\"" else escaped
    }

    fun exportCsv(records: List<CrateRecord>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Artist,Album,CatalogNumber,SideAMatrix,SideBMatrix,PressingPlant," +
                "Engineer,Era,RingInches,Verdict,MediaGrade,SleeveGrade,EstimatedUSD,Notes",
        )
        records.forEach { rec ->
            val row = listOf(
                sanitizeCsvCell(rec.artist),
                sanitizeCsvCell(rec.albumTitle),
                sanitizeCsvCell(rec.catalogNumber),
                sanitizeCsvCell(rec.sideAMatrix),
                sanitizeCsvCell(rec.sideBMatrix),
                sanitizeCsvCell(rec.pressingPlant),
                sanitizeCsvCell(rec.engineer),
                sanitizeCsvCell(rec.eraEstimate),
                String.format(Locale.US, "%.3f", rec.ringProfile.diameterInches),
                sanitizeCsvCell(rec.pressingVerdict.displayTitle),
                rec.mediaGrade.code,
                rec.sleeveGrade.code,
                String.format(Locale.US, "%.2f", rec.estimatedValueUsd),
                sanitizeCsvCell(rec.notes),
            )
            sb.appendLine(row.joinToString(","))
        }
        return sb.toString()
    }

    fun exportPlainText(records: List<CrateRecord>): String {
        if (records.isEmpty()) return "WaxMatrix Crate Export — No records saved."
        val summary = CrateValuationCalculator.summarize(records)
        val totalFmt = String.format(Locale.US, "%.2f", summary.totalValueUsd)
        val sb = StringBuilder()
        sb.appendLine("WAXMATRIX CRATE LEDGER (${summary.recordCount} LPs · Est. \$$totalFmt)")
        sb.appendLine("============================================================")
        records.forEachIndexed { idx, rec ->
            val estFmt = String.format(Locale.US, "%.2f", rec.estimatedValueUsd)
            val gradeStr = "Media ${rec.mediaGrade.code} / Sleeve ${rec.sleeveGrade.code}"
            sb.appendLine(
                "${idx + 1}. ${rec.artist} — ${rec.albumTitle} [${rec.catalogNumber}] | $gradeStr | \$$estFmt",
            )
            val sideA = rec.sideAMatrix.ifBlank { "—" }
            val sideB = rec.sideBMatrix.ifBlank { "—" }
            sb.appendLine("   Runout A: $sideA | B: $sideB (${rec.pressingPlant})")
        }
        return sb.toString()
    }

    fun parseCsvImport(csvText: String): Result<List<CrateRecord>> {
        if (csvText.toByteArray(Charsets.UTF_8).size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import file exceeds 2 MB safety limit."))
        }
        val lines = csvText.lineSequence()
            .map { it.trimEnd() }
            .filter { it.isNotBlank() }
            .take(MAX_IMPORT_ROWS + 1)
            .toList()
        if (lines.size > MAX_IMPORT_ROWS) {
            return Result.failure(IllegalArgumentException("Import exceeds $MAX_IMPORT_ROWS record limit."))
        }
        if (lines.size <= 1) {
            return Result.success(emptyList())
        }

        val parsed = lines.drop(1).mapNotNull { line ->
            val cols = parseCsvRow(line)
            if (cols.size < 3) return@mapNotNull null
            val artist = cols.getOrNull(0).orEmpty().trimStart('\'').take(MAX_FIELD_LEN)
            val album = cols.getOrNull(1).orEmpty().trimStart('\'').take(MAX_FIELD_LEN)
            if (artist.isBlank() && album.isBlank()) return@mapNotNull null
            val catalog = cols.getOrNull(2).orEmpty().trimStart('\'').take(40)
            val sideA = cols.getOrNull(3).orEmpty().trimStart('\'').take(120)
            val sideB = cols.getOrNull(4).orEmpty().trimStart('\'').take(120)
            val ringInches = cols.getOrNull(8)?.toDoubleOrNull() ?: 2.75
            val ring = PressingRingProfile.entries.minByOrNull { kotlin.math.abs(it.diameterInches - ringInches) }
                ?: PressingRingProfile.CAPITOL_SCRANTON
            val parse = DeadwaxMatrixParser.parse(sideA, sideB, ring)
            val media = GoldmineGrade.fromCode(cols.getOrNull(10).orEmpty())
            val sleeve = GoldmineGrade.fromCode(cols.getOrNull(11).orEmpty())
            val estUsd = (cols.getOrNull(12)?.toDoubleOrNull() ?: 25.0).coerceIn(0.0, 250_000.0)
            val notes = cols.getOrNull(13).orEmpty().trimStart('\'').take(MAX_FIELD_LEN)

            CrateRecord(
                artist = artist.ifBlank { "Unknown Artist" },
                albumTitle = album.ifBlank { "Untitled Pressing" },
                catalogNumber = catalog.ifBlank { parse.catalogNumber },
                sideAMatrix = sideA,
                sideBMatrix = sideB,
                pressingPlant = cols.getOrNull(5).orEmpty().trimStart('\'').ifBlank { parse.pressingPlant },
                engineer = cols.getOrNull(6).orEmpty().trimStart('\'').ifBlank { parse.engineer },
                eraEstimate = cols.getOrNull(7).orEmpty().trimStart('\'').ifBlank { parse.eraEstimate },
                ringProfile = ring,
                pressingVerdict = parse.pressingVerdict,
                mediaGrade = media,
                sleeveGrade = sleeve,
                baseMintValueUsd = (estUsd / media.valueMultiplier.coerceAtLeast(0.05)).coerceAtMost(250_000.0),
                estimatedValueUsd = estUsd,
                notes = notes,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
        }
        return Result.success(parsed)
    }

    private fun parseCsvRow(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result += current.toString()
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result += current.toString()
        return result
    }
}
