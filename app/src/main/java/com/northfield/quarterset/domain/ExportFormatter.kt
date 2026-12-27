package com.northfield.quarterset.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.Locale

@Serializable
data class QuarterSetBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtIso: String,
    val configs: List<TaxYearConfig>,
    val incomeEntries: List<IncomeEntry>,
    val deductionEntries: List<DeductionEntry>,
    val mileageTrips: List<MileageTrip>,
    val payments: List<QuarterPaymentRecord>,
)

object ExportFormatter {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 5000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val trimmedStart = cleaned.trimStart()
        val dangerousPrefix = trimmedStart.firstOrNull()?.let { ch ->
            ch == '=' || ch == '+' || ch == '-' || ch == '@' || ch == '\t' || ch == '\r'
        } == true
        val safeValue = if (dangerousPrefix) "'$cleaned" else cleaned
        val escaped = safeValue.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun formatCents(cents: Long): String {
        val negative = cents < 0L
        val absCents = kotlin.math.abs(cents)
        val dollars = absCents / 100L
        val remCents = absCents % 100L
        val formattedDollars = String.format(Locale.US, "%,d", dollars)
        val prefix = if (negative) "-$" else "$"
        return "$prefix$formattedDollars.${remCents.toString().padStart(2, '0')}"
    }

    fun formatMilesTenths(tenths: Long): String {
        val whole = tenths / 10L
        val frac = kotlin.math.abs(tenths % 10L)
        return String.format(Locale.US, "%,d.%d", whole, frac)
    }

    fun buildScheduleCCsv(
        summary: TaxCalculationSummary,
        incomeEntries: List<IncomeEntry>,
        deductionEntries: List<DeductionEntry>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("Section,Quarter,Date,Counterparty,Category_Line,Gross_Or_Amount,Deductible_Amount,Notes")
        sb.appendLine(
            listOf(
                "SUMMARY",
                "FY${summary.taxYear}",
                "",
                "Gross Receipts",
                "Schedule C Line 1",
                formatCents(summary.grossIncomeCents),
                formatCents(summary.grossIncomeCents),
                "Total 1099 & Direct Income",
            ).joinToString(",") { sanitizeCsvCell(it) },
        )
        sb.appendLine(
            listOf(
                "SUMMARY",
                "FY${summary.taxYear}",
                "",
                "Business Mileage",
                "Schedule C Line 9",
                formatMilesTenths(summary.totalBusinessMilesTenths) + " mi",
                formatCents(summary.mileageDeductionCents),
                "IRS Standard Mileage Rate",
            ).joinToString(",") { sanitizeCsvCell(it) },
        )
        sb.appendLine(
            listOf(
                "SUMMARY",
                "FY${summary.taxYear}",
                "",
                "Home Office",
                "Form 8829 / Line 30",
                "${summary.homeOffice.officeSqFt}/${summary.homeOffice.homeTotalSqFt} sqft",
                formatCents(summary.homeOffice.activeDeductionCents),
                if (summary.homeOffice.usingSimplified) "Simplified $5/sqft" else "Actual Expense %",
            ).joinToString(",") { sanitizeCsvCell(it) },
        )
        sb.appendLine(
            listOf(
                "SUMMARY",
                "FY${summary.taxYear}",
                "",
                "Schedule C Net Profit",
                "Line 31",
                formatCents(summary.scheduleCNetProfitCents),
                formatCents(summary.totalEstimatedTaxCents),
                "SE + Federal + State Est. Tax",
            ).joinToString(",") { sanitizeCsvCell(it) },
        )

        incomeEntries.filter { it.taxYear == summary.taxYear }.forEach { entry ->
            sb.appendLine(
                listOf(
                    "INCOME",
                    "Q${entry.quarter}",
                    LocalDate.ofEpochDay(entry.receivedDateEpochDays).toString(),
                    entry.clientName,
                    entry.category.name,
                    formatCents(entry.amountCents),
                    formatCents(entry.amountCents),
                    entry.notes,
                ).joinToString(",") { sanitizeCsvCell(it) },
            )
        }

        deductionEntries.filter { it.taxYear == summary.taxYear }.forEach { item ->
            sb.appendLine(
                listOf(
                    "DEDUCTION",
                    "Q${item.quarter}",
                    LocalDate.ofEpochDay(item.dateEpochDays).toString(),
                    item.vendorName,
                    "${item.scheduleCCategory.irsLineCode} (${item.deductibleRatioPercent}%)",
                    formatCents(item.amountCents),
                    formatCents(item.deductibleCents),
                    item.notes,
                ).joinToString(",") { sanitizeCsvCell(it) },
            )
        }
        return sb.toString()
    }

    fun buildMileageCsv(taxYear: Int, rateCentsPerMile: Int, trips: List<MileageTrip>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "TaxYear,Quarter,Date,Purpose,Odometer_Start,Odometer_End,Round_Trip,Business_Miles,IRS_Deduction",
        )
        trips.filter { it.taxYear == taxYear }.forEach { trip ->
            val dedCents = TaxEngine.computeMileageDeductionCents(trip.milesTenths, rateCentsPerMile)
            sb.appendLine(
                listOf(
                    trip.taxYear.toString(),
                    "Q${trip.quarter}",
                    LocalDate.ofEpochDay(trip.dateEpochDays).toString(),
                    trip.purpose,
                    formatMilesTenths(trip.odometerStartTenths),
                    formatMilesTenths(trip.odometerEndTenths),
                    if (trip.isRoundTrip) "YES" else "NO",
                    formatMilesTenths(trip.milesTenths),
                    formatCents(dedCents),
                ).joinToString(",") { sanitizeCsvCell(it) },
            )
        }
        return sb.toString()
    }

    fun encodeBackupJson(payload: QuarterSetBackupPayload): String = json.encodeToString(payload)

    fun decodeBackupJson(rawBytes: ByteArray): Result<QuarterSetBackupPayload> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB limit"))
        }
        return runCatching {
            val parsed = json.decodeFromString<QuarterSetBackupPayload>(rawBytes.decodeToString())
            val totalRecords = parsed.configs.size +
                parsed.incomeEntries.size +
                parsed.deductionEntries.size +
                parsed.mileageTrips.size +
                parsed.payments.size
            require(totalRecords <= MAX_IMPORT_RECORDS) { "Backup exceeds $MAX_IMPORT_RECORDS record cap" }
            parsed
        }
    }
}
