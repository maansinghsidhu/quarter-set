package com.northfield.quarterset.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.QuarterFilter
import com.northfield.quarterset.ui.screens.DeductionInspectorSheet
import com.northfield.quarterset.ui.screens.ExportAnalyticsScreen
import com.northfield.quarterset.ui.screens.IncomeEditorSheet
import com.northfield.quarterset.ui.screens.LedgerScreen
import com.northfield.quarterset.ui.screens.MarkPaidDialog
import com.northfield.quarterset.ui.screens.MileageTripSheet
import com.northfield.quarterset.ui.screens.OfficeMileageScreen
import com.northfield.quarterset.ui.screens.PipelineScreen
import com.northfield.quarterset.ui.screens.ProPaywallSheet
import com.northfield.quarterset.ui.screens.ProPillBadge
import com.northfield.quarterset.ui.screens.SettingsSheet

private class ModalSelectionState(
    val editingIncomeId: androidx.compose.runtime.MutableState<String?>,
    val showIncomeSheet: androidx.compose.runtime.MutableState<Boolean>,
    val inspectingDeductionId: androidx.compose.runtime.MutableState<String?>,
    val showDeductionSheet: androidx.compose.runtime.MutableState<Boolean>,
    val showTripSheet: androidx.compose.runtime.MutableState<Boolean>,
    val markPaidQuarter: androidx.compose.runtime.MutableState<Int?>,
) {
    fun openIncome(id: String?) {
        editingIncomeId.value = id
        showIncomeSheet.value = true
    }

    fun closeIncome() {
        editingIncomeId.value = null
        showIncomeSheet.value = false
    }

    fun openDeduction(id: String?) {
        inspectingDeductionId.value = id
        showDeductionSheet.value = true
    }

    fun closeDeduction() {
        inspectingDeductionId.value = null
        showDeductionSheet.value = false
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun QuarterSetWorkbenchRoot(
    state: QuarterSetUiState,
    viewModel: QuarterSetViewModel,
    initialQuickTrip: Boolean,
    initialQuickIncome: Boolean,
    onShareFile: (Uri, String, String) -> Unit = { _, _, _ -> },
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val editingIncomeId = rememberSaveable { mutableStateOf<String?>(null) }
    val showIncomeSheet = rememberSaveable { mutableStateOf(initialQuickIncome) }
    val inspectingDeductionId = rememberSaveable { mutableStateOf<String?>(null) }
    val showDeductionSheet = rememberSaveable { mutableStateOf(false) }
    val showTripSheet = rememberSaveable { mutableStateOf(initialQuickTrip) }
    val markPaidQuarter = rememberSaveable { mutableStateOf<Int?>(null) }

    val modalState = ModalSelectionState(
        editingIncomeId = editingIncomeId,
        showIncomeSheet = showIncomeSheet,
        inspectingDeductionId = inspectingDeductionId,
        showDeductionSheet = showDeductionSheet,
        showTripSheet = showTripSheet,
        markPaidQuarter = markPaidQuarter,
    )

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.onAction(WorkbenchAction.ImportJsonBackup(uri))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.ShareExportFile -> {
                    val uri = runCatching {
                        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", event.file)
                    }.getOrNull()
                    if (uri != null) onShareFile(uri, event.mimeType, event.title)
                    snackbarHostState.showSnackbar("Prepared ${event.file.name}")
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            WorkbenchTopBar(
                state = state,
                onSelectTaxYear = { viewModel.onAction(WorkbenchAction.SetTaxYear(it)) },
                onSelectQuarter = { viewModel.onAction(WorkbenchAction.SelectQuarter(it)) },
                onOpenPaywall = { viewModel.onAction(WorkbenchAction.SetPaywallVisible(true)) },
                onOpenSettings = { viewModel.onAction(WorkbenchAction.SetSettingsVisible(true)) },
            )
        },
        bottomBar = {
            WorkbenchBottomNav(
                current = state.destination,
                onSelect = { viewModel.onAction(WorkbenchAction.SelectDestination(it)) },
            )
        },
    ) { innerPadding ->
        WorkbenchMainContent(
            state = state,
            modalState = modalState,
            onAction = viewModel::onAction,
            onTriggerJsonImport = { jsonImportLauncher.launch(arrayOf("application/json")) },
            modifier = Modifier.padding(innerPadding),
        )
    }

    WorkbenchModalHost(
        state = state,
        modalState = modalState,
        viewModel = viewModel,
        activity = context as? Activity,
    )
}

@Composable
private fun WorkbenchMainContent(
    state: QuarterSetUiState,
    modalState: ModalSelectionState,
    onAction: (WorkbenchAction) -> Unit,
    onTriggerJsonImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state.destination) {
            WorkbenchDestination.PIPELINE -> PipelineScreen(
                state = state,
                onSelectQuarter = { onAction(WorkbenchAction.SelectQuarter(it)) },
                onOpenAddIncome = { modalState.openIncome(null) },
                onOpenAddDeduction = { modalState.openDeduction(null) },
                onOpenLogTrip = { modalState.showTripSheet.value = true },
                onOpenMarkPaid = { q -> modalState.markPaidQuarter.value = q },
                onLoadSample = { onAction(WorkbenchAction.LoadSampleData) },
            )

            WorkbenchDestination.LEDGER -> LedgerScreen(
                state = state,
                onSelectTypeFilter = { onAction(WorkbenchAction.SelectLedgerFilter(it)) },
                onOpenNewIncome = { modalState.openIncome(null) },
                onEditIncome = { entry -> modalState.openIncome(entry.id) },
                onOpenNewDeduction = { modalState.openDeduction(null) },
                onInspectDeduction = { entry -> modalState.openDeduction(entry.id) },
            )

            WorkbenchDestination.OFFICE_MILES -> OfficeMileageScreen(
                state = state,
                onUpdateHomeOffice = { tot, off, simp, act ->
                    onAction(WorkbenchAction.UpdateHomeOffice(tot, off, simp, act))
                },
                onOpenLogTripSheet = { modalState.showTripSheet.value = true },
                onQuickPresetTrip = { purpose, milesTenths, roundTrip ->
                    val start = state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_100L
                    val q = state.quarterFilter.quarterNumber ?: state.summary.nextDeadline.quarter
                    onAction(WorkbenchAction.LogTrip(purpose, start, start + milesTenths, q, roundTrip))
                },
                onDeleteTrip = { onAction(WorkbenchAction.DeleteTrip(it)) },
            )

            WorkbenchDestination.CPA_PACKET -> ExportAnalyticsScreen(
                state = state,
                onExportScheduleCCsv = { onAction(WorkbenchAction.ExportScheduleCCsv) },
                onExportMileageCsv = { onAction(WorkbenchAction.ExportMileageCsv) },
                onExportCpaPdf = { onAction(WorkbenchAction.ExportCpaPdf) },
                onExportJsonBackup = { onAction(WorkbenchAction.ExportJsonBackup) },
                onTriggerJsonImport = onTriggerJsonImport,
                onOpenPaywall = { onAction(WorkbenchAction.SetPaywallVisible(true)) },
                onSyncCloudNow = { onAction(WorkbenchAction.SyncCloudNow) },
            )
        }
    }
}

@Composable
private fun WorkbenchModalHost(
    state: QuarterSetUiState,
    modalState: ModalSelectionState,
    viewModel: QuarterSetViewModel,
    activity: Activity?,
) {
    val defaultQuarter = state.quarterFilter.quarterNumber ?: state.summary.nextDeadline.quarter

    if (modalState.showIncomeSheet.value) {
        val editing = modalState.editingIncomeId.value?.let { id ->
            state.yearIncomes.firstOrNull { it.id == id }
        }
        IncomeEditorSheet(
            existing = editing,
            defaultQuarter = defaultQuarter,
            onDismiss = { modalState.closeIncome() },
            onAction = viewModel::onAction,
        )
    }

    if (modalState.showDeductionSheet.value) {
        val inspecting = modalState.inspectingDeductionId.value?.let { id ->
            state.yearDeductions.firstOrNull { it.id == id }
        }
        DeductionInspectorSheet(
            existing = inspecting,
            defaultQuarter = defaultQuarter,
            isPro = state.entitlement.isPro,
            isAiClassifying = state.isAiClassifying,
            aiSuggestion = state.lastAiSuggestion,
            onAction = viewModel::onAction,
            onDismiss = { modalState.closeDeduction() },
        )
    }

    if (modalState.showTripSheet.value) {
        MileageTripSheet(
            defaultQuarter = defaultQuarter,
            suggestedStartTenths = state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_150L,
            rateCentsPerMile = state.config.mileageRateCentsPerMile,
            onDismiss = { modalState.showTripSheet.value = false },
            onAction = viewModel::onAction,
        )
    }

    if (state.showPaywallSheet) {
        ProPaywallSheet(
            state = state,
            onDismiss = { viewModel.onAction(WorkbenchAction.SetPaywallVisible(false)) },
            onSelectPlan = { plan -> if (activity != null) viewModel.launchPurchase(activity, plan) },
            onRestorePurchases = { viewModel.onAction(WorkbenchAction.RestorePurchases) },
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            state = state,
            onDismiss = { viewModel.onAction(WorkbenchAction.SetSettingsVisible(false)) },
            onAction = viewModel::onAction,
            onSignInCloud = { if (activity != null) viewModel.signInCloud(activity) },
        )
    }

    modalState.markPaidQuarter.value?.let { q ->
        val suggested = state.summary.quarters.firstOrNull { it.quarter == q }?.safeHarborInstallmentCents ?: 0L
        MarkPaidDialog(
            quarter = q,
            suggestedCents = suggested,
            onDismiss = { modalState.markPaidQuarter.value = null },
            onConfirm = { quarter, cents -> viewModel.onAction(WorkbenchAction.RecordPayment(quarter, cents)) },
        )
    }
}

@Composable
private fun WorkbenchTopBar(
    state: QuarterSetUiState,
    onSelectTaxYear: (Int) -> Unit,
    onSelectQuarter: (QuarterFilter) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = true,
                        onClick = { onSelectTaxYear(if (state.activeTaxYear == 2025) 2026 else 2025) },
                        label = { Text("FY ${state.activeTaxYear}", maxLines = 1) },
                        modifier = Modifier.testTag("chip_tax_year"),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenPaywall, modifier = Modifier.testTag("btn_open_paywall")) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = stringResource(R.string.cd_pro_upgrade),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    ProPillBadge(isPro = state.entitlement.isPro)
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("btn_open_settings")) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                        )
                    }
                }
            }
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth().testTag("segmented_quarter_bar"),
            ) {
                QuarterFilter.entries.forEachIndexed { idx, filter ->
                    SegmentedButton(
                        selected = state.quarterFilter == filter,
                        onClick = { onSelectQuarter(filter) },
                        shape = SegmentedButtonDefaults.itemShape(idx, QuarterFilter.entries.size),
                        icon = {},
                        modifier = Modifier.testTag("seg_q_${filter.name.lowercase()}"),
                    ) {
                        Text(filter.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
    HorizontalDivider()
}

@Composable
private fun WorkbenchBottomNav(
    current: WorkbenchDestination,
    onSelect: (WorkbenchDestination) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
        NavigationBarItem(
            selected = current == WorkbenchDestination.PIPELINE,
            onClick = { onSelect(WorkbenchDestination.PIPELINE) },
            icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_pipeline)) },
            modifier = Modifier.testTag("nav_pipeline"),
        )
        NavigationBarItem(
            selected = current == WorkbenchDestination.LEDGER,
            onClick = { onSelect(WorkbenchDestination.LEDGER) },
            icon = { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_ledger)) },
            modifier = Modifier.testTag("nav_ledger"),
        )
        NavigationBarItem(
            selected = current == WorkbenchDestination.OFFICE_MILES,
            onClick = { onSelect(WorkbenchDestination.OFFICE_MILES) },
            icon = { Icon(Icons.Outlined.DirectionsCar, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_office_miles)) },
            modifier = Modifier.testTag("nav_office_miles"),
        )
        NavigationBarItem(
            selected = current == WorkbenchDestination.CPA_PACKET,
            onClick = { onSelect(WorkbenchDestination.CPA_PACKET) },
            icon = { Icon(Icons.Outlined.Description, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_cpa_packet)) },
            modifier = Modifier.testTag("nav_cpa_packet"),
        )
    }
}
