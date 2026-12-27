package com.northfield.quarterset.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.quarterset.data.QuarterSetRepository
import com.northfield.quarterset.data.ai.ClassifiedReceiptResult
import com.northfield.quarterset.data.ai.ReceiptTaxClassifier
import com.northfield.quarterset.data.billing.BillingPlanId
import com.northfield.quarterset.data.billing.EntitlementRepository
import com.northfield.quarterset.data.billing.EntitlementState
import com.northfield.quarterset.data.export.PdfTaxPacketGenerator
import com.northfield.quarterset.data.local.QuarterSetDatabase
import com.northfield.quarterset.data.local.UserPreferencesRepository
import com.northfield.quarterset.data.local.UserPrefsSnapshot
import com.northfield.quarterset.data.sync.CloudSyncRepository
import com.northfield.quarterset.data.sync.CloudSyncState
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.FilingStatus
import com.northfield.quarterset.domain.IncomeCategory
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.MileageTrip
import com.northfield.quarterset.domain.QuarterFilter
import com.northfield.quarterset.domain.QuarterPaymentRecord
import com.northfield.quarterset.domain.ScheduleCCategory
import com.northfield.quarterset.domain.TaxCalculationSummary
import com.northfield.quarterset.domain.TaxEngine
import com.northfield.quarterset.domain.TaxYearConfig
import com.northfield.quarterset.domain.YearlyVarianceRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.util.UUID

enum class WorkbenchDestination {
    PIPELINE,
    LEDGER,
    OFFICE_MILES,
    CPA_PACKET,
}

enum class LedgerTypeFilter {
    ALL,
    INCOME,
    DEDUCTIONS,
}

data class QuarterSetUiState(
    val isLoading: Boolean = true,
    val destination: WorkbenchDestination = WorkbenchDestination.PIPELINE,
    val activeTaxYear: Int = 2025,
    val quarterFilter: QuarterFilter = QuarterFilter.ALL,
    val ledgerTypeFilter: LedgerTypeFilter = LedgerTypeFilter.ALL,
    val config: TaxYearConfig = TaxYearConfig(),
    val summary: TaxCalculationSummary = TaxEngine.calculate(
        TaxYearConfig(),
        emptyList(),
        emptyList(),
        emptyList(),
        emptyList(),
    ),
    val yearIncomes: List<IncomeEntry> = emptyList(),
    val yearDeductions: List<DeductionEntry> = emptyList(),
    val yearTrips: List<MileageTrip> = emptyList(),
    val yearPayments: List<QuarterPaymentRecord> = emptyList(),
    val yearlyComparison: List<YearlyVarianceRow> = emptyList(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val useDynamicColor: Boolean = false,
    val isAiClassifying: Boolean = false,
    val lastAiSuggestion: ClassifiedReceiptResult? = null,
    val showPaywallSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
)

sealed interface UiEvent {
    data class ShowMessage(val text: String) : UiEvent
    data class ShareExportFile(val file: File, val mimeType: String, val title: String) : UiEvent
}

class QuarterSetDependencies(
    val ledgerRepo: QuarterSetRepository,
    val entitlementRepo: EntitlementRepository,
    val classifier: ReceiptTaxClassifier,
    val cloudSyncRepo: CloudSyncRepository,
)

class QuarterSetViewModel(
    application: Application,
    private val deps: QuarterSetDependencies,
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, createDefaultDependencies(application))

    private val navState = MutableStateFlow(NavControls())
    private val aiState = MutableStateFlow(AiProgress())
    private val mutableEvents = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events = mutableEvents.asSharedFlow()

    private val dataBundleFlow = combine(
        deps.ledgerRepo.prefsFlow,
        deps.ledgerRepo.configsFlow,
        deps.ledgerRepo.incomeFlow,
        deps.ledgerRepo.deductionsFlow,
        deps.ledgerRepo.mileageFlow,
    ) { prefs, configs, incomes, deductions, trips ->
        LedgerDataSlice(prefs, configs, incomes, deductions, trips)
    }

    val uiState: StateFlow<QuarterSetUiState> = combine(
        dataBundleFlow,
        deps.ledgerRepo.paymentsFlow,
        deps.entitlementRepo.state,
        deps.cloudSyncRepo.state,
        combine(navState, aiState) { n, a -> n to a },
    ) { slice, payments, entitlement, cloud, (nav, ai) ->
        val year = slice.prefs.activeTaxYear
        val activeConfig = slice.configs.firstOrNull { it.taxYear == year }
            ?: TaxYearConfig(taxYear = year)
        val summary = TaxEngine.calculate(
            config = activeConfig,
            incomeEntries = slice.incomes,
            deductionEntries = slice.deductions,
            mileageTrips = slice.trips,
            payments = payments,
        )
        val qNum = nav.quarterFilter.quarterNumber
        val filteredIncomes = slice.incomes.filter {
            it.taxYear == year && (qNum == null || it.quarter == qNum)
        }
        val filteredDeductions = slice.deductions.filter {
            it.taxYear == year && (qNum == null || it.quarter == qNum)
        }
        val filteredTrips = slice.trips.filter {
            it.taxYear == year && (qNum == null || it.quarter == qNum)
        }
        val yearlyRows = TaxEngine.computeYearlyComparison(
            configs = slice.configs,
            incomeEntries = slice.incomes,
            deductionEntries = slice.deductions,
            mileageTrips = slice.trips,
            payments = payments,
        )
        QuarterSetUiState(
            isLoading = false,
            destination = nav.destination,
            activeTaxYear = year,
            quarterFilter = nav.quarterFilter,
            ledgerTypeFilter = nav.ledgerTypeFilter,
            config = activeConfig,
            summary = summary,
            yearIncomes = filteredIncomes,
            yearDeductions = filteredDeductions,
            yearTrips = filteredTrips,
            yearPayments = payments.filter { it.taxYear == year },
            yearlyComparison = yearlyRows,
            entitlement = entitlement,
            cloudSync = cloud,
            useDynamicColor = slice.prefs.useDynamicColor,
            isAiClassifying = ai.isClassifying,
            lastAiSuggestion = ai.lastResult,
            showPaywallSheet = nav.showPaywall,
            showSettingsSheet = nav.showSettings,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = QuarterSetUiState(),
    )

    fun selectDestination(dest: WorkbenchDestination) {
        navState.update { it.copy(destination = dest) }
    }

    fun selectQuarter(filter: QuarterFilter) {
        navState.update { it.copy(quarterFilter = filter) }
    }

    fun selectLedgerTypeFilter(filter: LedgerTypeFilter) {
        navState.update { it.copy(ledgerTypeFilter = filter) }
    }

    fun setTaxYear(year: Int) {
        viewModelScope.launch {
            deps.ledgerRepo.setActiveTaxYear(year)
        }
    }

    fun setPaywallVisible(visible: Boolean) {
        navState.update { it.copy(showPaywall = visible) }
    }

    fun setSettingsVisible(visible: Boolean) {
        navState.update { it.copy(showSettings = visible) }
    }

    fun onResume() {
        deps.entitlementRepo.onResume()
        deps.cloudSyncRepo.refreshAuthSnapshot()
    }

    fun addOrUpdateIncome(
        existingId: String?,
        clientName: String,
        amountCents: Long,
        quarter: Int,
        category: IncomeCategory,
        notes: String,
    ) {
        if (clientName.isBlank() || amountCents <= 0L) return
        val currentState = uiState.value
        viewModelScope.launch {
            deps.ledgerRepo.upsertIncome(
                IncomeEntry(
                    id = existingId ?: UUID.randomUUID().toString(),
                    taxYear = currentState.activeTaxYear,
                    quarter = quarter.coerceIn(1, 4),
                    clientName = clientName.trim(),
                    amountCents = amountCents,
                    category = category,
                    receivedDateEpochDays = LocalDate.now().toEpochDay(),
                    notes = notes.trim(),
                ),
            )
            syncWidgetSnapshot()
        }
    }

    fun deleteIncome(id: String) {
        viewModelScope.launch {
            deps.ledgerRepo.deleteIncome(id)
            syncWidgetSnapshot()
        }
    }

    fun addOrUpdateDeduction(
        existingId: String?,
        vendorName: String,
        amountCents: Long,
        quarter: Int,
        category: ScheduleCCategory,
        deductibleRatioPercent: Int,
        notes: String,
        aiClassified: Boolean = false,
    ) {
        if (vendorName.isBlank() || amountCents <= 0L) return
        val currentState = uiState.value
        viewModelScope.launch {
            deps.ledgerRepo.upsertDeduction(
                DeductionEntry(
                    id = existingId ?: UUID.randomUUID().toString(),
                    taxYear = currentState.activeTaxYear,
                    quarter = quarter.coerceIn(1, 4),
                    vendorName = vendorName.trim(),
                    amountCents = amountCents,
                    scheduleCCategory = category,
                    deductibleRatioPercent = deductibleRatioPercent.coerceIn(1, 100),
                    dateEpochDays = LocalDate.now().toEpochDay(),
                    notes = notes.trim(),
                    aiClassified = aiClassified,
                ),
            )
            syncWidgetSnapshot()
        }
    }

    fun deleteDeduction(id: String) {
        viewModelScope.launch {
            deps.ledgerRepo.deleteDeduction(id)
            syncWidgetSnapshot()
        }
    }

    fun logOdometerTrip(
        purpose: String,
        startTenths: Long,
        endTenths: Long,
        quarter: Int,
        isRoundTrip: Boolean,
    ) {
        val delta = (endTenths - startTenths).coerceAtLeast(0L)
        if (purpose.isBlank() || delta <= 0L) return
        val totalTenths = if (isRoundTrip) delta * 2L else delta
        val currentState = uiState.value
        viewModelScope.launch {
            deps.ledgerRepo.upsertMileageTrip(
                MileageTrip(
                    id = UUID.randomUUID().toString(),
                    taxYear = currentState.activeTaxYear,
                    quarter = quarter.coerceIn(1, 4),
                    purpose = purpose.trim(),
                    odometerStartTenths = startTenths,
                    odometerEndTenths = endTenths,
                    milesTenths = totalTenths,
                    dateEpochDays = LocalDate.now().toEpochDay(),
                    isRoundTrip = isRoundTrip,
                ),
            )
            syncWidgetSnapshot(lastOdometer = endTenths)
        }
    }

    fun deleteMileageTrip(id: String) {
        viewModelScope.launch {
            deps.ledgerRepo.deleteMileageTrip(id)
            syncWidgetSnapshot()
        }
    }

    fun updateHomeOffice(
        homeTotalSqFt: Int,
        officeSqFt: Int,
        useSimplified: Boolean,
        actualAnnualExpensesCents: Long,
    ) {
        val current = uiState.value.config
        val clampedTotal = homeTotalSqFt.coerceIn(100, 20_000)
        val clampedOffice = officeSqFt.coerceIn(0, clampedTotal)
        viewModelScope.launch {
            deps.ledgerRepo.saveConfig(
                current.copy(
                    homeTotalSqFt = clampedTotal,
                    officeSqFt = clampedOffice,
                    useSimplifiedHomeOffice = useSimplified,
                    actualHomeExpensesAnnualCents = actualAnnualExpensesCents.coerceAtLeast(0L),
                ),
            )
            syncWidgetSnapshot()
        }
    }

    fun updateTaxSettings(
        filingStatus: FilingStatus,
        stateTaxRatePercent: Double,
        priorYearTotalTaxCents: Long,
        priorYearAgiCents: Long,
        mileageRateCentsPerMile: Int,
    ) {
        val current = uiState.value.config
        viewModelScope.launch {
            deps.ledgerRepo.saveConfig(
                current.copy(
                    filingStatus = filingStatus,
                    stateTaxRatePercent = stateTaxRatePercent.coerceIn(0.0, 20.0),
                    priorYearTotalTaxCents = priorYearTotalTaxCents.coerceAtLeast(0L),
                    priorYearAgiCents = priorYearAgiCents.coerceAtLeast(0L),
                    mileageRateCentsPerMile = mileageRateCentsPerMile.coerceIn(1, 300),
                ),
            )
            syncWidgetSnapshot()
        }
    }

    fun recordQuarterPayment(quarter: Int, paidCents: Long) {
        val year = uiState.value.activeTaxYear
        viewModelScope.launch {
            deps.ledgerRepo.upsertPayment(
                QuarterPaymentRecord(
                    taxYear = year,
                    quarter = quarter.coerceIn(1, 4),
                    paidCents = paidCents.coerceAtLeast(0L),
                    paidEpochDays = LocalDate.now().toEpochDay(),
                ),
            )
            syncWidgetSnapshot()
        }
    }

    fun toggleDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            deps.ledgerRepo.setUseDynamicColor(enabled)
        }
    }

    fun toggleDebugProPreview(enabled: Boolean) {
        viewModelScope.launch {
            deps.ledgerRepo.setDebugProPreview(enabled)
        }
    }

    fun launchPurchase(activity: Activity, plan: BillingPlanId) {
        deps.entitlementRepo.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        viewModelScope.launch {
            deps.entitlementRepo.restorePurchases()
        }
    }

    fun clearAiSuggestion() {
        aiState.update { it.copy(lastResult = null) }
    }

    fun classifyReceipt(rawText: String, imageUri: Uri? = null) {
        if (!uiState.value.entitlement.isPro) {
            setPaywallVisible(true)
            return
        }
        viewModelScope.launch {
            aiState.update { it.copy(isClassifying = true) }
            val bitmap = imageUri?.let { decodeBitmapSafely(it) }
            val result = deps.classifier.classifyReceipt(rawText, bitmap)
            aiState.update { it.copy(isClassifying = false, lastResult = result) }
        }
    }

    fun exportScheduleCCsv() {
        val state = uiState.value
        viewModelScope.launch {
            val csv = ExportFormatter.buildScheduleCCsv(
                summary = state.summary,
                incomeEntries = state.yearIncomes,
                deductionEntries = state.yearDeductions,
            )
            val file = PdfTaxPacketGenerator.writeExportFile(
                context = getApplication(),
                fileName = "QuarterSet_ScheduleC_FY${state.activeTaxYear}.csv",
                content = csv,
            )
            mutableEvents.emit(UiEvent.ShareExportFile(file, "text/csv", "Schedule C CSV"))
        }
    }

    fun exportMileageCsv() {
        val state = uiState.value
        viewModelScope.launch {
            val csv = ExportFormatter.buildMileageCsv(
                taxYear = state.activeTaxYear,
                rateCentsPerMile = state.config.mileageRateCentsPerMile,
                trips = state.yearTrips,
            )
            val file = PdfTaxPacketGenerator.writeExportFile(
                context = getApplication(),
                fileName = "QuarterSet_Mileage_FY${state.activeTaxYear}.csv",
                content = csv,
            )
            mutableEvents.emit(UiEvent.ShareExportFile(file, "text/csv", "Mileage Log CSV"))
        }
    }

    fun exportCpaPdfPacket() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            setPaywallVisible(true)
            return
        }
        viewModelScope.launch {
            val file = PdfTaxPacketGenerator.generateCpaPdfPacket(
                context = getApplication(),
                summary = state.summary,
                incomes = state.yearIncomes,
                deductions = state.yearDeductions,
            )
            mutableEvents.emit(UiEvent.ShareExportFile(file, "application/pdf", "CPA Tax Packet PDF"))
        }
    }

    fun exportJsonBackup() {
        viewModelScope.launch {
            val payload = deps.ledgerRepo.exportBackupPayload()
            val json = ExportFormatter.encodeBackupJson(payload)
            val file = PdfTaxPacketGenerator.writeExportFile(
                context = getApplication(),
                fileName = "QuarterSet_Backup.json",
                content = json,
            )
            mutableEvents.emit(UiEvent.ShareExportFile(file, "application/json", "QuarterSet JSON Backup"))
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            val bytesResult = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                        val raw = stream.readBytes()
                        require(raw.size <= ExportFormatter.MAX_IMPORT_BYTES) {
                            "Backup file exceeds 2 MB limit"
                        }
                        raw
                    } ?: error("Unable to open backup file")
                }
            }
            val parsed = bytesResult.mapCatching { ExportFormatter.decodeBackupJson(it).getOrThrow() }
            parsed.onSuccess { payload ->
                deps.ledgerRepo.importBackupPayload(payload)
                syncWidgetSnapshot()
                mutableEvents.emit(UiEvent.ShowMessage("Imported backup (${payload.incomeEntries.size} income)"))
            }.onFailure { err ->
                mutableEvents.emit(UiEvent.ShowMessage(err.message ?: "Import failed"))
            }
        }
    }

    fun signInCloud(activity: Activity) {
        if (!uiState.value.entitlement.isPro) {
            setPaywallVisible(true)
            return
        }
        viewModelScope.launch {
            deps.cloudSyncRepo.signInWithGoogle(activity)
                .onSuccess { email -> mutableEvents.emit(UiEvent.ShowMessage("Signed in as $email")) }
                .onFailure { err -> mutableEvents.emit(UiEvent.ShowMessage(err.message ?: "Sign-in unavailable")) }
        }
    }

    fun signOutCloud() {
        viewModelScope.launch {
            deps.cloudSyncRepo.signOut()
            mutableEvents.emit(UiEvent.ShowMessage("Signed out of cloud sync"))
        }
    }

    fun syncCloudNow() {
        if (!uiState.value.entitlement.isPro) {
            setPaywallVisible(true)
            return
        }
        viewModelScope.launch {
            deps.cloudSyncRepo.syncNow()
                .onSuccess { count -> mutableEvents.emit(UiEvent.ShowMessage("Synced $count records")) }
                .onFailure { err -> mutableEvents.emit(UiEvent.ShowMessage(err.message ?: "Sync failed")) }
        }
    }

    fun loadSampleQuarterData() {
        val year = uiState.value.activeTaxYear
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            deps.ledgerRepo.saveConfig(
                TaxYearConfig(
                    taxYear = year,
                    filingStatus = FilingStatus.SINGLE,
                    stateTaxRatePercent = 5.0,
                    priorYearTotalTaxCents = 1_420_000L,
                    priorYearAgiCents = 8_500_000L,
                    homeTotalSqFt = 1400,
                    officeSqFt = 210,
                    useSimplifiedHomeOffice = true,
                    actualHomeExpensesAnnualCents = 2_640_000L,
                    mileageRateCentsPerMile = 70,
                ),
            )
            deps.ledgerRepo.upsertIncome(
                IncomeEntry(
                    id = "sample-inc-1",
                    taxYear = year,
                    quarter = 1,
                    clientName = "Northstar Advisory",
                    amountCents = 1_450_000L,
                    category = IncomeCategory.NEC_1099,
                    receivedDateEpochDays = today - 45,
                ),
            )
            deps.ledgerRepo.upsertIncome(
                IncomeEntry(
                    id = "sample-inc-2",
                    taxYear = year,
                    quarter = 2,
                    clientName = "Atlas Design Co",
                    amountCents = 1_820_000L,
                    category = IncomeCategory.DIRECT_INVOICE,
                    receivedDateEpochDays = today - 12,
                ),
            )
            deps.ledgerRepo.upsertDeduction(
                DeductionEntry(
                    id = "sample-ded-1",
                    taxYear = year,
                    quarter = 1,
                    vendorName = "Adobe Creative Cloud",
                    amountCents = 71_988L,
                    scheduleCCategory = ScheduleCCategory.LINE_27A_SOFTWARE_SUBS,
                    deductibleRatioPercent = 100,
                    dateEpochDays = today - 38,
                    notes = "Annual studio license",
                ),
            )
            deps.ledgerRepo.upsertDeduction(
                DeductionEntry(
                    id = "sample-ded-2",
                    taxYear = year,
                    quarter = 2,
                    vendorName = "Blue Bottle Client Lunch",
                    amountCents = 12_400L,
                    scheduleCCategory = ScheduleCCategory.LINE_24B_MEALS_50PCT,
                    deductibleRatioPercent = 50,
                    dateEpochDays = today - 8,
                    notes = "Q2 project scoping",
                ),
            )
            deps.ledgerRepo.upsertMileageTrip(
                MileageTrip(
                    id = "sample-trip-1",
                    taxYear = year,
                    quarter = 2,
                    purpose = "Client Site Audit",
                    odometerStartTenths = 42_100L,
                    odometerEndTenths = 42_485L,
                    milesTenths = 770L,
                    dateEpochDays = today - 5,
                    isRoundTrip = true,
                ),
            )
            syncWidgetSnapshot(lastOdometer = 42_485L)
        }
    }

    private suspend fun syncWidgetSnapshot(lastOdometer: Long? = null) {
        val state = uiState.value
        val deadline = state.summary.nextDeadline
        val dueLabel = "Q${deadline.quarter} Due ${deadline.dueMonth}/${deadline.dueDay}"
        val nextQuarterBalance = state.summary.quarters
            .firstOrNull { it.quarter == deadline.quarter }
            ?.remainingSetAsideCents
            ?: state.summary.remainingAnnualBalanceCents
        val odo = lastOdometer ?: state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_150L
        deps.ledgerRepo.updateWidgetSummary(dueLabel, nextQuarterBalance, odo)
    }

    private suspend fun decodeBitmapSafely(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = getApplication<Application>().contentResolver
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val src = ImageDecoder.createSource(resolver, uri)
                ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                    val maxDim = 1024
                    val w = info.size.width
                    val h = info.size.height
                    if (w > maxDim || h > maxDim) {
                        val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
                        decoder.setTargetSize((w * scale).toInt(), (h * scale).toInt())
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(resolver, uri)
            }
        }.getOrNull()
    }

    private data class NavControls(
        val destination: WorkbenchDestination = WorkbenchDestination.PIPELINE,
        val quarterFilter: QuarterFilter = QuarterFilter.ALL,
        val ledgerTypeFilter: LedgerTypeFilter = LedgerTypeFilter.ALL,
        val showPaywall: Boolean = false,
        val showSettings: Boolean = false,
    )

    private data class AiProgress(
        val isClassifying: Boolean = false,
        val lastResult: ClassifiedReceiptResult? = null,
    )

    private data class LedgerDataSlice(
        val prefs: UserPrefsSnapshot,
        val configs: List<TaxYearConfig>,
        val incomes: List<IncomeEntry>,
        val deductions: List<DeductionEntry>,
        val trips: List<MileageTrip>,
    )

    companion object {
        fun createDefaultDependencies(application: Application): QuarterSetDependencies {
            val db = QuarterSetDatabase.getInstance(application)
            val prefsRepo = UserPreferencesRepository(application)
            val ledgerRepo = QuarterSetRepository(db, prefsRepo)
            return QuarterSetDependencies(
                ledgerRepo = ledgerRepo,
                entitlementRepo = EntitlementRepository(application, prefsRepo),
                classifier = ReceiptTaxClassifier(application),
                cloudSyncRepo = CloudSyncRepository(application, ledgerRepo, prefsRepo),
            )
        }
    }
}
