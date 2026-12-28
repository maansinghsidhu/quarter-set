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
import com.northfield.quarterset.data.LedgerMutation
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
import com.northfield.quarterset.domain.TaxLedgerInputs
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

sealed interface WorkbenchAction {
    data class SelectDestination(val destination: WorkbenchDestination) : WorkbenchAction
    data class SelectQuarter(val filter: QuarterFilter) : WorkbenchAction
    data class SelectLedgerFilter(val filter: LedgerTypeFilter) : WorkbenchAction
    data class SetTaxYear(val year: Int) : WorkbenchAction
    data class SetPaywallVisible(val visible: Boolean) : WorkbenchAction
    data class SetSettingsVisible(val visible: Boolean) : WorkbenchAction
    data class SaveIncome(
        val existingId: String?,
        val clientName: String,
        val amountCents: Long,
        val quarter: Int,
        val category: IncomeCategory,
        val notes: String,
    ) : WorkbenchAction
    data class DeleteIncome(val id: String) : WorkbenchAction
    data class SaveDeduction(
        val existingId: String?,
        val vendorName: String,
        val amountCents: Long,
        val quarter: Int,
        val category: ScheduleCCategory,
        val deductibleRatioPercent: Int,
        val notes: String,
        val aiClassified: Boolean,
    ) : WorkbenchAction
    data class DeleteDeduction(val id: String) : WorkbenchAction
    data class LogTrip(
        val purpose: String,
        val startTenths: Long,
        val endTenths: Long,
        val quarter: Int,
        val isRoundTrip: Boolean,
    ) : WorkbenchAction
    data class DeleteTrip(val id: String) : WorkbenchAction
    data class UpdateHomeOffice(
        val homeTotalSqFt: Int,
        val officeSqFt: Int,
        val useSimplified: Boolean,
        val actualAnnualExpensesCents: Long,
    ) : WorkbenchAction
    data class UpdateTaxSettings(
        val filingStatus: FilingStatus,
        val stateTaxRatePercent: Double,
        val priorYearTotalTaxCents: Long,
        val priorYearAgiCents: Long,
        val mileageRateCentsPerMile: Int,
    ) : WorkbenchAction
    data class RecordPayment(val quarter: Int, val paidCents: Long) : WorkbenchAction
    data class ToggleDynamicColor(val enabled: Boolean) : WorkbenchAction
    data class ToggleDebugPro(val enabled: Boolean) : WorkbenchAction
    data class ClassifyReceipt(val rawText: String, val imageUri: Uri?) : WorkbenchAction
    data object ClearAiSuggestion : WorkbenchAction
    data object RestorePurchases : WorkbenchAction
    data object ExportScheduleCCsv : WorkbenchAction
    data object ExportMileageCsv : WorkbenchAction
    data object ExportCpaPdf : WorkbenchAction
    data object ExportJsonBackup : WorkbenchAction
    data class ImportJsonBackup(val uri: Uri) : WorkbenchAction
    data object SignOutCloud : WorkbenchAction
    data object SyncCloudNow : WorkbenchAction
    data object LoadSampleData : WorkbenchAction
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
        TaxLedgerInputs(emptyList(), emptyList(), emptyList(), emptyList()),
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

    private val ledgerHandler = LedgerWriteHandler(deps) { uiState.value }
    private val toolingHandler = ExportAndAiHandler(
        app = application,
        deps = deps,
        hooks = HandlerHooks(
            onShowPaywall = { navState.update { it.copy(showSettings = false, showPaywall = true) } },
            onAiState = { updating -> aiState.update(updating) },
            onEmitEvent = { event -> mutableEvents.emit(event) },
            currentUiState = { uiState.value },
            syncWidgetSnapshot = { odo -> ledgerHandler.syncWidgetSnapshot(odo) },
        ),
    )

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
        WorkbenchStateBuilder.build(
            slice = slice,
            runtime = RuntimeStateSlice(payments, entitlement, cloud, nav, ai),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = QuarterSetUiState(),
    )

    fun onResume() {
        deps.entitlementRepo.connectAndRefresh()
        deps.cloudSyncRepo.refreshAuthSnapshot()
    }

    fun launchPurchase(activity: Activity, plan: BillingPlanId) {
        deps.entitlementRepo.launchPurchase(activity, plan)
    }

    fun signInCloud(activity: Activity) {
        if (!uiState.value.entitlement.isPro) {
            navState.update { it.copy(showSettings = false, showPaywall = true) }
            return
        }
        viewModelScope.launch {
            deps.cloudSyncRepo.signInWithGoogle(activity)
                .onSuccess { email -> mutableEvents.emit(UiEvent.ShowMessage("Signed in as $email")) }
                .onFailure { err -> mutableEvents.emit(UiEvent.ShowMessage(err.message ?: "Sign-in unavailable")) }
        }
    }

    fun onAction(action: WorkbenchAction) {
        when (action) {
            is WorkbenchAction.SelectDestination -> navState.update { it.copy(destination = action.destination) }
            is WorkbenchAction.SelectQuarter -> navState.update { it.copy(quarterFilter = action.filter) }
            is WorkbenchAction.SelectLedgerFilter -> navState.update { it.copy(ledgerTypeFilter = action.filter) }
            is WorkbenchAction.SetPaywallVisible ->
                navState.update { it.copy(showPaywall = action.visible, showSettings = false) }
            is WorkbenchAction.SetSettingsVisible ->
                navState.update { it.copy(showSettings = action.visible, showPaywall = false) }
            is WorkbenchAction.ClearAiSuggestion -> aiState.update { it.copy(lastResult = null) }
            else -> viewModelScope.launch {
                if (!ledgerHandler.handle(action)) {
                    toolingHandler.handle(action)
                }
            }
        }
    }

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

private data class RuntimeStateSlice(
    val payments: List<QuarterPaymentRecord>,
    val entitlement: EntitlementState,
    val cloud: CloudSyncState,
    val nav: NavControls,
    val ai: AiProgress,
)

private object WorkbenchStateBuilder {
    fun build(
        slice: LedgerDataSlice,
        runtime: RuntimeStateSlice,
    ): QuarterSetUiState {
        val year = slice.prefs.activeTaxYear
        val activeConfig = slice.configs.firstOrNull { it.taxYear == year } ?: TaxYearConfig(taxYear = year)
        val inputs = TaxLedgerInputs(slice.incomes, slice.deductions, slice.trips, runtime.payments)
        val summary = TaxEngine.calculate(activeConfig, inputs)
        val qNum = runtime.nav.quarterFilter.quarterNumber
        return QuarterSetUiState(
            isLoading = false,
            destination = runtime.nav.destination,
            activeTaxYear = year,
            quarterFilter = runtime.nav.quarterFilter,
            ledgerTypeFilter = runtime.nav.ledgerTypeFilter,
            config = activeConfig,
            summary = summary,
            yearIncomes = slice.incomes.filter { it.taxYear == year && (qNum == null || it.quarter == qNum) },
            yearDeductions = slice.deductions.filter { it.taxYear == year && (qNum == null || it.quarter == qNum) },
            yearTrips = slice.trips.filter { it.taxYear == year && (qNum == null || it.quarter == qNum) },
            yearPayments = runtime.payments.filter { it.taxYear == year },
            yearlyComparison = TaxEngine.computeYearlyComparison(slice.configs, inputs),
            entitlement = runtime.entitlement,
            cloudSync = runtime.cloud,
            useDynamicColor = slice.prefs.useDynamicColor,
            isAiClassifying = runtime.ai.isClassifying,
            lastAiSuggestion = runtime.ai.lastResult,
            showPaywallSheet = runtime.nav.showPaywall,
            showSettingsSheet = runtime.nav.showSettings,
        )
    }
}

private class LedgerWriteHandler(
    private val deps: QuarterSetDependencies,
    private val currentUiState: () -> QuarterSetUiState,
) {
    suspend fun handle(action: WorkbenchAction): Boolean {
        when (action) {
            is WorkbenchAction.SetTaxYear -> deps.ledgerRepo.apply(LedgerMutation.SetTaxYear(action.year))
            is WorkbenchAction.ToggleDynamicColor ->
                deps.ledgerRepo.apply(LedgerMutation.SetDynamicColor(action.enabled))
            is WorkbenchAction.ToggleDebugPro -> deps.ledgerRepo.apply(LedgerMutation.SetDebugPro(action.enabled))
            is WorkbenchAction.SaveIncome -> saveIncome(action)
            is WorkbenchAction.DeleteIncome -> {
                deps.ledgerRepo.apply(LedgerMutation.DeleteIncome(action.id))
                syncWidgetSnapshot()
            }
            is WorkbenchAction.SaveDeduction -> saveDeduction(action)
            is WorkbenchAction.DeleteDeduction -> {
                deps.ledgerRepo.apply(LedgerMutation.DeleteDeduction(action.id))
                syncWidgetSnapshot()
            }
            is WorkbenchAction.LogTrip -> saveTrip(action)
            is WorkbenchAction.DeleteTrip -> {
                deps.ledgerRepo.apply(LedgerMutation.DeleteTrip(action.id))
                syncWidgetSnapshot()
            }
            is WorkbenchAction.UpdateHomeOffice -> saveHomeOffice(action)
            is WorkbenchAction.UpdateTaxSettings -> saveTaxSettings(action)
            is WorkbenchAction.RecordPayment -> {
                val rec = QuarterPaymentRecord(
                    currentUiState().activeTaxYear,
                    action.quarter.coerceIn(1, 4),
                    action.paidCents.coerceAtLeast(0L),
                    LocalDate.now().toEpochDay(),
                )
                deps.ledgerRepo.apply(LedgerMutation.UpsertPayment(rec))
                syncWidgetSnapshot()
            }
            else -> return false
        }
        return true
    }

    suspend fun syncWidgetSnapshot(lastOdometer: Long? = null) {
        val state = currentUiState()
        val deadline = state.summary.nextDeadline
        val dueLabel = "Q${deadline.quarter} Due ${deadline.dueMonth}/${deadline.dueDay}"
        val nextQuarterBalance = state.summary.quarters
            .firstOrNull { it.quarter == deadline.quarter }
            ?.remainingSetAsideCents
            ?: state.summary.remainingAnnualBalanceCents
        val odo = lastOdometer ?: state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_150L
        deps.ledgerRepo.apply(LedgerMutation.UpdateWidget(dueLabel, nextQuarterBalance, odo))
    }

    private suspend fun saveIncome(action: WorkbenchAction.SaveIncome) {
        if (action.clientName.isBlank() || action.amountCents <= 0L) return
        val entry = IncomeEntry(
            id = action.existingId ?: UUID.randomUUID().toString(),
            taxYear = currentUiState().activeTaxYear,
            quarter = action.quarter.coerceIn(1, 4),
            clientName = action.clientName.trim(),
            amountCents = action.amountCents,
            category = action.category,
            receivedDateEpochDays = LocalDate.now().toEpochDay(),
            notes = action.notes.trim(),
        )
        deps.ledgerRepo.apply(LedgerMutation.UpsertIncome(entry))
        syncWidgetSnapshot()
    }

    private suspend fun saveDeduction(action: WorkbenchAction.SaveDeduction) {
        if (action.vendorName.isBlank() || action.amountCents <= 0L) return
        val entry = DeductionEntry(
            id = action.existingId ?: UUID.randomUUID().toString(),
            taxYear = currentUiState().activeTaxYear,
            quarter = action.quarter.coerceIn(1, 4),
            vendorName = action.vendorName.trim(),
            amountCents = action.amountCents,
            scheduleCCategory = action.category,
            deductibleRatioPercent = action.deductibleRatioPercent.coerceIn(1, 100),
            dateEpochDays = LocalDate.now().toEpochDay(),
            notes = action.notes.trim(),
            aiClassified = action.aiClassified,
        )
        deps.ledgerRepo.apply(LedgerMutation.UpsertDeduction(entry))
        syncWidgetSnapshot()
    }

    private suspend fun saveTrip(action: WorkbenchAction.LogTrip) {
        val delta = (action.endTenths - action.startTenths).coerceAtLeast(0L)
        if (action.purpose.isBlank() || delta <= 0L) return
        val trip = MileageTrip(
            id = UUID.randomUUID().toString(),
            taxYear = currentUiState().activeTaxYear,
            quarter = action.quarter.coerceIn(1, 4),
            purpose = action.purpose.trim(),
            odometerStartTenths = action.startTenths,
            odometerEndTenths = action.endTenths,
            milesTenths = if (action.isRoundTrip) delta * 2L else delta,
            dateEpochDays = LocalDate.now().toEpochDay(),
            isRoundTrip = action.isRoundTrip,
        )
        deps.ledgerRepo.apply(LedgerMutation.UpsertTrip(trip))
        syncWidgetSnapshot(lastOdometer = action.endTenths)
    }

    private suspend fun saveHomeOffice(action: WorkbenchAction.UpdateHomeOffice) {
        val total = action.homeTotalSqFt.coerceIn(100, 20_000)
        val office = action.officeSqFt.coerceIn(0, total)
        val updated = currentUiState().config.copy(
            homeTotalSqFt = total,
            officeSqFt = office,
            useSimplifiedHomeOffice = action.useSimplified,
            actualHomeExpensesAnnualCents = action.actualAnnualExpensesCents.coerceAtLeast(0L),
        )
        deps.ledgerRepo.apply(LedgerMutation.SaveConfig(updated))
        syncWidgetSnapshot()
    }

    private suspend fun saveTaxSettings(action: WorkbenchAction.UpdateTaxSettings) {
        val updated = currentUiState().config.copy(
            filingStatus = action.filingStatus,
            stateTaxRatePercent = action.stateTaxRatePercent.coerceIn(0.0, 20.0),
            priorYearTotalTaxCents = action.priorYearTotalTaxCents.coerceAtLeast(0L),
            priorYearAgiCents = action.priorYearAgiCents.coerceAtLeast(0L),
            mileageRateCentsPerMile = action.mileageRateCentsPerMile.coerceIn(1, 300),
        )
        deps.ledgerRepo.apply(LedgerMutation.SaveConfig(updated))
        syncWidgetSnapshot()
    }
}

private class HandlerHooks(
    val onShowPaywall: () -> Unit,
    val onAiState: ((AiProgress) -> AiProgress) -> Unit,
    val onEmitEvent: suspend (UiEvent) -> Unit,
    val currentUiState: () -> QuarterSetUiState,
    val syncWidgetSnapshot: suspend (Long?) -> Unit,
)

private class ExportAndAiHandler(
    private val app: Application,
    private val deps: QuarterSetDependencies,
    private val hooks: HandlerHooks,
) {
    suspend fun handle(action: WorkbenchAction) {
        when (action) {
            is WorkbenchAction.ClassifyReceipt -> classifyReceipt(action.rawText, action.imageUri)
            is WorkbenchAction.RestorePurchases -> deps.entitlementRepo.restorePurchases()
            is WorkbenchAction.ExportScheduleCCsv -> exportCsv(isMileage = false)
            is WorkbenchAction.ExportMileageCsv -> exportCsv(isMileage = true)
            is WorkbenchAction.ExportCpaPdf -> exportCpaPdf()
            is WorkbenchAction.ExportJsonBackup -> exportJsonBackup()
            is WorkbenchAction.ImportJsonBackup -> importJsonBackup(action.uri)
            is WorkbenchAction.SignOutCloud -> {
                deps.cloudSyncRepo.signOut()
                hooks.onEmitEvent(UiEvent.ShowMessage("Signed out of cloud sync"))
            }
            is WorkbenchAction.SyncCloudNow -> syncCloudNow()
            is WorkbenchAction.LoadSampleData -> loadSampleQuarterData()
            else -> Unit
        }
    }

    private suspend fun classifyReceipt(rawText: String, imageUri: Uri?) {
        if (!hooks.currentUiState().entitlement.isPro) {
            hooks.onShowPaywall()
            return
        }
        hooks.onAiState { it.copy(isClassifying = true) }
        val bitmap = imageUri?.let { decodeBitmapSafely(it) }
        val result = deps.classifier.classifyReceipt(rawText, bitmap)
        hooks.onAiState { it.copy(isClassifying = false, lastResult = result) }
    }

    private suspend fun exportCsv(isMileage: Boolean) {
        val state = hooks.currentUiState()
        val content = if (isMileage) {
            ExportFormatter.buildMileageCsv(state.activeTaxYear, state.config.mileageRateCentsPerMile, state.yearTrips)
        } else {
            ExportFormatter.buildScheduleCCsv(state.summary, state.yearIncomes, state.yearDeductions)
        }
        val name = if (isMileage) {
            "QuarterSet_Mileage_FY${state.activeTaxYear}.csv"
        } else {
            "QuarterSet_ScheduleC_FY${state.activeTaxYear}.csv"
        }
        val file = PdfTaxPacketGenerator.writeExportFile(app, name, content)
        hooks.onEmitEvent(UiEvent.ShareExportFile(file, "text/csv", name))
    }

    private suspend fun exportCpaPdf() {
        val state = hooks.currentUiState()
        if (!state.entitlement.isPro) {
            hooks.onShowPaywall()
            return
        }
        val file = PdfTaxPacketGenerator.generateCpaPdfPacket(
            app,
            state.summary,
            state.yearIncomes,
            state.yearDeductions,
        )
        hooks.onEmitEvent(UiEvent.ShareExportFile(file, "application/pdf", "CPA Tax Packet PDF"))
    }

    private suspend fun exportJsonBackup() {
        val json = ExportFormatter.encodeBackupJson(deps.ledgerRepo.exportBackupPayload())
        val file = PdfTaxPacketGenerator.writeExportFile(app, "QuarterSet_Backup.json", json)
        hooks.onEmitEvent(UiEvent.ShareExportFile(file, "application/json", "QuarterSet JSON Backup"))
    }

    private suspend fun importJsonBackup(uri: Uri) {
        val bytesResult = withContext(Dispatchers.IO) {
            runCatching {
                app.contentResolver.openInputStream(uri)?.use { stream ->
                    val raw = stream.readBytes()
                    require(raw.size <= ExportFormatter.MAX_IMPORT_BYTES) { "Backup file exceeds 2 MB limit" }
                    raw
                } ?: error("Unable to open backup file")
            }
        }
        bytesResult.mapCatching { ExportFormatter.decodeBackupJson(it).getOrThrow() }
            .onSuccess { payload ->
                deps.ledgerRepo.importBackupPayload(payload)
                hooks.syncWidgetSnapshot(null)
                hooks.onEmitEvent(UiEvent.ShowMessage("Imported backup (${payload.incomeEntries.size} income)"))
            }
            .onFailure { err ->
                hooks.onEmitEvent(UiEvent.ShowMessage(err.message ?: "Import failed"))
            }
    }

    private suspend fun syncCloudNow() {
        if (!hooks.currentUiState().entitlement.isPro) {
            hooks.onShowPaywall()
            return
        }
        deps.cloudSyncRepo.syncNow()
            .onSuccess { count -> hooks.onEmitEvent(UiEvent.ShowMessage("Synced $count records")) }
            .onFailure { err -> hooks.onEmitEvent(UiEvent.ShowMessage(err.message ?: "Sync failed")) }
    }

    private suspend fun loadSampleQuarterData() {
        val year = hooks.currentUiState().activeTaxYear
        val today = LocalDate.now().toEpochDay()
        deps.ledgerRepo.apply(
            LedgerMutation.SaveConfig(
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
            ),
        )
        deps.ledgerRepo.apply(
            LedgerMutation.UpsertIncome(
                IncomeEntry(
                    id = "sample-inc-1",
                    taxYear = year,
                    quarter = 1,
                    clientName = "Northstar Advisory",
                    amountCents = 1_450_000L,
                    category = IncomeCategory.NEC_1099,
                    receivedDateEpochDays = today - 45,
                ),
            ),
        )
        deps.ledgerRepo.apply(
            LedgerMutation.UpsertIncome(
                IncomeEntry(
                    id = "sample-inc-2",
                    taxYear = year,
                    quarter = 2,
                    clientName = "Atlas Design Co",
                    amountCents = 1_820_000L,
                    category = IncomeCategory.DIRECT_INVOICE,
                    receivedDateEpochDays = today - 12,
                ),
            ),
        )
        deps.ledgerRepo.apply(
            LedgerMutation.UpsertDeduction(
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
            ),
        )
        deps.ledgerRepo.apply(
            LedgerMutation.UpsertDeduction(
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
            ),
        )
        deps.ledgerRepo.apply(
            LedgerMutation.UpsertTrip(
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
            ),
        )
        hooks.syncWidgetSnapshot(42_485L)
    }

    private suspend fun decodeBitmapSafely(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = app.contentResolver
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
}
