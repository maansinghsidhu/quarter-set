package com.northfield.quarterset.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.QuarterFilter
import com.northfield.quarterset.ui.QuarterSetUiState
import com.northfield.quarterset.ui.components.TaxBucketCanvasCard
import com.northfield.quarterset.ui.theme.LedgerNumericStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PipelineScreen(
    state: QuarterSetUiState,
    onSelectQuarter: (QuarterFilter) -> Unit,
    onOpenAddIncome: () -> Unit,
    onOpenAddDeduction: () -> Unit,
    onOpenLogTrip: () -> Unit,
    onOpenMarkPaid: (Int) -> Unit,
    onLoadSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val summary = state.summary
    val activeQuarterNumber = state.quarterFilter.quarterNumber ?: summary.nextDeadline.quarter
    val activeQuarter = summary.quarters.firstOrNull { it.quarter == activeQuarterNumber }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_pipeline"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeroSafeHarborCard(
                state = state,
                activeQuarterNumber = activeQuarterNumber,
                activeQuarterRemainingCents = activeQuarter?.remainingSetAsideCents ?: 0L,
                onOpenMarkPaid = { onOpenMarkPaid(activeQuarterNumber) },
                onOpenAddIncome = onOpenAddIncome,
                onOpenAddDeduction = onOpenAddDeduction,
                onOpenLogTrip = onOpenLogTrip,
            )
        }

        if (summary.grossIncomeCents == 0L && state.yearDeductions.isEmpty()) {
            item {
                EmptyWorkbenchCard(
                    onOpenAddIncome = onOpenAddIncome,
                    onLoadSample = onLoadSample,
                )
            }
        }

        item {
            TaxBucketCanvasCard(
                quarters = summary.quarters,
                selectedQuarter = state.quarterFilter,
                onSelectQuarter = onSelectQuarter,
            )
        }

        item {
            ScheduleCBreakdownCard(state = state)
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSafeHarborCard(
    state: QuarterSetUiState,
    activeQuarterNumber: Int,
    activeQuarterRemainingCents: Long,
    onOpenMarkPaid: () -> Unit,
    onOpenAddIncome: () -> Unit,
    onOpenAddDeduction: () -> Unit,
    onOpenLogTrip: () -> Unit,
) {
    val summary = state.summary
    val deadline = summary.nextDeadline
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pipeline_set_aside_label, activeQuarterNumber),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(
                                R.string.pipeline_due_badge,
                                deadline.quarter,
                                deadline.dueMonth,
                                deadline.dueDay,
                                deadline.daysRemaining,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = ExportFormatter.formatCents(activeQuarterRemainingCents),
                style = MaterialTheme.typography.displaySmall.merge(LedgerNumericStyle),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("text_quarter_set_aside"),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.pipeline_effective_rate_line,
                    String.format(Locale.US, "%.1f", summary.effectiveTaxRatePercent),
                    ExportFormatter.formatCents(summary.totalEstimatedTaxCents),
                    summary.safeHarborMultiplierPercent,
                ),
                style = MaterialTheme.typography.bodySmall.merge(LedgerNumericStyle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenAddIncome,
                    modifier = Modifier.testTag("btn_add_income"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_add_1099))
                }
                FilledTonalButton(
                    onClick = onOpenAddDeduction,
                    modifier = Modifier.testTag("btn_add_deduction"),
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_add_expense))
                }
                OutlinedButton(
                    onClick = onOpenLogTrip,
                    modifier = Modifier.testTag("btn_quick_log_trip"),
                ) {
                    Icon(Icons.Outlined.DirectionsCar, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_log_trip))
                }
                OutlinedButton(
                    onClick = onOpenMarkPaid,
                    modifier = Modifier.testTag("btn_mark_paid"),
                ) {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_record_payment))
                }
            }
        }
    }
}

@Composable
private fun EmptyWorkbenchCard(
    onOpenAddIncome: () -> Unit,
    onLoadSample: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.empty_workbench_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_workbench_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenAddIncome,
                    modifier = Modifier.testTag("btn_empty_add_income"),
                ) {
                    Text(stringResource(R.string.cta_add_1099))
                }
                OutlinedButton(
                    onClick = onLoadSample,
                    modifier = Modifier.testTag("btn_load_sample"),
                ) {
                    Text(stringResource(R.string.cta_load_sample))
                }
            }
        }
    }
}

@Composable
private fun ScheduleCBreakdownCard(state: QuarterSetUiState) {
    val s = state.summary
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.pipeline_schedule_c_title, s.taxYear),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(10.dp))
            LedgerMetricRow(
                label = stringResource(R.string.metric_gross_1099),
                value = ExportFormatter.formatCents(s.grossIncomeCents),
                tag = "text_gross_income",
            )
            LedgerMetricRow(
                label = stringResource(R.string.metric_direct_deductions),
                value = "-" + ExportFormatter.formatCents(s.directDeductionsCents),
            )
            LedgerMetricRow(
                label = stringResource(
                    R.string.metric_mileage_deduction,
                    ExportFormatter.formatMilesTenths(s.totalBusinessMilesTenths),
                ),
                value = "-" + ExportFormatter.formatCents(s.mileageDeductionCents),
            )
            LedgerMetricRow(
                label = stringResource(R.string.metric_home_office),
                value = "-" + ExportFormatter.formatCents(s.homeOffice.activeDeductionCents),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            LedgerMetricRow(
                label = stringResource(R.string.metric_net_profit),
                value = ExportFormatter.formatCents(s.scheduleCNetProfitCents),
                emphasize = true,
                tag = "text_net_profit",
            )
            LedgerMetricRow(
                label = stringResource(R.string.metric_se_tax),
                value = ExportFormatter.formatCents(s.seTaxCents),
            )
            LedgerMetricRow(
                label = stringResource(R.string.metric_qbi_deduction),
                value = ExportFormatter.formatCents(s.qbiDeductionCents),
            )
            LedgerMetricRow(
                label = stringResource(R.string.metric_federal_state_tax),
                value = ExportFormatter.formatCents(s.federalIncomeTaxCents + s.stateTaxCents),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            LedgerMetricRow(
                label = stringResource(R.string.metric_paid_ytd),
                value = ExportFormatter.formatCents(s.totalPaidCents),
                emphasize = true,
            )
        }
    }
}

@Composable
private fun LedgerMetricRow(
    label: String,
    value: String,
    emphasize: Boolean = false,
    tag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            style = (if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
                .merge(LedgerNumericStyle),
            color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        )
    }
}
