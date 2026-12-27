package com.northfield.quarterset.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.quarterset.R
import com.northfield.quarterset.domain.HomeOfficeBreakdown
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun HomeOfficeFloorPlanCanvasCard(
    homeOffice: HomeOfficeBreakdown,
    onOfficeSqFtChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bgPlanColor = MaterialTheme.colorScheme.surfaceContainerLow
    val floorDesc = stringResource(R.string.cd_floor_plan_canvas)

    val ratio = (homeOffice.officeSqFt.toFloat() / homeOffice.homeTotalSqFt.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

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
                    text = stringResource(R.string.office_floorplan_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = String.format(
                        Locale.US,
                        "%d / %d sq ft (%.1f%%)",
                        homeOffice.officeSqFt,
                        homeOffice.homeTotalSqFt,
                        homeOffice.ratioPercent,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryColor,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .testTag("canvas_home_office_floorplan")
                    .semantics { contentDescription = floorDesc },
            ) {
                val pad = 6.dp.toPx()
                val planW = size.width - pad * 2f
                val planH = size.height - pad * 2f

                drawRect(
                    color = bgPlanColor,
                    topLeft = Offset(pad, pad),
                    size = Size(planW, planH),
                )

                val cols = 8
                val rows = 4
                for (c in 1 until cols) {
                    val x = pad + (planW / cols) * c
                    drawLine(
                        color = gridColor.copy(alpha = 0.45f),
                        start = Offset(x, pad),
                        end = Offset(x, pad + planH),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                for (r in 1 until rows) {
                    val y = pad + (planH / rows) * r
                    drawLine(
                        color = gridColor.copy(alpha = 0.45f),
                        start = Offset(pad, y),
                        end = Offset(pad + planW, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // Draw dedicated office zone whose area equals ratio of the total floor plan
                val sideScale = sqrt(ratio)
                val officeW = (planW * sideScale).coerceAtLeast(16.dp.toPx())
                val officeH = (planH * sideScale).coerceAtLeast(16.dp.toPx())

                drawRect(
                    color = secondaryColor.copy(alpha = 0.25f),
                    topLeft = Offset(pad, pad),
                    size = Size(officeW, officeH),
                )
                drawRect(
                    color = secondaryColor,
                    topLeft = Offset(pad, pad),
                    size = Size(officeW, officeH),
                    style = Stroke(width = 2.dp.toPx()),
                )

                drawRect(
                    color = primaryColor,
                    topLeft = Offset(pad, pad),
                    size = Size(planW, planH),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = homeOffice.officeSqFt.toFloat(),
                onValueChange = { onOfficeSqFtChange(it.roundToInt()) },
                valueRange = 0f..homeOffice.homeTotalSqFt.coerceAtLeast(100).toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slider_office_sqft"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "0 sq ft",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "${homeOffice.homeTotalSqFt} sq ft",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
