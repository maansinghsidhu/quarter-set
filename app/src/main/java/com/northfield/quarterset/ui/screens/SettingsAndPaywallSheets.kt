package com.northfield.quarterset.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.data.billing.BillingPlanId
import com.northfield.quarterset.data.billing.BillingPlanOffer
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.FilingStatus
import com.northfield.quarterset.ui.QuarterSetUiState
import com.northfield.quarterset.ui.WorkbenchAction
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    state: QuarterSetUiState,
    onDismiss: () -> Unit,
    onSelectPlan: (BillingPlanId) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    val context = LocalContext.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("sheet_paywall"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.paywall_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            listOf(
                R.string.paywall_feat_gemini,
                R.string.paywall_feat_pdf,
                R.string.paywall_feat_cloud,
                R.string.paywall_feat_yoy,
            ).forEach { resId ->
                Text(text = "• " + stringResource(resId), style = MaterialTheme.typography.bodyMedium)
            }
            state.entitlement.offers.forEach { offer ->
                PaywallOfferCard(offer = offer, onSelectPlan = onSelectPlan)
            }
            PaywallStatusBanners(
                hasPendingPurchase = state.entitlement.hasPendingPurchase,
                statusMessage = state.entitlement.statusMessage,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onRestorePurchases, modifier = Modifier.testTag("btn_restore_purchases")) {
                    Text(stringResource(R.string.cta_restore_purchases))
                }
                TextButton(
                    onClick = {
                        val url = "https://maansinghsidhu.github.io/" +
                            "northfield-software-ltd/privacy-policy.html#quarter-set"
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    },
                ) {
                    Text(stringResource(R.string.cta_privacy_policy))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PaywallOfferCard(
    offer: BillingPlanOffer,
    onSelectPlan: (BillingPlanId) -> Unit,
) {
    val isBestValue = offer.plan == BillingPlanId.YEARLY
    Surface(
        color = if (isBestValue) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (offer.plan) {
                        BillingPlanId.MONTHLY -> stringResource(R.string.plan_monthly_name)
                        BillingPlanId.YEARLY -> stringResource(R.string.plan_yearly_name)
                        BillingPlanId.LIFETIME -> stringResource(R.string.plan_lifetime_name)
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = offer.formattedPrice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = { onSelectPlan(offer.plan) },
                modifier = Modifier.testTag("btn_buy_${offer.plan.name.lowercase()}"),
            ) {
                Text(stringResource(R.string.cta_subscribe))
            }
        }
    }
}

@Composable
private fun PaywallStatusBanners(
    hasPendingPurchase: Boolean,
    statusMessage: String?,
) {
    if (hasPendingPurchase) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("banner_pending_purchase"),
        ) {
            Text(
                text = stringResource(R.string.paywall_pending_purchase),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
    statusMessage?.let { msg ->
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("banner_billing_status"),
        ) {
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsSheet(
    state: QuarterSetUiState,
    onDismiss: () -> Unit,
    onAction: (WorkbenchAction) -> Unit,
    onSignInCloud: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("sheet_settings"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)
            SettingsTaxProfileSection(
                state = state,
                onSave = { action ->
                    onAction(action)
                    onDismiss()
                },
            )
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.settings_dynamic_color), style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = state.useDynamicColor,
                    onCheckedChange = { onAction(WorkbenchAction.ToggleDynamicColor(it)) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.settings_pro_preview), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = stringResource(R.string.settings_pro_preview_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = state.entitlement.isDebugPreviewEnabled,
                    onCheckedChange = { onAction(WorkbenchAction.ToggleDebugPro(it)) },
                    modifier = Modifier.testTag("switch_debug_pro"),
                )
            }
            HorizontalDivider()
            SettingsCloudSection(state = state, onSignInCloud = onSignInCloud, onAction = onAction)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PaywallOfferCard(
    offer: BillingPlanOffer,
    onSelectPlan: (BillingPlanId) -> Unit,
) {
    val isBestValue = offer.plan == BillingPlanId.YEARLY
    Surface(
        color = if (isBestValue) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (offer.plan) {
                        BillingPlanId.MONTHLY -> stringResource(R.string.plan_monthly_name)
                        BillingPlanId.YEARLY -> stringResource(R.string.plan_yearly_name)
                        BillingPlanId.LIFETIME -> stringResource(R.string.plan_lifetime_name)
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = offer.formattedPrice,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Button(
                onClick = { onSelectPlan(offer.plan) },
                modifier = Modifier.testTag("btn_buy_${offer.plan.name.lowercase()}"),
            ) {
                Text(stringResource(R.string.cta_subscribe))
            }
        }
    }
}

@Composable
private fun PaywallStatusBanners(
    hasPendingPurchase: Boolean,
    statusMessage: String?,
) {
    if (hasPendingPurchase) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("banner_pending_purchase"),
        ) {
            Text(
                text = stringResource(R.string.paywall_pending_purchase),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
    statusMessage?.let { msg ->
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().testTag("banner_billing_status"),
        ) {
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsTaxProfileSection(
    state: QuarterSetUiState,
    onSave: (WorkbenchAction.UpdateTaxSettings) -> Unit,
) {
    var filingStatus by rememberSaveable(state.config.taxYear) { mutableStateOf(state.config.filingStatus) }
    var stateRateText by rememberSaveable(state.config.taxYear) {
        mutableStateOf(state.config.stateTaxRatePercent.toString())
    }
    var priorTaxDollars by rememberSaveable(state.config.taxYear) {
        mutableStateOf((state.config.priorYearTotalTaxCents / 100.0).toString())
    }
    var priorAgiDollars by rememberSaveable(state.config.taxYear) {
        mutableStateOf((state.config.priorYearAgiCents / 100.0).toString())
    }
    var mileageRateCents by rememberSaveable(state.config.taxYear) {
        mutableStateOf(state.config.mileageRateCentsPerMile.toString())
    }

    Text(text = stringResource(R.string.settings_filing_status), style = MaterialTheme.typography.labelLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilingStatus.entries.forEach { fs ->
            FilterChip(selected = filingStatus == fs, onClick = { filingStatus = fs }, label = { Text(fs.name) })
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = stateRateText,
            onValueChange = { stateRateText = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.settings_state_rate)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = mileageRateCents,
            onValueChange = { mileageRateCents = it.filter { ch -> ch.isDigit() } },
            label = { Text(stringResource(R.string.settings_mileage_rate_cents)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = priorTaxDollars,
            onValueChange = { priorTaxDollars = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.settings_prior_tax)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = priorAgiDollars,
            onValueChange = { priorAgiDollars = it.filter { ch -> ch.isDigit() || ch == '.' } },
            label = { Text(stringResource(R.string.settings_prior_agi)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
    }
    Button(
        onClick = {
            onSave(
                WorkbenchAction.UpdateTaxSettings(
                    filingStatus = filingStatus,
                    stateTaxRatePercent = stateRateText.toDoubleOrNull() ?: 5.0,
                    priorYearTotalTaxCents = ((priorTaxDollars.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong(),
                    priorYearAgiCents = ((priorAgiDollars.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong(),
                    mileageRateCentsPerMile = mileageRateCents.toIntOrNull() ?: 70,
                ),
            )
        },
        modifier = Modifier.fillMaxWidth().testTag("btn_save_settings"),
    ) {
        Text(stringResource(R.string.cta_apply_tax_settings))
    }
}

@Composable
private fun SettingsCloudSection(
    state: QuarterSetUiState,
    onSignInCloud: () -> Unit,
    onAction: (WorkbenchAction) -> Unit,
) {
    Text(text = stringResource(R.string.cloud_sync_title), style = MaterialTheme.typography.titleSmall)
    Text(
        text = state.cloudSync.signedInEmail
            ?: state.cloudSync.message
            ?: stringResource(R.string.cloud_sync_local_note),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.cloudSync.signedInEmail == null) {
            OutlinedButton(onClick = onSignInCloud) {
                Text(stringResource(R.string.cta_google_sign_in))
            }
        } else {
            OutlinedButton(onClick = { onAction(WorkbenchAction.SyncCloudNow) }) {
                Text(stringResource(R.string.cta_sync_now))
            }
            TextButton(onClick = { onAction(WorkbenchAction.SignOutCloud) }) {
                Text(stringResource(R.string.cta_sign_out))
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MarkPaidDialog(
    quarter: Int,
    suggestedCents: Long,
    onDismiss: () -> Unit,
    onConfirm: (Int, Long) -> Unit,
) {
    var amountText by rememberSaveable(quarter, suggestedCents) {
        mutableStateOf(String.format(Locale.US, "%.2f", suggestedCents / 100.0))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.dialog_mark_paid_title, quarter),
                modifier = Modifier.semantics { testTagsAsResourceId = true },
            )
        },
        text = {
            Column(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.dialog_mark_paid_body, ExportFormatter.formatCents(suggestedCents)),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.field_amount_usd)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.testTag("input_paid_amount"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cents = ((amountText.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
                    onConfirm(quarter, cents)
                    onDismiss()
                },
                modifier = Modifier.semantics { testTagsAsResourceId = true }.testTag("btn_confirm_paid"),
            ) {
                Text(stringResource(R.string.cta_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cta_cancel)) }
        },
    )
}
