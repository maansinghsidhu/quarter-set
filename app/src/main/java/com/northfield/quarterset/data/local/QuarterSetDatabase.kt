package com.northfield.quarterset.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TaxYearConfigEntity::class,
        IncomeEntryEntity::class,
        DeductionEntryEntity::class,
        MileageTripEntity::class,
        QuarterPaymentEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class QuarterSetDatabase : RoomDatabase() {
    abstract fun taxYearConfigDao(): TaxYearConfigDao
    abstract fun incomeDao(): IncomeDao
    abstract fun deductionDao(): DeductionDao
    abstract fun mileageDao(): MileageDao
    abstract fun quarterPaymentDao(): QuarterPaymentDao

    companion object {
        @Volatile
        private var instance: QuarterSetDatabase? = null

        fun getInstance(context: Context): QuarterSetDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                QuarterSetDatabase::class.java,
                "quarterset_ledger.db",
            ).build().also { instance = it }
        }
    }
}
