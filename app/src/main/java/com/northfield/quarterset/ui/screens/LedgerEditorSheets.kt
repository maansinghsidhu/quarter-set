package com.northfield.quarterset.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.data.ai.ClassifiedReceiptResult
import com.northfield.quarterset.domain.DeductionEntry
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.IncomeCategory
import com.northfield.quarterset.domain.IncomeEntry
import com.northfield.quarterset.domain.ScheduleCCategory
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun IncomeEditorSheet(
    existing: IncomeEntry?,
    defaultQuarter: Int,
    onDismiss: () -> Unit,
    onSave: (String?, String, Long, Int, IncomeCategory, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    var clientName by remember(existing) { mutableStateOf(existing?.clientName.orEmpty()) }
    var amountDollars by remember(existing) {
        mutableStateOf(existing?.let { (it.amountCents / 100.0).toString() }.orEmpty())
    }
    var quarter by remember(existing) { mutableIntStateOf(existing?.quarter ?: defaultQuarter) }
    var category by remember(existing) { mutableStateOf(existing?.category ?: IncomeCategory.NEC_1099) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (existing == null) R.string.sheet_add_income_title else R.string.sheet_edit_income_title,
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                )
                if (existing != null) {
                    IconButton(
                        onClick = {
                            onDelete(existing.id)
                            onDismiss()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_entry),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text(stringResource(R.string.field_client_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_income_client"),
            )
            OutlinedTextField(
                value = amountDollars,
                onValueChange = { amountDollars = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.field_amount_usd)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_income_amount"),
            )

            QuarterPickerRow(selectedQuarter = quarter, onSelect = { quarter = it })

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IncomeCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.name) },
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.field_notes)) },
                modifier = Modifier.fillMaxWidth(),
            )

            val parsedCents = ((amountDollars.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
            Button(
                onClick = {
                    onSave(existing?.id, clientName, parsedCents, quarter, category, notes)
                    onDismiss()
                },
                enabled = clientName.isNotBlank() && parsedCents > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_save_income"),
            ) {
                Text(stringResource(R.string.cta_save_income))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun DeductionInspectorSheet(
    existing: DeductionEntry?,
    defaultQuarter: Int,
    isPro: Boolean,
    isAiClassifying: Boolean,
    aiSuggestion: ClassifiedReceiptResult?,
    onClassifyReceipt: (String, Uri?) -> Unit,
    onClearAiSuggestion: () -> Unit,
    onOpenPaywall: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (String?, String, Long, Int, ScheduleCCategory, Int, String, Boolean) -> Unit,
    onDelete: (String) -> Unit,
) {
    var vendorName by remember(existing) { mutableStateOf(existing?.vendorName.orEmpty()) }
    var amountDollars by remember(existing) {
        mutableStateOf(existing?.let { (it.amountCents / 100.0).toString() }.orEmpty())
    }
    var quarter by remember(existing) { mutableIntStateOf(existing?.quarter ?: defaultQuarter) }
    var category by remember(existing) {
        mutableStateOf(existing?.scheduleCCategory ?: ScheduleCCategory.LINE_22_SUPPLIES)
    }
    var ratioPercent by remember(existing) {
        mutableIntStateOf(existing?.deductibleRatioPercent ?: category.defaultDeductiblePercent)
    }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var receiptRawText by remember { mutableStateOf("") }
    var aiUsed by remember(existing) { mutableStateOf(existing?.aiClassified ?: false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onClassifyReceipt(receiptRawText, uri)
        }
    }

    LaunchedEffect(aiSuggestion) {
        if (aiSuggestion != null) {
            vendorName = aiSuggestion.vendorName
            amountDollars = String.format("%.2f", aiSuggestion.amountCents / 100.0)
            category = aiSuggestion.category
            ratioPercent = aiSuggestion.deductibleRatioPercent
            notes = aiSuggestion.rationaleNote
            aiUsed = true
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onClearAiSuggestion()
            onDismiss()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sheet_deduction_inspector_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
                if (existing != null) {
                    IconButton(
                        onClick = {
                            onDelete(existing.id)
                            onDismiss()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_entry),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = receiptRawText,
                onValueChange = { receiptRawText = it },
                label = { Text(stringResource(R.string.ai_receipt_prompt_label)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_ai_receipt_text"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        if (isPro) {
                            onClassifyReceipt(receiptRawText, null)
                        } else {
                            onOpenPaywall()
                        }
                    },
                    enabled = !isAiClassifying && receiptRawText.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_classify_text"),
                ) {
                    if (isAiClassifying) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cta_ai_classify))
                    }
                }
                OutlinedButton(
                    onClick = {
                        if (isPro) {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        } else {
                            onOpenPaywall()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_ai_pick_photo"),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_ai_photo))
                }
            }

            HorizontalDivider()

            OutlinedTextField(
                value = vendorName,
                onValueChange = { vendorName = it },
                label = { Text(stringResource(R.string.field_vendor_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_deduction_vendor"),
            )
            OutlinedTextField(
                value = amountDollars,
                onValueChange = { amountDollars = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text(stringResource(R.string.field_amount_usd)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_deduction_amount"),
            )

            QuarterPickerRow(selectedQuarter = quarter, onSelect = { quarter = it })

            Text(
                text = stringResource(R.string.field_schedule_c_line),
                style = MaterialTheme.typography.labelLarge,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ScheduleCCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            category = cat
                            ratioPercent = cat.defaultDeductiblePercent
                        },
                        label = { Text("${cat.irsLineCode} · ${cat.name.substringAfter('_').take(10)}") },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(100, 50, 25).forEach { pct ->
                    FilterChip(
                        selected = ratioPercent == pct,
                        onClick = { ratioPercent = pct },
                        label = { Text("$pct%") },
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.field_notes)) },
                modifier = Modifier.fillMaxWidth(),
            )

            val parsedCents = ((amountDollars.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
            Button(
                onClick = {
                    onSave(existing?.id, vendorName, parsedCents, quarter, category, ratioPercent, notes, aiUsed)
                    onClearAiSuggestion()
                    onDismiss()
                },
                enabled = vendorName.isNotBlank() && parsedCents > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_save_deduction"),
            ) {
                Text(stringResource(R.string.cta_save_deduction))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun MileageTripSheet(
    defaultQuarter: Int,
    suggestedStartTenths: Long,
    rateCentsPerMile: Int,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, Int, Boolean) -> Unit,
) {
    var purpose by remember { mutableStateOf("") }
    var startText by remember { mutableStateOf((suggestedStartTenths / 10.0).toString()) }
    var endText by remember { mutableStateOf("") }
    var quarter by remember { mutableIntStateOf(defaultQuarter) }
    var isRoundTrip by remember { mutableStateOf(false) }

    val startTenths = ((startText.toDoubleOrNull() ?: 0.0) * 10.0).roundToLong()
    val endTenths = ((endText.toDoubleOrNull() ?: 0.0) * 10.0).roundToLong()
    val oneWayTenths = (endTenths - startTenths).coerceAtLeast(0L)
    val totalTenths = if (isRoundTrip) oneWayTenths * 2L else oneWayTenths
    val estDeductionCents = (totalTenths * rateCentsPerMile.toLong()) / 10L

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_log_trip_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text(stringResource(R.string.field_trip_purpose)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_trip_purpose"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = startText,
                    onValueChange = { startText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.field_odometer_start)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_odo_start"),
                )
                OutlinedTextField(
                    value = endText,
                    onValueChange = { endText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.field_odometer_end)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_odo_end"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.field_round_trip), style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = isRoundTrip,
                    onCheckedChange = { isRoundTrip = it },
                    modifier = Modifier.testTag("switch_round_trip"),
                )
            }
            QuarterPickerRow(selectedQuarter = quarter, onSelect = { quarter = it })
            Text(
                text = stringResource(
                    R.string.trip_preview_line,
                    ExportFormatter.formatMilesTenths(totalTenths),
                    ExportFormatter.formatCents(estDeductionCents),
                ),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Button(
                onClick = {
                    onSave(purpose, startTenths, endTenths, quarter, isRoundTrip)
                    onDismiss()
                },
                enabled = purpose.isNotBlank() && oneWayTenths > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_save_trip"),
            ) {
                Text(stringResource(R.string.cta_save_trip))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuarterPickerRow(selectedQuarter: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..4).forEach { q ->
            FilterChip(
                selected = selectedQuarter == q,
                onClick = { onSelect(q) },
                label = { Text("Q$q") },
            )
        }
    }
}
