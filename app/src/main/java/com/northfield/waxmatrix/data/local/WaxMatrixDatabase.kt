package com.northfield.waxmatrix.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CrateRecordEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class WaxMatrixDatabase : RoomDatabase() {
    abstract fun crateRecordDao(): CrateRecordDao

    companion object {
        fun build(context: Context): WaxMatrixDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                WaxMatrixDatabase::class.java,
                "wax_matrix.db",
            ).build()
    }
}
