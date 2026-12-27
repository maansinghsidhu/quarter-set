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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.MileageTrip
import com.northfield.quarterset.domain.TaxEngine
import com.northfield.quarterset.ui.QuarterSetUiState
import com.northfield.quarterset.ui.components.HomeOfficeFloorPlanCanvasCard
import com.northfield.quarterset.ui.theme.LedgerNumericStyle
import java.time.LocalDate
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficeMileageScreen(
    state: QuarterSetUiState,
    onUpdateHomeOffice: (Int, Int, Boolean, Long) -> Unit,
    onOpenLogTripSheet: () -> Unit,
    onQuickPresetTrip: (String, Long, Boolean) -> Unit,
    onDeleteTrip: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeOffice = state.summary.homeOffice
    var totalSqFtText by remember(state.config.homeTotalSqFt) {
        mutableStateOf(state.config.homeTotalSqFt.toString())
    }
    var actualExpensesText by remember(state.config.actualHomeExpensesAnnualCents) {
        mutableStateOf((state.config.actualHomeExpensesAnnualCents / 100L).toString())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_office_miles"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HomeOfficeFloorPlanCanvasCard(
                homeOffice = homeOffice,
                onOfficeSqFtChange = { newOfficeSqFt ->
                    onUpdateHomeOffice(
                        state.config.homeTotalSqFt,
                        newOfficeSqFt,
                        state.config.useSimplifiedHomeOffice,
                        state.config.actualHomeExpensesAnnualCents,
                    )
                },
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = homeOffice.usingSimplified,
                            onClick = {
                                onUpdateHomeOffice(
                                    state.config.homeTotalSqFt,
                                    state.config.officeSqFt,
                                    true,
                                    state.config.actualHomeExpensesAnnualCents,
                                )
                            },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("btn_office_simplified"),
                        ) {
                            Text(stringResource(R.string.office_method_simplified))
                        }
                        SegmentedButton(
                            selected = !homeOffice.usingSimplified,
                            onClick = {
                                onUpdateHomeOffice(
                                    state.config.homeTotalSqFt,
                                    state.config.officeSqFt,
                                    false,
                                    state.config.actualHomeExpensesAnnualCents,
                                )
                            },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("btn_office_actual"),
                        ) {
                            Text(stringResource(R.string.office_method_actual))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = totalSqFtText,
                            onValueChange = { raw ->
                                totalSqFtText = raw.filter { it.isDigit() }
                                val parsed = totalSqFtText.toIntOrNull()
                                if (parsed != null && parsed >= 100) {
                                    onUpdateHomeOffice(
                                        parsed,
                                        state.config.officeSqFt,
                                        state.config.useSimplifiedHomeOffice,
                                        state.config.actualHomeExpensesAnnualCents,
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.office_total_sqft_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = actualExpensesText,
                            onValueChange = { raw ->
                                actualExpensesText = raw.filter { it.isDigit() }
                                val parsedDollars = actualExpensesText.toDoubleOrNull()
                                if (parsedDollars != null) {
                                    onUpdateHomeOffice(
                                        state.config.homeTotalSqFt,
                                        state.config.officeSqFt,
                                        state.config.useSimplifiedHomeOffice,
                                        (parsedDollars * 100.0).roundToLong(),
                                    )
                                }
                            },
                            label = { Text(stringResource(R.string.office_actual_expenses_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(
                                R.string.office_compare_line,
                                ExportFormatter.formatCents(homeOffice.simplifiedDeductionCents),
                                ExportFormatter.formatCents(homeOffice.actualDeductionCents),
                            ),
                            style = MaterialTheme.typography.bodySmall.merge(LedgerNumericStyle),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = ExportFormatter.formatCents(homeOffice.activeDeductionCents),
                            style = MaterialTheme.typography.titleSmall.merge(LedgerNumericStyle),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.testTag("text_home_office_deduction"),
                        )
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.mileage_ledger_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = stringResource(
                                    R.string.mileage_summary_line,
                                    ExportFormatter.formatMilesTenths(state.summary.totalBusinessMilesTenths),
                                    ExportFormatter.formatCents(state.summary.mileageDeductionCents),
                                ),
                                style = MaterialTheme.typography.bodySmall.merge(LedgerNumericStyle),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("text_mileage_summary"),
                            )
                        }
                        Button(
                            onClick = onOpenLogTripSheet,
                            modifier = Modifier.testTag("btn_open_trip_sheet"),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.cta_log_trip))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val clientVisitLabel = stringResource(R.string.preset_client_visit)
                        val supplyRunLabel = stringResource(R.string.preset_supply_run)
                        AssistChip(
                            onClick = { onQuickPresetTrip(clientVisitLabel, 124L, true) },
                            leadingIcon = { Icon(Icons.Outlined.DirectionsCar, contentDescription = null) },
                            label = { Text(stringResource(R.string.preset_client_visit_chip)) },
                            modifier = Modifier.testTag("chip_preset_client"),
                        )
                        AssistChip(
                            onClick = { onQuickPresetTrip(supplyRunLabel, 85L, false) },
                            leadingIcon = { Icon(Icons.Outlined.DirectionsCar, contentDescription = null) },
                            label = { Text(stringResource(R.string.preset_supply_run_chip)) },
                            modifier = Modifier.testTag("chip_preset_supply"),
                        )
                    }
                }
            }
        }

        items(state.yearTrips, key = { it.id }) { trip ->
            MileageTripRow(
                trip = trip,
                rateCentsPerMile = state.config.mileageRateCentsPerMile,
                onDelete = { onDeleteTrip(trip.id) },
            )
        }
    }
}

@Composable
private fun MileageTripRow(
    trip: MileageTrip,
    rateCentsPerMile: Int,
    onDelete: () -> Unit,
) {
    val dedCents = TaxEngine.computeMileageDeductionCents(trip.milesTenths, rateCentsPerMile)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("row_trip_${trip.id}"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = trip.purpose, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Q${trip.quarter} · ${ExportFormatter.formatMilesTenths(trip.odometerStartTenths)} -> " +
                        "${ExportFormatter.formatMilesTenths(trip.odometerEndTenths)} · " +
                        "${LocalDate.ofEpochDay(trip.dateEpochDays)}",
                    style = MaterialTheme.typography.bodySmall.merge(LedgerNumericStyle),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val milesLabel = ExportFormatter.formatMilesTenths(trip.milesTenths)
            val dedLabel = ExportFormatter.formatCents(dedCents)
            Text(
                text = "$milesLabel mi ($dedLabel)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_entry),
                )
            }
        }
    }
}
