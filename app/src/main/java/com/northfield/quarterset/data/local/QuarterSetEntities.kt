package com.northfield.quarterset.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.FilingStatus
import com.northfield.quarterset.domain.IncomeCategory
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.MileageTrip
import com.northfield.quarterset.domain.QuarterPaymentRecord
import com.northfield.quarterset.domain.ScheduleCCategory
import com.northfield.quarterset.domain.TaxYearConfig

@Entity(tableName = "tax_year_configs")
data class TaxYearConfigEntity(
    @PrimaryKey val taxYear: Int,
    val filingStatusName: String,
    val stateTaxRatePercent: Double,
    val priorYearTotalTaxCents: Long,
    val priorYearAgiCents: Long,
    val homeTotalSqFt: Int,
    val officeSqFt: Int,
    val useSimplifiedHomeOffice: Boolean,
    val actualHomeExpensesAnnualCents: Long,
    val mileageRateCentsPerMile: Int,
) {
    fun toDomain(): TaxYearConfig = TaxYearConfig(
        taxYear = taxYear,
        filingStatus = FilingStatus.entries.firstOrNull { it.name == filingStatusName } ?: FilingStatus.SINGLE,
        stateTaxRatePercent = stateTaxRatePercent,
        priorYearTotalTaxCents = priorYearTotalTaxCents,
        priorYearAgiCents = priorYearAgiCents,
        homeTotalSqFt = homeTotalSqFt,
        officeSqFt = officeSqFt,
        useSimplifiedHomeOffice = useSimplifiedHomeOffice,
        actualHomeExpensesAnnualCents = actualHomeExpensesAnnualCents,
        mileageRateCentsPerMile = mileageRateCentsPerMile,
    )

    companion object {
        fun fromDomain(domain: TaxYearConfig): TaxYearConfigEntity = TaxYearConfigEntity(
            taxYear = domain.taxYear,
            filingStatusName = domain.filingStatus.name,
            stateTaxRatePercent = domain.stateTaxRatePercent,
            priorYearTotalTaxCents = domain.priorYearTotalTaxCents,
            priorYearAgiCents = domain.priorYearAgiCents,
            homeTotalSqFt = domain.homeTotalSqFt,
            officeSqFt = domain.officeSqFt,
            useSimplifiedHomeOffice = domain.useSimplifiedHomeOffice,
            actualHomeExpensesAnnualCents = domain.actualHomeExpensesAnnualCents,
            mileageRateCentsPerMile = domain.mileageRateCentsPerMile,
        )
    }
}

@Entity(tableName = "income_entries")
data class IncomeEntryEntity(
    @PrimaryKey val id: String,
    val taxYear: Int,
    val quarter: Int,
    val clientName: String,
    val amountCents: Long,
    val categoryName: String,
    val receivedDateEpochDays: Long,
    val notes: String,
) {
    fun toDomain(): IncomeEntry = IncomeEntry(
        id = id,
        taxYear = taxYear,
        quarter = quarter,
        clientName = clientName,
        amountCents = amountCents,
        category = IncomeCategory.entries.firstOrNull { it.name == categoryName } ?: IncomeCategory.NEC_1099,
        receivedDateEpochDays = receivedDateEpochDays,
        notes = notes,
    )

    companion object {
        fun fromDomain(domain: IncomeEntry): IncomeEntryEntity = IncomeEntryEntity(
            id = domain.id,
            taxYear = domain.taxYear,
            quarter = domain.quarter,
            clientName = domain.clientName,
            amountCents = domain.amountCents,
            categoryName = domain.category.name,
            receivedDateEpochDays = domain.receivedDateEpochDays,
            notes = domain.notes,
        )
    }
}

@Entity(tableName = "deduction_entries")
data class DeductionEntryEntity(
    @PrimaryKey val id: String,
    val taxYear: Int,
    val quarter: Int,
    val vendorName: String,
    val amountCents: Long,
    val scheduleCCategoryName: String,
    val deductibleRatioPercent: Int,
    val dateEpochDays: Long,
    val notes: String,
    val aiClassified: Boolean,
) {
    fun toDomain(): DeductionEntry = DeductionEntry(
        id = id,
        taxYear = taxYear,
        quarter = quarter,
        vendorName = vendorName,
        amountCents = amountCents,
        scheduleCCategory = ScheduleCCategory.entries.firstOrNull {
            it.name == scheduleCCategoryName
        } ?: ScheduleCCategory.LINE_22_SUPPLIES,
        deductibleRatioPercent = deductibleRatioPercent,
        dateEpochDays = dateEpochDays,
        notes = notes,
        aiClassified = aiClassified,
    )

    companion object {
        fun fromDomain(domain: DeductionEntry): DeductionEntryEntity = DeductionEntryEntity(
            id = domain.id,
            taxYear = domain.taxYear,
            quarter = domain.quarter,
            vendorName = domain.vendorName,
            amountCents = domain.amountCents,
            scheduleCCategoryName = domain.scheduleCCategory.name,
            deductibleRatioPercent = domain.deductibleRatioPercent,
            dateEpochDays = domain.dateEpochDays,
            notes = domain.notes,
            aiClassified = domain.aiClassified,
        )
    }
}

@Entity(tableName = "mileage_trips")
data class MileageTripEntity(
    @PrimaryKey val id: String,
    val taxYear: Int,
    val quarter: Int,
    val purpose: String,
    val odometerStartTenths: Long,
    val odometerEndTenths: Long,
    val milesTenths: Long,
    val dateEpochDays: Long,
    val isRoundTrip: Boolean,
) {
    fun toDomain(): MileageTrip = MileageTrip(
        id = id,
        taxYear = taxYear,
        quarter = quarter,
        purpose = purpose,
        odometerStartTenths = odometerStartTenths,
        odometerEndTenths = odometerEndTenths,
        milesTenths = milesTenths,
        dateEpochDays = dateEpochDays,
        isRoundTrip = isRoundTrip,
    )

    companion object {
        fun fromDomain(domain: MileageTrip): MileageTripEntity = MileageTripEntity(
            id = domain.id,
            taxYear = domain.taxYear,
            quarter = domain.quarter,
            purpose = domain.purpose,
            odometerStartTenths = domain.odometerStartTenths,
            odometerEndTenths = domain.odometerEndTenths,
            milesTenths = domain.milesTenths,
            dateEpochDays = domain.dateEpochDays,
            isRoundTrip = domain.isRoundTrip,
        )
    }
}

@Entity(tableName = "quarter_payments", primaryKeys = ["taxYear", "quarter"])
data class QuarterPaymentEntity(
    val taxYear: Int,
    val quarter: Int,
    val paidCents: Long,
    val paidEpochDays: Long,
) {
    fun toDomain(): QuarterPaymentRecord = QuarterPaymentRecord(
        taxYear = taxYear,
        quarter = quarter,
        paidCents = paidCents,
        paidEpochDays = paidEpochDays,
    )

    companion object {
        fun fromDomain(domain: QuarterPaymentRecord): QuarterPaymentEntity = QuarterPaymentEntity(
            taxYear = domain.taxYear,
            quarter = domain.quarter,
            paidCents = domain.paidCents,
            paidEpochDays = domain.paidEpochDays,
        )
    }
}
