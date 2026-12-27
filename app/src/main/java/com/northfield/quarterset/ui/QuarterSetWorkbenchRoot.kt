package com.northfield.quarterset.ui

import android.app.Activity
import android.content.Intent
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
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ReceiptLong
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.IncomeEntry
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
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    var editingIncome by remember { mutableStateOf<IncomeEntry?>(null) }
    var showIncomeSheet by remember { mutableStateOf(initialQuickIncome) }
    var inspectingDeduction by remember { mutableStateOf<DeductionEntry?>(null) }
    var showDeductionSheet by remember { mutableStateOf(false) }
    var showTripSheet by remember { mutableStateOf(initialQuickTrip) }
    var markPaidQuarter by remember { mutableStateOf<Int?>(null) }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonBackup(uri)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                is UiEvent.ShareExportFile -> {
                    val uri = runCatching {
                        FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.fileprovider",
                            event.file,
                        )
                    }.getOrNull()
                    if (uri != null) {
                        onShareFile(uri, event.mimeType, event.title)
                    }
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
                onSelectTaxYear = viewModel::setTaxYear,
                onSelectQuarter = viewModel::selectQuarter,
                onOpenPaywall = { viewModel.setPaywallVisible(true) },
                onOpenSettings = { viewModel.setSettingsVisible(true) },
            )
        },
        bottomBar = {
            WorkbenchBottomNav(
                current = state.destination,
                onSelect = viewModel::selectDestination,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (state.destination) {
                WorkbenchDestination.PIPELINE -> PipelineScreen(
                    state = state,
                    onSelectQuarter = viewModel::selectQuarter,
                    onOpenAddIncome = {
                        editingIncome = null
                        showIncomeSheet = true
                    },
                    onOpenAddDeduction = {
                        inspectingDeduction = null
                        showDeductionSheet = true
                    },
                    onOpenLogTrip = { showTripSheet = true },
                    onOpenMarkPaid = { q -> markPaidQuarter = q },
                    onLoadSample = viewModel::loadSampleQuarterData,
                )

                WorkbenchDestination.LEDGER -> LedgerScreen(
                    state = state,
                    onSelectTypeFilter = viewModel::selectLedgerTypeFilter,
                    onOpenNewIncome = {
                        editingIncome = null
                        showIncomeSheet = true
                    },
                    onEditIncome = { entry ->
                        editingIncome = entry
                        showIncomeSheet = true
                    },
                    onOpenNewDeduction = {
                        inspectingDeduction = null
                        showDeductionSheet = true
                    },
                    onInspectDeduction = { entry ->
                        inspectingDeduction = entry
                        showDeductionSheet = true
                    },
                )

                WorkbenchDestination.OFFICE_MILES -> OfficeMileageScreen(
                    state = state,
                    onUpdateHomeOffice = viewModel::updateHomeOffice,
                    onOpenLogTripSheet = { showTripSheet = true },
                    onQuickPresetTrip = { purpose, milesTenths, roundTrip ->
                        val start = state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_100L
                        val q = state.quarterFilter.quarterNumber ?: state.summary.nextDeadline.quarter
                        viewModel.logOdometerTrip(purpose, start, start + milesTenths, q, roundTrip)
                    },
                    onDeleteTrip = viewModel::deleteMileageTrip,
                )

                WorkbenchDestination.CPA_PACKET -> ExportAnalyticsScreen(
                    state = state,
                    onExportScheduleCCsv = viewModel::exportScheduleCCsv,
                    onExportMileageCsv = viewModel::exportMileageCsv,
                    onExportCpaPdf = viewModel::exportCpaPdfPacket,
                    onExportJsonBackup = viewModel::exportJsonBackup,
                    onTriggerJsonImport = { jsonImportLauncher.launch(arrayOf("application/json")) },
                    onOpenPaywall = { viewModel.setPaywallVisible(true) },
                    onSyncCloudNow = viewModel::syncCloudNow,
                )
            }
        }
    }

    val defaultQuarter = state.quarterFilter.quarterNumber ?: state.summary.nextDeadline.quarter

    if (showIncomeSheet) {
        IncomeEditorSheet(
            existing = editingIncome,
            defaultQuarter = defaultQuarter,
            onDismiss = { showIncomeSheet = false },
            onSave = viewModel::addOrUpdateIncome,
            onDelete = viewModel::deleteIncome,
        )
    }

    if (showDeductionSheet) {
        DeductionInspectorSheet(
            existing = inspectingDeduction,
            defaultQuarter = defaultQuarter,
            isPro = state.entitlement.isPro,
            isAiClassifying = state.isAiClassifying,
            aiSuggestion = state.lastAiSuggestion,
            onClassifyReceipt = viewModel::classifyReceipt,
            onClearAiSuggestion = viewModel::clearAiSuggestion,
            onOpenPaywall = { viewModel.setPaywallVisible(true) },
            onDismiss = { showDeductionSheet = false },
            onSave = viewModel::addOrUpdateDeduction,
            onDelete = viewModel::deleteDeduction,
        )
    }

    if (showTripSheet) {
        MileageTripSheet(
            defaultQuarter = defaultQuarter,
            suggestedStartTenths = state.yearTrips.firstOrNull()?.odometerEndTenths ?: 42_150L,
            rateCentsPerMile = state.config.mileageRateCentsPerMile,
            onDismiss = { showTripSheet = false },
            onSave = viewModel::logOdometerTrip,
        )
    }

    if (state.showPaywallSheet) {
        ProPaywallSheet(
            state = state,
            onDismiss = { viewModel.setPaywallVisible(false) },
            onSelectPlan = { plan ->
                if (activity != null) {
                    viewModel.launchPurchase(activity, plan)
                }
            },
            onRestorePurchases = viewModel::restorePurchases,
        )
    }

    if (state.showSettingsSheet) {
        SettingsSheet(
            state = state,
            onDismiss = { viewModel.setSettingsVisible(false) },
            onSaveTaxSettings = viewModel::updateTaxSettings,
            onToggleDynamicColor = viewModel::toggleDynamicColor,
            onToggleDebugPro = viewModel::toggleDebugProPreview,
            onSignInCloud = {
                if (activity != null) {
                    viewModel.signInCloud(activity)
                }
            },
            onSignOutCloud = viewModel::signOutCloud,
            onSyncCloudNow = viewModel::syncCloudNow,
        )
    }

    markPaidQuarter?.let { q ->
        val suggested = state.summary.quarters
            .firstOrNull { it.quarter == q }
            ?.safeHarborInstallmentCents ?: 0L
        MarkPaidDialog(
            quarter = q,
            suggestedCents = suggested,
            onDismiss = { markPaidQuarter = null },
            onConfirm = viewModel::recordQuarterPayment,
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    FilterChip(
                        selected = true,
                        onClick = { onSelectTaxYear(if (state.activeTaxYear == 2025) 2026 else 2025) },
                        label = { Text("FY ${state.activeTaxYear}") },
                        modifier = Modifier.testTag("chip_tax_year"),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenPaywall,
                        modifier = Modifier.testTag("btn_open_paywall"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WorkspacePremium,
                            contentDescription = stringResource(R.string.cd_pro_upgrade),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    ProPillBadge(isPro = state.entitlement.isPro)
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_open_settings),
                        )
                    }
                }
            }
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("segmented_quarter_bar"),
            ) {
                QuarterFilter.entries.forEachIndexed { idx, filter ->
                    SegmentedButton(
                        selected = state.quarterFilter == filter,
                        onClick = { onSelectQuarter(filter) },
                        shape = SegmentedButtonDefaults.itemShape(idx, QuarterFilter.entries.size),
                        modifier = Modifier.testTag("seg_q_${filter.name.lowercase()}"),
                    ) {
                        Text(filter.name, maxLines = 1)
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
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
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
            icon = { Icon(Icons.Outlined.ReceiptLong, contentDescription = null) },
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
