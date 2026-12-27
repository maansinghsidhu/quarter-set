package com.northfield.quarterset.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToLong

object TaxEngine {
    private const val SE_EARNINGS_MULTIPLIER = 0.9235
    private const val SE_THRESHOLD_CENTS = 40_000L
    private const val SS_WAGE_CAP_CENTS = 17_610_000L
    private const val SS_RATE = 0.124
    private const val MEDICARE_RATE = 0.029
    private const val ADDL_MEDICARE_RATE = 0.009
    private const val ADDL_MEDICARE_SINGLE_CENTS = 20_000_000L
    private const val ADDL_MEDICARE_MFJ_CENTS = 25_000_000L
    private const val PRIOR_AGI_HIGH_EARNER_CENTS = 15_000_000L
    private const val SIMPLIFIED_CAP_SQFT = 300
    private const val SIMPLIFIED_CENTS_PER_SQFT = 500L
    private const val QBI_RATE = 0.20

    private data class Bracket(val limitCents: Long, val rate: Double)

    private val singleBrackets = listOf(
        Bracket(1_192_500L, 0.10),
        Bracket(4_847_500L, 0.12),
        Bracket(10_335_000L, 0.22),
        Bracket(19_730_000L, 0.24),
        Bracket(25_052_500L, 0.32),
        Bracket(62_635_000L, 0.35),
        Bracket(Long.MAX_VALUE, 0.37),
    )

    private val mfjBrackets = listOf(
        Bracket(2_385_000L, 0.10),
        Bracket(9_695_000L, 0.12),
        Bracket(20_670_000L, 0.22),
        Bracket(39_460_000L, 0.24),
        Bracket(50_105_000L, 0.32),
        Bracket(75_160_000L, 0.35),
        Bracket(Long.MAX_VALUE, 0.37),
    )

    private val hohBrackets = listOf(
        Bracket(1_700_000L, 0.10),
        Bracket(6_485_000L, 0.12),
        Bracket(10_335_000L, 0.22),
        Bracket(19_730_000L, 0.24),
        Bracket(25_050_000L, 0.32),
        Bracket(62_635_000L, 0.35),
        Bracket(Long.MAX_VALUE, 0.37),
    )

    fun calculate(
        config: TaxYearConfig,
        incomeEntries: List<IncomeEntry>,
        deductionEntries: List<DeductionEntry>,
        mileageTrips: List<MileageTrip>,
        payments: List<QuarterPaymentRecord>,
        today: LocalDate = LocalDate.now(),
    ): TaxCalculationSummary {
        val yearIncome = incomeEntries.filter { it.taxYear == config.taxYear }
        val yearDeductions = deductionEntries.filter { it.taxYear == config.taxYear }
        val yearMileage = mileageTrips.filter { it.taxYear == config.taxYear }
        val yearPayments = payments.filter { it.taxYear == config.taxYear }

        val grossIncomeCents = yearIncome.sumOf { it.amountCents.coerceAtLeast(0L) }
        val directDeductionsCents = yearDeductions.sumOf { it.deductibleCents.coerceAtLeast(0L) }
        val totalMilesTenths = yearMileage.sumOf { it.milesTenths.coerceAtLeast(0L) }
        val mileageDeductionCents = computeMileageDeductionCents(totalMilesTenths, config.mileageRateCentsPerMile)
        val homeOffice = computeHomeOffice(config)

        val totalDeductionsCents = directDeductionsCents + mileageDeductionCents + homeOffice.activeDeductionCents
        val netProfitCents = (grossIncomeCents - totalDeductionsCents).coerceAtLeast(0L)

        val seTaxCents = computeSelfEmploymentTaxCents(netProfitCents, config.filingStatus)
        val halfSeDeductionCents = seTaxCents / 2L
        val standardDeductionCents = standardDeductionCents(config.filingStatus)
        val qbiBase = (netProfitCents - halfSeDeductionCents).coerceAtLeast(0L)
        val taxableBeforeQbi = (qbiBase - standardDeductionCents).coerceAtLeast(0L)
        val qbiDeductionCents = (minOf(qbiBase, taxableBeforeQbi) * QBI_RATE).roundToLong()

        val federalTaxableCents = (taxableBeforeQbi - qbiDeductionCents).coerceAtLeast(0L)
        val federalIncomeTaxCents = computeProgressiveTax(federalTaxableCents, config.filingStatus)
        val clampedStateRate = config.stateTaxRatePercent.coerceIn(0.0, 20.0)
        val stateTaxCents = (netProfitCents * (clampedStateRate / 100.0)).roundToLong()
        val totalEstimatedTaxCents = seTaxCents + federalIncomeTaxCents + stateTaxCents

        val effectiveRatePercent = if (grossIncomeCents > 0L) {
            (totalEstimatedTaxCents.toDouble() / grossIncomeCents.toDouble()) * 100.0
        } else {
            0.0
        }

        val safeHarborMultiplier = if (config.priorYearAgiCents > PRIOR_AGI_HIGH_EARNER_CENTS) 110 else 100
        val safeHarborAnnualTargetCents = computeSafeHarborAnnualCents(
            config = config,
            totalEstimatedTaxCents = totalEstimatedTaxCents,
            multiplierPercent = safeHarborMultiplier,
        )

        val quarterBreakdowns = buildQuarterBreakdowns(
            config = config,
            yearIncome = yearIncome,
            yearDeductions = yearDeductions,
            yearMileage = yearMileage,
            yearPayments = yearPayments,
            homeOfficeAnnualCents = homeOffice.activeDeductionCents,
            grossIncomeCents = grossIncomeCents,
            totalEstimatedTaxCents = totalEstimatedTaxCents,
            safeHarborAnnualTargetCents = safeHarborAnnualTargetCents,
        )

        val totalPaidCents = quarterBreakdowns.sumOf { it.paidCents }
        val remainingBalanceCents = (safeHarborAnnualTargetCents - totalPaidCents).coerceAtLeast(0L)

        return TaxCalculationSummary(
            taxYear = config.taxYear,
            grossIncomeCents = grossIncomeCents,
            directDeductionsCents = directDeductionsCents,
            mileageDeductionCents = mileageDeductionCents,
            totalBusinessMilesTenths = totalMilesTenths,
            homeOffice = homeOffice,
            totalDeductionsCents = totalDeductionsCents,
            scheduleCNetProfitCents = netProfitCents,
            seTaxCents = seTaxCents,
            halfSeDeductionCents = halfSeDeductionCents,
            qbiDeductionCents = qbiDeductionCents,
            federalIncomeTaxCents = federalIncomeTaxCents,
            stateTaxCents = stateTaxCents,
            totalEstimatedTaxCents = totalEstimatedTaxCents,
            effectiveTaxRatePercent = effectiveRatePercent,
            safeHarborMultiplierPercent = safeHarborMultiplier,
            safeHarborAnnualTargetCents = safeHarborAnnualTargetCents,
            totalPaidCents = totalPaidCents,
            remainingAnnualBalanceCents = remainingBalanceCents,
            quarters = quarterBreakdowns,
            nextDeadline = nextDeadline(config.taxYear, today),
        )
    }

    fun computeHomeOffice(config: TaxYearConfig): HomeOfficeBreakdown {
        val totalSqFt = config.homeTotalSqFt.coerceAtLeast(1)
        val officeSqFt = config.officeSqFt.coerceIn(0, totalSqFt)
        val ratio = officeSqFt.toDouble() / totalSqFt.toDouble()
        val simplifiedCents = minOf(officeSqFt, SIMPLIFIED_CAP_SQFT).toLong() * SIMPLIFIED_CENTS_PER_SQFT
        val actualCents = (config.actualHomeExpensesAnnualCents.coerceAtLeast(0L) * ratio).roundToLong()
        val activeCents = if (config.useSimplifiedHomeOffice) simplifiedCents else actualCents
        return HomeOfficeBreakdown(
            homeTotalSqFt = totalSqFt,
            officeSqFt = officeSqFt,
            ratioPercent = ratio * 100.0,
            simplifiedDeductionCents = simplifiedCents,
            actualDeductionCents = actualCents,
            activeDeductionCents = activeCents,
            usingSimplified = config.useSimplifiedHomeOffice,
        )
    }

    fun computeMileageDeductionCents(milesTenths: Long, rateCentsPerMile: Int): Long {
        if (milesTenths <= 0L || rateCentsPerMile <= 0) return 0L
        return (milesTenths * rateCentsPerMile.toLong()) / 10L
    }

    fun computeSelfEmploymentTaxCents(netProfitCents: Long, filingStatus: FilingStatus): Long {
        if (netProfitCents < SE_THRESHOLD_CENTS) return 0L
        val seEarnings = (netProfitCents * SE_EARNINGS_MULTIPLIER).roundToLong()
        val ssTax = (minOf(seEarnings, SS_WAGE_CAP_CENTS) * SS_RATE).roundToLong()
        val medicareTax = (seEarnings * MEDICARE_RATE).roundToLong()
        val addlThreshold = when (filingStatus) {
            FilingStatus.MARRIED_JOINT -> ADDL_MEDICARE_MFJ_CENTS
            FilingStatus.SINGLE, FilingStatus.HEAD_OF_HOUSEHOLD -> ADDL_MEDICARE_SINGLE_CENTS
        }
        val addlMedicare = ((seEarnings - addlThreshold).coerceAtLeast(0L) * ADDL_MEDICARE_RATE).roundToLong()
        return ssTax + medicareTax + addlMedicare
    }

    fun computeProgressiveTax(taxableCents: Long, filingStatus: FilingStatus): Long {
        if (taxableCents <= 0L) return 0L
        val brackets = when (filingStatus) {
            FilingStatus.SINGLE -> singleBrackets
            FilingStatus.MARRIED_JOINT -> mfjBrackets
            FilingStatus.HEAD_OF_HOUSEHOLD -> hohBrackets
        }
        var previousLimit = 0L
        var totalTax = 0.0
        for (bracket in brackets) {
            if (taxableCents <= previousLimit) break
            val slice = minOf(taxableCents, bracket.limitCents) - previousLimit
            totalTax += slice * bracket.rate
            previousLimit = bracket.limitCents
        }
        return totalTax.roundToLong()
    }

    fun standardDeductionCents(filingStatus: FilingStatus): Long = when (filingStatus) {
        FilingStatus.SINGLE -> 1_500_000L
        FilingStatus.MARRIED_JOINT -> 3_000_000L
        FilingStatus.HEAD_OF_HOUSEHOLD -> 2_250_000L
    }

    fun quarterForDate(date: LocalDate): Int = when (date.monthValue) {
        in 1..3 -> 1
        in 4..5 -> 2
        in 6..8 -> 3
        else -> 4
    }

    fun nextDeadline(taxYear: Int, today: LocalDate): DeadlineInfo {
        val schedule = listOf(
            DeadlineInfo(1, taxYear, 4, 15, 0L),
            DeadlineInfo(2, taxYear, 6, 15, 0L),
            DeadlineInfo(3, taxYear, 9, 15, 0L),
            DeadlineInfo(4, taxYear + 1, 1, 15, 0L),
        )
        for (item in schedule) {
            val dueDate = LocalDate.of(item.dueYear, item.dueMonth, item.dueDay)
            val days = ChronoUnit.DAYS.between(today, dueDate)
            if (days >= 0L) {
                return item.copy(daysRemaining = days)
            }
        }
        val finalDue = LocalDate.of(taxYear + 1, 1, 15)
        return DeadlineInfo(4, taxYear + 1, 1, 15, ChronoUnit.DAYS.between(today, finalDue))
    }

    fun computeYearlyComparison(
        configs: List<TaxYearConfig>,
        incomeEntries: List<IncomeEntry>,
        deductionEntries: List<DeductionEntry>,
        mileageTrips: List<MileageTrip>,
        payments: List<QuarterPaymentRecord>,
    ): List<YearlyVarianceRow> {
        val years = (configs.map { it.taxYear } + incomeEntries.map { it.taxYear } + listOf(2024, 2025, 2026))
            .distinct()
            .sorted()
        return years.map { year ->
            val cfg = configs.firstOrNull { it.taxYear == year } ?: TaxYearConfig(taxYear = year)
            val summary = calculate(cfg, incomeEntries, deductionEntries, mileageTrips, payments)
            YearlyVarianceRow(
                taxYear = year,
                grossIncomeCents = summary.grossIncomeCents,
                totalDeductionsCents = summary.totalDeductionsCents,
                netProfitCents = summary.scheduleCNetProfitCents,
                totalTaxCents = summary.totalEstimatedTaxCents,
                effectiveRatePercent = summary.effectiveTaxRatePercent,
            )
        }
    }

    private fun computeSafeHarborAnnualCents(
        config: TaxYearConfig,
        totalEstimatedTaxCents: Long,
        multiplierPercent: Int,
    ): Long {
        if (config.priorYearTotalTaxCents <= 0L) {
            return totalEstimatedTaxCents
        }
        val priorHarbor = (config.priorYearTotalTaxCents * multiplierPercent) / 100L
        val currentNinetyPct = (totalEstimatedTaxCents * 90L) / 100L
        return minOf(priorHarbor, currentNinetyPct.coerceAtLeast(priorHarbor.coerceAtMost(totalEstimatedTaxCents)))
    }

    private fun buildQuarterBreakdowns(
        config: TaxYearConfig,
        yearIncome: List<IncomeEntry>,
        yearDeductions: List<DeductionEntry>,
        yearMileage: List<MileageTrip>,
        yearPayments: List<QuarterPaymentRecord>,
        homeOfficeAnnualCents: Long,
        grossIncomeCents: Long,
        totalEstimatedTaxCents: Long,
        safeHarborAnnualTargetCents: Long,
    ): List<QuarterBreakdown> {
        val homeOfficeQuarterCents = homeOfficeAnnualCents / 4L
        val safeHarborPerQuarter = safeHarborAnnualTargetCents / 4L
        return (1..4).map { q ->
            val qIncome = yearIncome.filter { it.quarter == q }.sumOf { it.amountCents.coerceAtLeast(0L) }
            val qDeductions = yearDeductions.filter { it.quarter == q }.sumOf { it.deductibleCents.coerceAtLeast(0L) }
            val qMilesTenths = yearMileage.filter { it.quarter == q }.sumOf { it.milesTenths.coerceAtLeast(0L) }
            val qMileageDeduction = computeMileageDeductionCents(qMilesTenths, config.mileageRateCentsPerMile)
            val taxShare = if (grossIncomeCents > 0L) {
                ((totalEstimatedTaxCents.toDouble() * qIncome.toDouble()) / grossIncomeCents.toDouble()).roundToLong()
            } else {
                0L
            }
            val paid = yearPayments.filter { it.quarter == q }.sumOf { it.paidCents.coerceAtLeast(0L) }
            QuarterBreakdown(
                quarter = q,
                grossIncomeCents = qIncome,
                directDeductionsCents = qDeductions,
                mileageDeductionCents = qMileageDeduction,
                homeOfficeShareCents = homeOfficeQuarterCents,
                estimatedTaxShareCents = taxShare,
                safeHarborInstallmentCents = safeHarborPerQuarter,
                paidCents = paid,
                totalMilesTenths = qMilesTenths,
            )
        }
    }
}
