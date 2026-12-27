package com.northfield.quarterset.domain

import kotlinx.serialization.Serializable

enum class FilingStatus {
    SINGLE,
    MARRIED_JOINT,
    HEAD_OF_HOUSEHOLD,
}

enum class IncomeCategory {
    NEC_1099,
    K_1099,
    DIRECT_INVOICE,
    ROYALTY,
}

enum class ScheduleCCategory(
    val irsLineCode: String,
    val defaultDeductiblePercent: Int,
) {
    LINE_8_ADVERTISING("Line 8", 100),
    LINE_15_INSURANCE("Line 15", 100),
    LINE_17_LEGAL_PROF("Line 17", 100),
    LINE_18_OFFICE("Line 18", 100),
    LINE_22_SUPPLIES("Line 22", 100),
    LINE_24A_TRAVEL("Line 24a", 100),
    LINE_24B_MEALS_50PCT("Line 24b", 50),
    LINE_25_UTILITIES("Line 25", 100),
    LINE_27A_SOFTWARE_SUBS("Line 27a", 100),
}

enum class QuarterFilter(val quarterNumber: Int?) {
    ALL(null),
    Q1(1),
    Q2(2),
    Q3(3),
    Q4(4),
}

@Serializable
data class TaxYearConfig(
    val taxYear: Int = 2025,
    val filingStatus: FilingStatus = FilingStatus.SINGLE,
    val stateTaxRatePercent: Double = 5.0,
    val priorYearTotalTaxCents: Long = 0L,
    val priorYearAgiCents: Long = 0L,
    val homeTotalSqFt: Int = 1400,
    val officeSqFt: Int = 180,
    val useSimplifiedHomeOffice: Boolean = true,
    val actualHomeExpensesAnnualCents: Long = 2_400_000L,
    val mileageRateCentsPerMile: Int = 70,
)

@Serializable
data class IncomeEntry(
    val id: String,
    val taxYear: Int,
    val quarter: Int,
    val clientName: String,
    val amountCents: Long,
    val category: IncomeCategory,
    val receivedDateEpochDays: Long,
    val notes: String = "",
)

@Serializable
data class DeductionEntry(
    val id: String,
    val taxYear: Int,
    val quarter: Int,
    val vendorName: String,
    val amountCents: Long,
    val scheduleCCategory: ScheduleCCategory,
    val deductibleRatioPercent: Int = scheduleCCategory.defaultDeductiblePercent,
    val dateEpochDays: Long,
    val notes: String = "",
    val aiClassified: Boolean = false,
) {
    val deductibleCents: Long
        get() = (amountCents * deductibleRatioPercent.coerceIn(0, 100)) / 100L
}

@Serializable
data class MileageTrip(
    val id: String,
    val taxYear: Int,
    val quarter: Int,
    val purpose: String,
    val odometerStartTenths: Long,
    val odometerEndTenths: Long,
    val milesTenths: Long,
    val dateEpochDays: Long,
    val isRoundTrip: Boolean = false,
)

@Serializable
data class QuarterPaymentRecord(
    val taxYear: Int,
    val quarter: Int,
    val paidCents: Long,
    val paidEpochDays: Long = 0L,
)

data class HomeOfficeBreakdown(
    val homeTotalSqFt: Int,
    val officeSqFt: Int,
    val ratioPercent: Double,
    val simplifiedDeductionCents: Long,
    val actualDeductionCents: Long,
    val activeDeductionCents: Long,
    val usingSimplified: Boolean,
)

data class QuarterBreakdown(
    val quarter: Int,
    val grossIncomeCents: Long,
    val directDeductionsCents: Long,
    val mileageDeductionCents: Long,
    val homeOfficeShareCents: Long,
    val estimatedTaxShareCents: Long,
    val safeHarborInstallmentCents: Long,
    val paidCents: Long,
    val totalMilesTenths: Long,
) {
    val remainingSetAsideCents: Long
        get() = (safeHarborInstallmentCents - paidCents).coerceAtLeast(0L)
}

data class DeadlineInfo(
    val quarter: Int,
    val dueYear: Int,
    val dueMonth: Int,
    val dueDay: Int,
    val daysRemaining: Long,
)

data class TaxCalculationSummary(
    val taxYear: Int,
    val grossIncomeCents: Long,
    val directDeductionsCents: Long,
    val mileageDeductionCents: Long,
    val totalBusinessMilesTenths: Long,
    val homeOffice: HomeOfficeBreakdown,
    val totalDeductionsCents: Long,
    val scheduleCNetProfitCents: Long,
    val seTaxCents: Long,
    val halfSeDeductionCents: Long,
    val qbiDeductionCents: Long,
    val federalIncomeTaxCents: Long,
    val stateTaxCents: Long,
    val totalEstimatedTaxCents: Long,
    val effectiveTaxRatePercent: Double,
    val safeHarborMultiplierPercent: Int,
    val safeHarborAnnualTargetCents: Long,
    val totalPaidCents: Long,
    val remainingAnnualBalanceCents: Long,
    val quarters: List<QuarterBreakdown>,
    val nextDeadline: DeadlineInfo,
)

data class YearlyVarianceRow(
    val taxYear: Int,
    val grossIncomeCents: Long,
    val totalDeductionsCents: Long,
    val netProfitCents: Long,
    val totalTaxCents: Long,
    val effectiveRatePercent: Double,
)
