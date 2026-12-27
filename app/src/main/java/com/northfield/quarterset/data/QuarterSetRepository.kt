package com.northfield.quarterset.data

import com.northfield.quarterset.data.local.DeductionEntryEntity
import com.northfield.quarterset.data.local.IncomeEntryEntity
import com.northfield.quarterset.data.local.MileageTripEntity
import com.northfield.quarterset.data.local.QuarterPaymentEntity
import com.northfield.quarterset.data.local.QuarterSetDatabase
import com.northfield.quarterset.data.local.TaxYearConfigEntity
import com.northfield.quarterset.data.local.UserPreferencesRepository
import com.northfield.quarterset.data.local.UserPrefsSnapshot
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.MileageTrip
import com.northfield.quarterset.domain.QuarterPaymentRecord
import com.northfield.quarterset.domain.QuarterSetBackupPayload
import com.northfield.quarterset.domain.TaxYearConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant

class QuarterSetRepository(
    private val db: QuarterSetDatabase,
    private val prefsRepo: UserPreferencesRepository,
) {
    val prefsFlow: Flow<UserPrefsSnapshot> = prefsRepo.prefsFlow

    val configsFlow: Flow<List<TaxYearConfig>> = db.taxYearConfigDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val incomeFlow: Flow<List<IncomeEntry>> = db.incomeDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val deductionsFlow: Flow<List<DeductionEntry>> = db.deductionDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val mileageFlow: Flow<List<MileageTrip>> = db.mileageDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val paymentsFlow: Flow<List<QuarterPaymentRecord>> = db.quarterPaymentDao().observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun saveConfig(config: TaxYearConfig) = withContext(Dispatchers.IO) {
        db.taxYearConfigDao().upsert(TaxYearConfigEntity.fromDomain(config))
    }

    suspend fun upsertIncome(entry: IncomeEntry) = withContext(Dispatchers.IO) {
        db.incomeDao().upsert(IncomeEntryEntity.fromDomain(entry))
    }

    suspend fun deleteIncome(id: String) = withContext(Dispatchers.IO) {
        db.incomeDao().deleteById(id)
    }

    suspend fun upsertDeduction(entry: DeductionEntry) = withContext(Dispatchers.IO) {
        db.deductionDao().upsert(DeductionEntryEntity.fromDomain(entry))
    }

    suspend fun deleteDeduction(id: String) = withContext(Dispatchers.IO) {
        db.deductionDao().deleteById(id)
    }

    suspend fun upsertMileageTrip(trip: MileageTrip) = withContext(Dispatchers.IO) {
        db.mileageDao().upsert(MileageTripEntity.fromDomain(trip))
    }

    suspend fun deleteMileageTrip(id: String) = withContext(Dispatchers.IO) {
        db.mileageDao().deleteById(id)
    }

    suspend fun upsertPayment(record: QuarterPaymentRecord) = withContext(Dispatchers.IO) {
        db.quarterPaymentDao().upsert(QuarterPaymentEntity.fromDomain(record))
    }

    suspend fun setActiveTaxYear(year: Int) = prefsRepo.setActiveTaxYear(year)

    suspend fun setUseDynamicColor(enabled: Boolean) = prefsRepo.setUseDynamicColor(enabled)

    suspend fun setDebugProPreview(enabled: Boolean) = prefsRepo.setDebugProPreview(enabled)

    suspend fun updateWidgetSummary(dueLabel: String, safeHarborCents: Long, lastOdometerTenths: Long) {
        prefsRepo.updateWidgetSummary(dueLabel, safeHarborCents, lastOdometerTenths)
    }

    suspend fun exportBackupPayload(): QuarterSetBackupPayload = withContext(Dispatchers.IO) {
        QuarterSetBackupPayload(
            exportedAtIso = Instant.now().toString(),
            configs = db.taxYearConfigDao().observeAll().first().map { it.toDomain() },
            incomeEntries = db.incomeDao().observeAll().first().map { it.toDomain() },
            deductionEntries = db.deductionDao().observeAll().first().map { it.toDomain() },
            mileageTrips = db.mileageDao().observeAll().first().map { it.toDomain() },
            payments = db.quarterPaymentDao().observeAll().first().map { it.toDomain() },
        )
    }

    suspend fun importBackupPayload(payload: QuarterSetBackupPayload) = withContext(Dispatchers.IO) {
        db.taxYearConfigDao().upsertAll(payload.configs.map(TaxYearConfigEntity::fromDomain))
        db.incomeDao().upsertAll(payload.incomeEntries.map(IncomeEntryEntity::fromDomain))
        db.deductionDao().upsertAll(payload.deductionEntries.map(DeductionEntryEntity::fromDomain))
        db.mileageDao().upsertAll(payload.mileageTrips.map(MileageTripEntity::fromDomain))
        db.quarterPaymentDao().upsertAll(payload.payments.map(QuarterPaymentEntity::fromDomain))
    }
}
