package com.northfield.waxmatrix.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CrateRecordDao {
    @Query("SELECT * FROM crate_records ORDER BY isNowSpinning DESC, updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<CrateRecordEntity>>

    @Query("SELECT * FROM crate_records ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllOnce(): List<CrateRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: CrateRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(records: List<CrateRecordEntity>)

    @Query("DELETE FROM crate_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE crate_records SET isNowSpinning = 0")
    suspend fun clearNowSpinning()

    @Query("UPDATE crate_records SET isNowSpinning = 1 WHERE id = :id")
    suspend fun markNowSpinning(id: Long)

    @Transaction
    suspend fun setNowSpinning(id: Long) {
        clearNowSpinning()
        markNowSpinning(id)
    }
}
