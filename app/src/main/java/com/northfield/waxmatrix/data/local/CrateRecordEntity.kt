package com.northfield.waxmatrix.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.waxmatrix.domain.CrateRecord
import com.northfield.waxmatrix.domain.GoldmineGrade
import com.northfield.waxmatrix.domain.PressingRingProfile
import com.northfield.waxmatrix.domain.PressingVerdict

@Entity(tableName = "crate_records")
data class CrateRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val artist: String,
    val albumTitle: String,
    val catalogNumber: String,
    val sideAMatrix: String,
    val sideBMatrix: String,
    val pressingPlant: String,
    val engineer: String,
    val eraEstimate: String,
    val ringProfileName: String,
    val pressingVerdictName: String,
    val mediaGradeCode: String,
    val sleeveGradeCode: String,
    val baseMintValueUsd: Double,
    val estimatedValueUsd: Double,
    val photoUri: String,
    val notes: String,
    val isNowSpinning: Boolean,
    val updatedAtEpochMs: Long,
) {
    fun toDomain(): CrateRecord = CrateRecord(
        id = id,
        artist = artist,
        albumTitle = albumTitle,
        catalogNumber = catalogNumber,
        sideAMatrix = sideAMatrix,
        sideBMatrix = sideBMatrix,
        pressingPlant = pressingPlant,
        engineer = engineer,
        eraEstimate = eraEstimate,
        ringProfile = PressingRingProfile.entries.firstOrNull { it.name == ringProfileName }
            ?: PressingRingProfile.CAPITOL_SCRANTON,
        pressingVerdict = PressingVerdict.entries.firstOrNull { it.name == pressingVerdictName }
            ?: PressingVerdict.UNCONFIRMED,
        mediaGrade = GoldmineGrade.fromCode(mediaGradeCode),
        sleeveGrade = GoldmineGrade.fromCode(sleeveGradeCode),
        baseMintValueUsd = baseMintValueUsd,
        estimatedValueUsd = estimatedValueUsd,
        photoUri = photoUri,
        notes = notes,
        isNowSpinning = isNowSpinning,
        updatedAtEpochMs = updatedAtEpochMs,
    )

    companion object {
        fun fromDomain(record: CrateRecord): CrateRecordEntity = CrateRecordEntity(
            id = record.id,
            artist = record.artist,
            albumTitle = record.albumTitle,
            catalogNumber = record.catalogNumber,
            sideAMatrix = record.sideAMatrix,
            sideBMatrix = record.sideBMatrix,
            pressingPlant = record.pressingPlant,
            engineer = record.engineer,
            eraEstimate = record.eraEstimate,
            ringProfileName = record.ringProfile.name,
            pressingVerdictName = record.pressingVerdict.name,
            mediaGradeCode = record.mediaGrade.code,
            sleeveGradeCode = record.sleeveGrade.code,
            baseMintValueUsd = record.baseMintValueUsd,
            estimatedValueUsd = record.estimatedValueUsd,
            photoUri = record.photoUri,
            notes = record.notes,
            isNowSpinning = record.isNowSpinning,
            updatedAtEpochMs = record.updatedAtEpochMs,
        )
    }
}
