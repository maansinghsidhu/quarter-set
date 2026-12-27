package com.northfield.quarterset.glance

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.quarterset.MainActivity
import com.northfield.quarterset.R
import com.northfield.quarterset.data.local.UserPreferencesRepository
import com.northfield.quarterset.data.local.UserPrefsSnapshot
import com.northfield.quarterset.domain.ExportFormatter

class QuarterSetWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = UserPreferencesRepository(context).getSnapshot()
        provideContent {
            GlanceTheme {
                QuarterSetWidgetContent(context = context, prefs = prefs)
            }
        }
    }

    companion object {
        const val ACTION_LOG_TRIP = "com.northfield.quarterset.ACTION_LOG_TRIP"
        const val ACTION_OPEN_PIPELINE = "com.northfield.quarterset.ACTION_OPEN_PIPELINE"
    }
}

@Composable
private fun QuarterSetWidgetContent(context: Context, prefs: UserPrefsSnapshot) {
    val openPipelineIntent = Intent(context, MainActivity::class.java).apply {
        action = QuarterSetWidget.ACTION_OPEN_PIPELINE
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val logTripIntent = Intent(context, MainActivity::class.java).apply {
        action = QuarterSetWidget.ACTION_LOG_TRIP
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .padding(14.dp)
            .clickable(actionStartActivity(openPipelineIntent)),
        verticalAlignment = Alignment.Vertical.Top,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = prefs.widgetNextDueLabel,
                style = TextStyle(
                    color = GlanceTheme.colors.tertiary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = context.getString(R.string.widget_safe_harbor_label),
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 11.sp,
            ),
        )
        Text(
            text = ExportFormatter.formatCents(prefs.widgetSafeHarborCents),
            style = TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(GlanceTheme.colors.primaryContainer)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .clickable(actionStartActivity(logTripIntent)),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_log_trip_cta),
                style = TextStyle(
                    color = GlanceTheme.colors.onPrimaryContainer,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = "${ExportFormatter.formatMilesTenths(prefs.widgetLastOdometerTenths)} mi",
                style = TextStyle(
                    color = GlanceTheme.colors.onPrimaryContainer,
                    fontSize = 11.sp,
                ),
            )
        }
    }
}
