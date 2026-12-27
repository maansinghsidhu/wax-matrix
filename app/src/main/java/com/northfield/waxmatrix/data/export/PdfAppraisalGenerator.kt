package com.northfield.waxmatrix.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.CrateSanitizer
import com.northfield.waxmatrix.domain.CrateValuationCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PdfAppraisalGenerator(private val context: Context) {

    suspend fun generateAppraisalPdf(records: List<CrateRecord>): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val pdfFile = File(exportDir, "waxmatrix_appraisal_sheet.pdf")

            val document = PdfDocument()
            try {
                val pageWidth = 612
                val pageHeight = 792
                var pageNumber = 1
                var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                var canvas = page.canvas

                val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#181411")
                    textSize = 20f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                }
                val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#4E463F")
                    textSize = 10f
                    typeface = Typeface.MONOSPACE
                }
                val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#B04110")
                    strokeWidth = 2f
                }
                val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#181411")
                    textSize = 10.5f
                    typeface = Typeface.MONOSPACE
                }

                val summary = CrateValuationCalculator.summarize(records)
                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

                val summaryLine = buildString {
                    append("Generated $dateStr · ${summary.recordCount} Pressings · ")
                    append("Total Est. \$${String.format(Locale.US, "%.2f", summary.totalValueUsd)} · ")
                    append("1st-Press: ${summary.firstPressCount}")
                }
                canvas.drawText("WAXMATRIX — INSURED PRESSING & GRADE APPRAISAL", 40f, 52f, titlePaint)
                canvas.drawText(summaryLine, 40f, 72f, subPaint)
                canvas.drawLine(40f, 84f, pageWidth - 40f, 84f, accentPaint)

                var y = 110f
                records.forEachIndexed { idx, rec ->
                    if (y > pageHeight - 70f) {
                        document.finishPage(page)
                        pageNumber++
                        page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = 56f
                    }
                    val line1 = "${idx + 1}. ${rec.artist.take(26)} — " +
                        "${rec.albumTitle.take(28)} [${rec.catalogNumber.take(16)}]"
                    val matrixShort = rec.sideAMatrix.ifBlank { "—" }.take(34)
                    val line2 = "   Matrix: $matrixShort | Ring: ${rec.ringProfile.shortCode} | " +
                        rec.pressingVerdict.displayTitle
                    val estStr = String.format(Locale.US, "%.2f", rec.estimatedValueUsd)
                    val line3 = "   Goldmine: ${rec.mediaGrade.code}/${rec.sleeveGrade.code} | " +
                        "Est. \$$estStr | ${rec.pressingPlant.take(28)}"
                    canvas.drawText(line1, 40f, y, rowPaint)
                    canvas.drawText(line2, 40f, y + 13f, subPaint)
                    canvas.drawText(line3, 40f, y + 26f, subPaint)
                    y += 46f
                }

                document.finishPage(page)
                FileOutputStream(pdfFile).use { out ->
                    document.writeTo(out)
                }
            } finally {
                document.close()
            }

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        }
    }

    suspend fun writeCsvExportFile(records: List<CrateRecord>): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val csvFile = File(exportDir, "waxmatrix_crate_export.csv")
            csvFile.writeText(CrateSanitizer.exportCsv(records), Charsets.UTF_8)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
        }
    }
}
