package com.northfield.quarterset

import com.northfield.quarterset.data.ai.ReceiptTaxClassifier
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.IncomeCategory
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.QuarterSetBackupPayload
import com.northfield.quarterset.domain.ScheduleCCategory
import com.northfield.quarterset.domain.TaxEngine
import com.northfield.quarterset.domain.TaxYearConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class ExportAndAiTest {

    @Test
    fun `csv sanitizer neutralizes formula injection prefixes and escapes quotes`() {
        assertEquals("\"'=cmd|' /C calc'!A0\"", ExportFormatter.sanitizeCsvCell("=cmd|' /C calc'!A0"))
        assertEquals("\"'+1+1\"", ExportFormatter.sanitizeCsvCell("+1+1"))
        assertEquals("\"'-100\"", ExportFormatter.sanitizeCsvCell("-100"))
        assertEquals("\"'@SUM(A1:A2)\"", ExportFormatter.sanitizeCsvCell("@SUM(A1:A2)"))
        assertEquals("\"'  =HYPERLINK()\"", ExportFormatter.sanitizeCsvCell("  =HYPERLINK()"))
        assertEquals("\"Acme \"\"Studio\"\" LLC\"", ExportFormatter.sanitizeCsvCell("Acme \"Studio\" LLC"))
    }

    @Test
    fun `schedule C csv includes sanitized summary and rows`() {
        val cfg = TaxYearConfig(taxYear = 2025)
        val incomes = listOf(IncomeEntry("1", 2025, 1, "=EvilClient", 500_000L, IncomeCategory.NEC_1099, 20_100L))
        val deds = listOf(
            DeductionEntry(
                id = "d1",
                taxYear = 2025,
                quarter = 1,
                vendorName = "Adobe",
                amountCents = 60_00L,
                scheduleCCategory = ScheduleCCategory.LINE_27A_SOFTWARE_SUBS,
                dateEpochDays = 20_101L,
            ),
        )
        val summary = TaxEngine.calculate(
            cfg,
            com.northfield.quarterset.domain.TaxLedgerInputs(incomes, deds, emptyList(), emptyList()),
        )
        val csv = ExportFormatter.buildScheduleCCsv(summary, incomes, deds)
        assertTrue(csv.contains("'=EvilClient"))
        assertTrue(csv.contains("Line 27a (100%)"))
    }

    @Test
    fun `json backup enforces max size cap and decodes valid payload`() {
        val oversized = ByteArray(ExportFormatter.MAX_IMPORT_BYTES + 1) { 'a'.code.toByte() }
        assertTrue(ExportFormatter.decodeBackupJson(oversized).isFailure)

        val payload = QuarterSetBackupPayload(
            exportedAtIso = "2025-05-01T00:00:00Z",
            configs = listOf(TaxYearConfig(2025)),
            incomeEntries = listOf(IncomeEntry("i1", 2025, 1, "Client", 100_000L, IncomeCategory.NEC_1099, 20_100L)),
            deductionEntries = emptyList(),
            mileageTrips = emptyList(),
            payments = emptyList(),
        )
        val encoded = ExportFormatter.encodeBackupJson(payload)
        val decoded = ExportFormatter.decodeBackupJson(encoded.toByteArray())
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().incomeEntries.size)
    }

    @Test
    fun `offline receipt classifier maps meals at 50pct and software at 100pct`() {
        val classifier = ReceiptTaxClassifier(RuntimeEnvironment.getApplication())
        val meal = classifier.classifyDeterministicFallback("Blue Bottle Cafe Lunch $42.50")
        assertEquals(ScheduleCCategory.LINE_24B_MEALS_50PCT, meal.category)
        assertEquals(50, meal.deductibleRatioPercent)
        assertEquals(4250L, meal.amountCents)
        assertFalse(meal.poweredByLiveGemini)

        val saas = classifier.classifyDeterministicFallback("Adobe Creative Cloud $59.99")
        assertEquals(ScheduleCCategory.LINE_27A_SOFTWARE_SUBS, saas.category)
        assertEquals(100, saas.deductibleRatioPercent)
        assertEquals(5999L, saas.amountCents)
    }
}
