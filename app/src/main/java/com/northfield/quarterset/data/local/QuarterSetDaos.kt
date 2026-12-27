package com.northfield.quarterset.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaxYearConfigDao {
    @Query("SELECT * FROM tax_year_configs ORDER BY taxYear ASC")
    fun observeAll(): Flow<List<TaxYearConfigEntity>>

    @Upsert
    suspend fun upsert(entity: TaxYearConfigEntity)

    @Upsert
    suspend fun upsertAll(entities: List<TaxYearConfigEntity>)
}

@Dao
interface IncomeDao {
    @Query("SELECT * FROM income_entries ORDER BY receivedDateEpochDays DESC")
    fun observeAll(): Flow<List<IncomeEntryEntity>>

    @Upsert
    suspend fun upsert(entity: IncomeEntryEntity)

    @Upsert
    suspend fun upsertAll(entities: List<IncomeEntryEntity>)

    @Query("DELETE FROM income_entries WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface DeductionDao {
    @Query("SELECT * FROM deduction_entries ORDER BY dateEpochDays DESC")
    fun observeAll(): Flow<List<DeductionEntryEntity>>

    @Upsert
    suspend fun upsert(entity: DeductionEntryEntity)

    @Upsert
    suspend fun upsertAll(entities: List<DeductionEntryEntity>)

    @Query("DELETE FROM deduction_entries WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MileageDao {
    @Query("SELECT * FROM mileage_trips ORDER BY dateEpochDays DESC")
    fun observeAll(): Flow<List<MileageTripEntity>>

    @Upsert
    suspend fun upsert(entity: MileageTripEntity)

    @Upsert
    suspend fun upsertAll(entities: List<MileageTripEntity>)

    @Query("DELETE FROM mileage_trips WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface QuarterPaymentDao {
    @Query("SELECT * FROM quarter_payments ORDER BY taxYear ASC, quarter ASC")
    fun observeAll(): Flow<List<QuarterPaymentEntity>>

    @Upsert
    suspend fun upsert(entity: QuarterPaymentEntity)

    @Upsert
    suspend fun upsertAll(entities: List<QuarterPaymentEntity>)
}
