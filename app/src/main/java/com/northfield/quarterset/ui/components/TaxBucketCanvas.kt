package com.northfield.quarterset.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.ExportFormatter
import com.northfield.quarterset.domain.QuarterBreakdown
import com.northfield.quarterset.domain.QuarterFilter
import kotlin.math.max

@Composable
fun TaxBucketCanvasCard(
    quarters: List<QuarterBreakdown>,
    selectedQuarter: QuarterFilter,
    onSelectQuarter: (QuarterFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val canvasDesc = stringResource(R.string.cd_tax_bucket_canvas)

    val maxBucketCents = max(
        100_000L,
        quarters.maxOfOrNull { max(it.safeHarborInstallmentCents, it.estimatedTaxShareCents) } ?: 100_000L,
    )

    val fillFractions = quarters.map { q ->
        val raw = if (q.safeHarborInstallmentCents > 0L) {
            (q.paidCents.toFloat() / q.safeHarborInstallmentCents.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val anim by animateFloatAsState(
            targetValue = raw,
            animationSpec = tween(durationMillis = 450),
            label = "bucketFillQ${q.quarter}",
        )
        anim
    }

    val liabilityFractions = quarters.map { q ->
        val target = max(q.safeHarborInstallmentCents, q.estimatedTaxShareCents)
        val raw = (target.toFloat() / maxBucketCents.toFloat()).coerceIn(0.08f, 1f)
        val anim by animateFloatAsState(
            targetValue = raw,
            animationSpec = tween(durationMillis = 450),
            label = "bucketTargetQ${q.quarter}",
        )
        anim
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                Text(
                    text = stringResource(R.string.pipeline_bucket_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.pipeline_bucket_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .testTag("canvas_tax_buckets")
                    .semantics { contentDescription = canvasDesc }
                    .pointerInput(quarters, selectedQuarter) {
                        detectTapGestures { offset ->
                            val colWidth = size.width / 4f
                            val idx = (offset.x / colWidth).toInt().coerceIn(0, 3)
                            val tapped = QuarterFilter.entries[idx + 1]
                            val next = if (selectedQuarter == tapped) QuarterFilter.ALL else tapped
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectQuarter(next)
                        }
                    },
            ) {
                val count = 4
                val gap = 14.dp.toPx()
                val bucketWidth = (size.width - gap * (count - 1)) / count
                val maxHeight = size.height - 8.dp.toPx()
                val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())

                for (i in 0 until count) {
                    val q = quarters.getOrNull(i) ?: continue
                    val left = i * (bucketWidth + gap)
                    val isSelected = selectedQuarter.quarterNumber == q.quarter
                    val bucketTop = 4.dp.toPx()

                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(left, bucketTop),
                        size = Size(bucketWidth, maxHeight),
                        cornerRadius = corner,
                    )

                    val liabilityH = maxHeight * liabilityFractions[i]
                    val liabilityTop = bucketTop + (maxHeight - liabilityH)
                    drawRoundRect(
                        color = primaryColor.copy(alpha = if (isSelected) 0.24f else 0.14f),
                        topLeft = Offset(left, liabilityTop),
                        size = Size(bucketWidth, liabilityH),
                        cornerRadius = corner,
                    )

                    val paidH = liabilityH * fillFractions[i]
                    if (paidH > 2f) {
                        drawRoundRect(
                            color = secondaryColor.copy(alpha = 0.85f),
                            topLeft = Offset(left, bucketTop + (maxHeight - paidH)),
                            size = Size(bucketWidth, paidH),
                            cornerRadius = corner,
                        )
                    }

                    val harborY = bucketTop + (maxHeight - liabilityH)
                    drawLine(
                        color = tertiaryColor,
                        start = Offset(left + 6f, harborY),
                        end = Offset(left + bucketWidth - 6f, harborY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
                    )

                    drawRoundRect(
                        color = if (isSelected) primaryColor else outlineColor,
                        topLeft = Offset(left, bucketTop),
                        size = Size(bucketWidth, maxHeight),
                        cornerRadius = corner,
                        style = Stroke(width = if (isSelected) 2.5.dp.toPx() else 1.dp.toPx()),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quarters.forEach { q ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Q${q.quarter}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedQuarter.quarterNumber == q.quarter) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = ExportFormatter.formatCents(q.safeHarborInstallmentCents),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
