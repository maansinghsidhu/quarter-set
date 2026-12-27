package com.northfield.quarterset.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.YearlyVarianceRow
import com.northfield.quarterset.ui.QuarterSetUiState
import com.northfield.quarterset.ui.theme.LedgerNumericStyle
import java.util.Locale
import kotlin.math.max

@Composable
fun ExportAnalyticsScreen(
    state: QuarterSetUiState,
    onExportScheduleCCsv: () -> Unit,
    onExportMileageCsv: () -> Unit,
    onExportCpaPdf: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onTriggerJsonImport: () -> Unit,
    onOpenPaywall: () -> Unit,
    onSyncCloudNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_cpa_packet"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            FreeCsvExportsCard(
                onExportScheduleCCsv = onExportScheduleCCsv,
                onExportMileageCsv = onExportMileageCsv,
                onExportJsonBackup = onExportJsonBackup,
                onTriggerJsonImport = onTriggerJsonImport,
            )
        }

        item {
            ProCpaPacketCard(
                isPro = state.entitlement.isPro,
                onExportCpaPdf = onExportCpaPdf,
                onOpenPaywall = onOpenPaywall,
            )
        }

        item {
            YearlyVarianceCard(
                isPro = state.entitlement.isPro,
                rows = state.yearlyComparison,
                onOpenPaywall = onOpenPaywall,
            )
        }

        item {
            CloudSyncStatusCard(
                state = state,
                onSyncCloudNow = onSyncCloudNow,
                onOpenPaywall = onOpenPaywall,
            )
        }
    }
}

@Composable
private fun FreeCsvExportsCard(
    onExportScheduleCCsv: () -> Unit,
    onExportMileageCsv: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onTriggerJsonImport: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = stringResource(R.string.export_free_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.export_free_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onExportScheduleCCsv,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_schedule_c_csv"),
            ) {
                Icon(Icons.Outlined.TableChart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.cta_export_schedule_c_csv))
            }
            FilledTonalButton(
                onClick = onExportMileageCsv,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_mileage_csv"),
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.cta_export_mileage_csv))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onExportJsonBackup,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_export_json"),
                ) {
                    Text(stringResource(R.string.cta_backup_json))
                }
                OutlinedButton(
                    onClick = onTriggerJsonImport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_import_json"),
                ) {
                    Icon(Icons.Outlined.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.cta_restore_json))
                }
            }
        }
    }
}

@Composable
private fun ProCpaPacketCard(
    isPro: Boolean,
    onExportCpaPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.export_pro_pdf_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                ProPillBadge(isPro = isPro)
            }
            Text(
                text = stringResource(R.string.export_pro_pdf_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = if (isPro) onExportCpaPdf else onOpenPaywall,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_export_cpa_pdf"),
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isPro) {
                        stringResource(R.string.cta_export_cpa_pdf)
                    } else {
                        stringResource(R.string.cta_unlock_pro)
                    },
                )
            }
        }
    }
}

@Composable
private fun YearlyVarianceCard(
    isPro: Boolean,
    rows: List<YearlyVarianceRow>,
    onOpenPaywall: () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val desc = stringResource(R.string.cd_yoy_variance_chart)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.analytics_yoy_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                ProPillBadge(isPro = isPro)
            }
            if (!isPro) {
                Text(
                    text = stringResource(R.string.analytics_yoy_locked_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onOpenPaywall,
                    modifier = Modifier.testTag("btn_yoy_unlock"),
                ) {
                    Icon(Icons.Outlined.WorkspacePremium, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cta_unlock_pro))
                }
            } else {
                val maxIncome = max(100_000L, rows.maxOfOrNull { it.grossIncomeCents } ?: 100_000L)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .semantics { contentDescription = desc },
                ) {
                    val count = rows.size.coerceAtLeast(1)
                    val groupW = size.width / count
                    rows.forEachIndexed { index, row ->
                        val baseX = index * groupW + groupW * 0.2f
                        val barW = groupW * 0.26f
                        val incH = (row.grossIncomeCents.toFloat() / maxIncome.toFloat()) * size.height
                        val taxH = (row.totalTaxCents.toFloat() / maxIncome.toFloat()) * size.height
                        drawRoundRect(
                            color = primary,
                            topLeft = Offset(baseX, size.height - incH),
                            size = Size(barW, incH.coerceAtLeast(4f)),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawRoundRect(
                            color = secondary,
                            topLeft = Offset(baseX + barW + 4.dp.toPx(), size.height - taxH),
                            size = Size(barW, taxH.coerceAtLeast(4f)),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "FY ${row.taxYear}",
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Text(
                            text = "${ExportFormatter.formatCents(row.grossIncomeCents)} · " +
                                String.format(Locale.US, "%.1f%%", row.effectiveRatePercent),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CloudSyncStatusCard(
    state: QuarterSetUiState,
    onSyncCloudNow: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cloud_sync_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Icon(Icons.Outlined.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = state.cloudSync.signedInEmail
                    ?: state.cloudSync.message
                    ?: stringResource(R.string.cloud_sync_local_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = if (state.entitlement.isPro) onSyncCloudNow else onOpenPaywall,
                modifier = Modifier.testTag("btn_sync_cloud"),
            ) {
                Text(
                    if (state.entitlement.isPro) {
                        stringResource(R.string.cta_sync_now)
                    } else {
                        stringResource(R.string.cta_unlock_pro)
                    },
                )
            }
        }
    }
}

@Composable
fun ProPillBadge(isPro: Boolean) {
    Surface(
        color = if (isPro) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer
        },
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = if (isPro) stringResource(R.string.badge_pro_active) else stringResource(R.string.badge_pro_tier),
            style = MaterialTheme.typography.labelSmall,
            color = if (isPro) {
                MaterialTheme.colorScheme.onSecondaryContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}
