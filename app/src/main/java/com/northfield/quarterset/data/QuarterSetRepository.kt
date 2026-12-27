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

sealed interface LedgerMutation {
    data class SaveConfig(val config: TaxYearConfig) : LedgerMutation
    data class UpsertIncome(val entry: IncomeEntry) : LedgerMutation
    data class DeleteIncome(val id: String) : LedgerMutation
    data class UpsertDeduction(val entry: DeductionEntry) : LedgerMutation
    data class DeleteDeduction(val id: String) : LedgerMutation
    data class UpsertTrip(val trip: MileageTrip) : LedgerMutation
    data class DeleteTrip(val id: String) : LedgerMutation
    data class UpsertPayment(val record: QuarterPaymentRecord) : LedgerMutation
    data class SetTaxYear(val year: Int) : LedgerMutation
    data class SetDynamicColor(val enabled: Boolean) : LedgerMutation
    data class SetDebugPro(val enabled: Boolean) : LedgerMutation
    data class UpdateWidget(val dueLabel: String, val safeHarborCents: Long, val lastOdometer: Long) : LedgerMutation
}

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

    suspend fun apply(mutation: LedgerMutation) = withContext(Dispatchers.IO) {
        when (mutation) {
            is LedgerMutation.SaveConfig ->
                db.taxYearConfigDao().upsert(TaxYearConfigEntity.fromDomain(mutation.config))
            is LedgerMutation.UpsertIncome ->
                db.incomeDao().upsert(IncomeEntryEntity.fromDomain(mutation.entry))
            is LedgerMutation.DeleteIncome -> db.incomeDao().deleteById(mutation.id)
            is LedgerMutation.UpsertDeduction ->
                db.deductionDao().upsert(DeductionEntryEntity.fromDomain(mutation.entry))
            is LedgerMutation.DeleteDeduction -> db.deductionDao().deleteById(mutation.id)
            is LedgerMutation.UpsertTrip ->
                db.mileageDao().upsert(MileageTripEntity.fromDomain(mutation.trip))
            is LedgerMutation.DeleteTrip -> db.mileageDao().deleteById(mutation.id)
            is LedgerMutation.UpsertPayment ->
                db.quarterPaymentDao().upsert(QuarterPaymentEntity.fromDomain(mutation.record))
            is LedgerMutation.SetTaxYear -> prefsRepo.setActiveTaxYear(mutation.year)
            is LedgerMutation.SetDynamicColor -> prefsRepo.setUseDynamicColor(mutation.enabled)
            is LedgerMutation.SetDebugPro -> prefsRepo.setDebugProPreview(mutation.enabled)
            is LedgerMutation.UpdateWidget ->
                prefsRepo.updateWidgetSummary(mutation.dueLabel, mutation.safeHarborCents, mutation.lastOdometer)
        }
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
