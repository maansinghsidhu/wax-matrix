package com.northfield.waxmatrix.ui

import android.content.Context
import android.net.Uri
import androidx.glance.appwidget.updateAll
import com.northfield.waxmatrix.data.export.PdfAppraisalGenerator
import com.northfield.waxmatrix.data.local.CrateRecordDao
import com.northfield.waxmatrix.data.local.CrateRecordEntity
import com.northfield.waxmatrix.data.local.PreferencesStore
import com.northfield.waxmatrix.data.sync.CloudCrateSyncRepository
import com.northfield.waxmatrix.domain.CrateSanitizer
import com.northfield.waxmatrix.domain.CrateValuationCalculator
import com.northfield.waxmatrix.domain.SamplePressingCatalog
import com.northfield.waxmatrix.widget.NowSpinningGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale

internal class CrateCoordinator(
    private val dao: CrateRecordDao,
    private val preferencesStore: PreferencesStore,
    private val cloudSyncRepository: CloudCrateSyncRepository,
    private val pdfGenerator: PdfAppraisalGenerator,
) {
    suspend fun seedSamples(context: Context?): String {
        val samples = SamplePressingCatalog.defaultRecords(System.currentTimeMillis())
        dao.upsertAll(samples.map { CrateRecordEntity.fromDomain(it) })
        syncWidgetSnapshot(context)
        return "Loaded 3 archival reference pressings into Crate Vault."
    }

    suspend fun exportCsv(): Result<Uri> {
        val all = dao.getAllOnce().map { it.toDomain() }
        return pdfGenerator.writeCsvExportFile(all)
    }

    suspend fun exportPlainText(): String {
        val all = dao.getAllOnce().map { it.toDomain() }
        return CrateSanitizer.exportPlainText(all)
    }

    suspend fun generatePdf(): Result<Pair<Uri, Int>> {
        val all = dao.getAllOnce().map { it.toDomain() }
        if (all.isEmpty()) {
            return Result.failure(IllegalStateException("Save at least one record in Crate Vault before generating an appraisal PDF."))
        }
        return pdfGenerator.generateAppraisalPdf(all).map { it to all.size }
    }

    suspend fun importCsvUri(uri: Uri, context: Context): Result<Int> = withContext(Dispatchers.IO) {
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = stream.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > CrateSanitizer.MAX_IMPORT_BYTES) {
                        return@withContext Result.failure(IllegalArgumentException("Import file exceeds 2 MB safety limit."))
                    }
                    out.write(buf, 0, read)
                }
                out.toString(Charsets.UTF_8.name())
            } ?: ""
        }.getOrElse { return@withContext Result.failure(it) }
        importCsv(text, context)
    }

    suspend fun importCsv(csvText: String, context: Context?): Result<Int> {
        val parsed = CrateSanitizer.parseCsvImport(csvText).getOrElse { return Result.failure(it) }
        if (parsed.isEmpty()) return Result.success(0)
        dao.upsertAll(parsed.map { CrateRecordEntity.fromDomain(it) })
        syncWidgetSnapshot(context)
        return Result.success(parsed.size)
    }

    suspend fun syncCloud(context: Context?): Result<Int> {
        val local = dao.getAllOnce().map { it.toDomain() }
        val merged = cloudSyncRepository.syncCrate(local).getOrElse { return Result.failure(it) }
        dao.upsertAll(merged.map { CrateRecordEntity.fromDomain(it) })
        syncWidgetSnapshot(context)
        return Result.success(merged.size)
    }

    suspend fun syncWidgetSnapshot(context: Context?) {
        val all = dao.getAllOnce().map { it.toDomain() }
        val summary = CrateValuationCalculator.summarize(all)
        val pinned = all.firstOrNull { it.isNowSpinning } ?: all.firstOrNull()
        val title = if (pinned != null) "${pinned.artist} — ${pinned.albumTitle}" else "No record pinned"
        val meta = if (pinned != null) {
            val valStr = String.format(Locale.US, "%.2f", pinned.estimatedValueUsd)
            "${pinned.mediaGrade.code}/${pinned.sleeveGrade.code} · ${pinned.pressingVerdict.displayTitle} · \$$valStr"
        } else {
            "Decode a deadwax matrix to pin"
        }
        preferencesStore.updateWidgetSnapshot(title, meta, summary.totalValueUsd, summary.recordCount)
        if (context != null) runCatching { NowSpinningGlanceWidget().updateAll(context) }
    }
}
