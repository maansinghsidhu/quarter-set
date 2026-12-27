package com.northfield.quarterset.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.TaxCalculationSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object PdfTaxPacketGenerator {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val MARGIN = 44f

    suspend fun writeExportFile(
        context: Context,
        fileName: String,
        content: String,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        file
    }

    suspend fun generateCpaPdfPacket(
        context: Context,
        summary: TaxCalculationSummary,
        incomes: List<IncomeEntry>,
        deductions: List<DeductionEntry>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(dir, "QuarterSet_CPA_Packet_FY${summary.taxYear}.pdf")

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        drawSummaryPage(page.canvas, summary, incomes, deductions)
        document.finishPage(page)

        outFile.outputStream().use { stream ->
            document.writeTo(stream)
        }
        document.close()
        outFile
    }

    private fun drawSummaryPage(
        canvas: Canvas,
        summary: TaxCalculationSummary,
        incomes: List<IncomeEntry>,
        deductions: List<DeductionEntry>,
    ) {
        val titlePaint = Paint().apply {
            color = Color.rgb(3, 105, 161)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerPaint = Paint().apply {
            color = Color.rgb(24, 24, 27)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(63, 63, 70)
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(214, 211, 209)
            strokeWidth = 1f
        }

        var y = 56f
        canvas.drawText("QuarterSet CPA Tax Packet — FY ${summary.taxYear}", MARGIN, y, titlePaint)
        y += 22f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        y += 24f

        canvas.drawText("Schedule C & Safe-Harbor Summary", MARGIN, y, headerPaint)
        y += 18f
        val rows = listOf(
            "Gross 1099 / Direct Income" to ExportFormatter.formatCents(summary.grossIncomeCents),
            "Direct Business Deductions" to ExportFormatter.formatCents(summary.directDeductionsCents),
            "IRS Standard Mileage (${ExportFormatter.formatMilesTenths(summary.totalBusinessMilesTenths)} mi)" to
                ExportFormatter.formatCents(summary.mileageDeductionCents),
            "Home Office (${summary.homeOffice.officeSqFt}/${summary.homeOffice.homeTotalSqFt} sqft)" to
                ExportFormatter.formatCents(summary.homeOffice.activeDeductionCents),
            "Schedule C Net Profit (Line 31)" to ExportFormatter.formatCents(summary.scheduleCNetProfitCents),
            "Self-Employment Tax (15.3%)" to ExportFormatter.formatCents(summary.seTaxCents),
            "QBI Deduction (20% Sec. 199A)" to ExportFormatter.formatCents(summary.qbiDeductionCents),
            "Federal + State Estimated Tax" to
                ExportFormatter.formatCents(summary.federalIncomeTaxCents + summary.stateTaxCents),
            "Total Annual Tax (${String.format(Locale.US, "%.1f", summary.effectiveTaxRatePercent)}%)" to
                ExportFormatter.formatCents(summary.totalEstimatedTaxCents),
            "Safe-Harbor Target (${summary.safeHarborMultiplierPercent}%)" to
                ExportFormatter.formatCents(summary.safeHarborAnnualTargetCents),
            "Paid Year-To-Date" to ExportFormatter.formatCents(summary.totalPaidCents),
        )

        rows.forEach { (label, value) ->
            canvas.drawText(label.take(46), MARGIN, y, bodyPaint)
            canvas.drawText(value, PAGE_WIDTH - MARGIN - 110f, y, bodyPaint)
            y += 16f
        }

        y += 12f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
        y += 22f
        canvas.drawText("Quarterly Installment Schedule (Form 1040-ES)", MARGIN, y, headerPaint)
        y += 18f
        summary.quarters.forEach { q ->
            val text = "Q${q.quarter}: Target ${ExportFormatter.formatCents(q.safeHarborInstallmentCents)} " +
                "| Paid ${ExportFormatter.formatCents(q.paidCents)} " +
                "| Income ${ExportFormatter.formatCents(q.grossIncomeCents)}"
            canvas.drawText(text, MARGIN, y, bodyPaint)
            y += 16f
        }

        y += 14f
        canvas.drawText(
            "Entries included: ${incomes.count { it.taxYear == summary.taxYear }} income, " +
                "${deductions.count { it.taxYear == summary.taxYear }} deductions",
            MARGIN,
            y,
            bodyPaint,
        )
    }
}
