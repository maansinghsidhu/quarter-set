package com.northfield.quarterset

import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.FilingStatus
import com.northfield.quarterset.domain.IncomeCategory
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.MileageTrip
import com.northfield.quarterset.domain.QuarterPaymentRecord
import com.northfield.quarterset.domain.ScheduleCCategory
import com.northfield.quarterset.domain.TaxEngine
import com.northfield.quarterset.domain.TaxYearConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TaxEngineTest {

    @Test
    fun `calculates schedule C net profit, SE tax, half-SE, and 20pct QBI accurately`() {
        val config = TaxYearConfig(
            taxYear = 2025,
            filingStatus = FilingStatus.SINGLE,
            stateTaxRatePercent = 5.0,
            homeTotalSqFt = 1000,
            officeSqFt = 200,
            useSimplifiedHomeOffice = true,
            mileageRateCentsPerMile = 70,
        )
        val incomes = listOf(
            IncomeEntry("i1", 2025, 1, "Acme Corp", 10_000_000L, IncomeCategory.NEC_1099, 20_100L),
        )
        val deductions = listOf(
            DeductionEntry(
                id = "d1",
                taxYear = 2025,
                quarter = 1,
                vendorName = "Client Lunch",
                amountCents = 100_000L,
                scheduleCCategory = ScheduleCCategory.LINE_24B_MEALS_50PCT,
                deductibleRatioPercent = 50,
                dateEpochDays = 20_101L,
            ),
        )
        val trips = listOf(
            MileageTrip("t1", 2025, 1, "Site", 10_000L, 11_000L, 1_000L, 20_102L, false),
        )

        val summary = TaxEngine.calculate(
            config = config,
            incomeEntries = incomes,
            deductionEntries = deductions,
            mileageTrips = trips,
            payments = listOf(QuarterPaymentRecord(2025, 1, 500_000L, 20_110L)),
            today = LocalDate.of(2025, 3, 1),
        )

        // Direct deduction: 50% of $1,000 = $500 (50,000c)
        assertEquals(50_000L, summary.directDeductionsCents)
        // Mileage: 100.0 mi * $0.70 = $70 (7,000c)
        assertEquals(7_000L, summary.mileageDeductionCents)
        // Home office simplified: 200 sqft * $5 = $1,000 (100,000c)
        assertEquals(100_000L, summary.homeOffice.activeDeductionCents)
        // Net profit: $100,000 - $1,570 = $98,430 (9,843,000c)
        assertEquals(9_843_000L, summary.scheduleCNetProfitCents)
        assertTrue(summary.seTaxCents > 1_300_000L)
        assertEquals(summary.seTaxCents / 2L, summary.halfSeDeductionCents)
        assertTrue(summary.qbiDeductionCents > 1_000_000L)
        assertEquals(100, summary.safeHarborMultiplierPercent)
        assertEquals(500_000L, summary.totalPaidCents)
        assertEquals(1, summary.nextDeadline.quarter)
        assertEquals(45L, summary.nextDeadline.daysRemaining)
    }

    @Test
    fun `home office simplified caps at 300 sqft while actual uses full percentage`() {
        val cfg = TaxYearConfig(
            homeTotalSqFt = 2000,
            officeSqFt = 400,
            useSimplifiedHomeOffice = false,
            actualHomeExpensesAnnualCents = 3_000_000L,
        )
        val home = TaxEngine.computeHomeOffice(cfg)
        assertEquals(150_000L, home.simplifiedDeductionCents) // capped at 300 * $5 = $1,500
        assertEquals(600_000L, home.actualDeductionCents) // 20% of $30,000 = $6,000
        assertEquals(600_000L, home.activeDeductionCents)
        assertEquals(20.0, home.ratioPercent, 0.01)
    }

    @Test
    fun `high prior AGI triggers 110 percent safe harbor multiplier`() {
        val cfg = TaxYearConfig(
            taxYear = 2025,
            priorYearTotalTaxCents = 2_000_000L,
            priorYearAgiCents = 18_000_000L,
        )
        val summary = TaxEngine.calculate(
            config = cfg,
            incomeEntries = listOf(
                IncomeEntry("i1", 2025, 1, "Big Co", 20_000_000L, IncomeCategory.NEC_1099, 20_100L),
            ),
            deductionEntries = emptyList(),
            mileageTrips = emptyList(),
            payments = emptyList(),
            today = LocalDate.of(2025, 5, 1),
        )
        assertEquals(110, summary.safeHarborMultiplierPercent)
        assertEquals(2_200_000L, summary.safeHarborAnnualTargetCents)
        assertEquals(2, summary.nextDeadline.quarter)
    }

    @Test
    fun `self employment tax is zero below 400 dollar IRS threshold`() {
        assertEquals(0L, TaxEngine.computeSelfEmploymentTaxCents(39_999L, FilingStatus.SINGLE))
        assertTrue(TaxEngine.computeSelfEmploymentTaxCents(40_000L, FilingStatus.SINGLE) > 0L)
    }
}
