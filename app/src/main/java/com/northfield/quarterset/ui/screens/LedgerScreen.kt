package com.northfield.quarterset.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.ui.LedgerTypeFilter
import com.northfield.quarterset.ui.QuarterSetUiState
import com.northfield.quarterset.ui.theme.LedgerNumericStyle
import java.time.LocalDate

@Composable
fun LedgerScreen(
    state: QuarterSetUiState,
    onSelectTypeFilter: (LedgerTypeFilter) -> Unit,
    onOpenNewIncome: () -> Unit,
    onEditIncome: (IncomeEntry) -> Unit,
    onOpenNewDeduction: () -> Unit,
    onInspectDeduction: (DeductionEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val showIncome = state.ledgerTypeFilter != LedgerTypeFilter.DEDUCTIONS
    val showDeductions = state.ledgerTypeFilter != LedgerTypeFilter.INCOME

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_ledger"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenNewIncome,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ledger_add_income"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.cta_add_1099), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FilledTonalButton(
                    onClick = onOpenNewDeduction,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ledger_add_deduction"),
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.cta_add_expense), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.ledgerTypeFilter == LedgerTypeFilter.ALL,
                    onClick = { onSelectTypeFilter(LedgerTypeFilter.ALL) },
                    label = { Text(stringResource(R.string.filter_all)) },
                )
                FilterChip(
                    selected = state.ledgerTypeFilter == LedgerTypeFilter.INCOME,
                    onClick = { onSelectTypeFilter(LedgerTypeFilter.INCOME) },
                    label = { Text(stringResource(R.string.filter_income)) },
                )
                FilterChip(
                    selected = state.ledgerTypeFilter == LedgerTypeFilter.DEDUCTIONS,
                    onClick = { onSelectTypeFilter(LedgerTypeFilter.DEDUCTIONS) },
                    label = { Text(stringResource(R.string.filter_deductions)) },
                )
            }
        }

        if (showIncome && state.yearIncomes.isEmpty() && (!showDeductions || state.yearDeductions.isEmpty())) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.ledger_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.ledger_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        if (showIncome && state.yearIncomes.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.ledger_section_income),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(state.yearIncomes, key = { "inc_${it.id}" }) { entry ->
                IncomeLedgerRow(entry = entry, onClick = { onEditIncome(entry) })
            }
        }

        if (showDeductions && state.yearDeductions.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.ledger_section_deductions),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(state.yearDeductions, key = { "ded_${it.id}" }) { entry ->
                DeductionLedgerRow(entry = entry, onClick = { onInspectDeduction(entry) })
            }
        }
    }
}

@Composable
private fun IncomeLedgerRow(entry: IncomeEntry, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("row_income_${entry.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.clientName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Q${entry.quarter} · ${entry.category.name} · " +
                        "${LocalDate.ofEpochDay(entry.receivedDateEpochDays)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "+" + ExportFormatter.formatCents(entry.amountCents),
                style = MaterialTheme.typography.titleSmall.merge(LedgerNumericStyle),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun DeductionLedgerRow(entry: DeductionEntry, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("row_deduction_${entry.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.vendorName,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (entry.aiClassified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_ai_classified),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Q${entry.quarter} · ${entry.scheduleCCategory.irsLineCode} " +
                        "(${entry.deductibleRatioPercent}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "-" + ExportFormatter.formatCents(entry.deductibleCents),
                style = MaterialTheme.typography.titleSmall.merge(LedgerNumericStyle),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
