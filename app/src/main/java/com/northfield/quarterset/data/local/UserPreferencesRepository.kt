package com.northfield.quarterset.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.quarterSetDataStore: DataStore<Preferences> by preferencesDataStore(name = "quarterset_prefs")

data class UserPrefsSnapshot(
    val activeTaxYear: Int = 2025,
    val useDynamicColor: Boolean = false,
    val debugProPreview: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
    val widgetNextDueLabel: String = "Q2 Due Jun 15",
    val widgetSafeHarborCents: Long = 0L,
    val widgetLastOdometerTenths: Long = 42_150L,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val activeTaxYear = intPreferencesKey("active_tax_year")
        val useDynamicColor = booleanPreferencesKey("use_dynamic_color")
        val debugProPreview = booleanPreferencesKey("debug_pro_preview")
        val lastCloudSyncEpochMs = longPreferencesKey("last_cloud_sync_ms")
        val widgetNextDueLabel = stringPreferencesKey("widget_next_due_label")
        val widgetSafeHarborCents = longPreferencesKey("widget_safe_harbor_cents")
        val widgetLastOdometerTenths = longPreferencesKey("widget_last_odometer_tenths")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = context.quarterSetDataStore.data.map { prefs ->
        UserPrefsSnapshot(
            activeTaxYear = prefs[Keys.activeTaxYear] ?: 2025,
            useDynamicColor = prefs[Keys.useDynamicColor] ?: false,
            debugProPreview = prefs[Keys.debugProPreview] ?: false,
            lastCloudSyncEpochMs = prefs[Keys.lastCloudSyncEpochMs] ?: 0L,
            widgetNextDueLabel = prefs[Keys.widgetNextDueLabel] ?: "Q2 Due Jun 15",
            widgetSafeHarborCents = prefs[Keys.widgetSafeHarborCents] ?: 0L,
            widgetLastOdometerTenths = prefs[Keys.widgetLastOdometerTenths] ?: 42_150L,
        )
    }

    suspend fun getSnapshot(): UserPrefsSnapshot = withContext(Dispatchers.IO) {
        prefsFlow.first()
    }

    suspend fun setActiveTaxYear(year: Int) {
        withContext(Dispatchers.IO) {
            context.quarterSetDataStore.edit { it[Keys.activeTaxYear] = year }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.quarterSetDataStore.edit { it[Keys.useDynamicColor] = enabled }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.quarterSetDataStore.edit { it[Keys.debugProPreview] = enabled }
        }
    }

    suspend fun setLastCloudSync(epochMs: Long) {
        withContext(Dispatchers.IO) {
            context.quarterSetDataStore.edit { it[Keys.lastCloudSyncEpochMs] = epochMs }
        }
    }

    suspend fun updateWidgetSummary(dueLabel: String, safeHarborCents: Long, lastOdometerTenths: Long) {
        withContext(Dispatchers.IO) {
            context.quarterSetDataStore.edit {
                it[Keys.widgetNextDueLabel] = dueLabel
                it[Keys.widgetSafeHarborCents] = safeHarborCents
                it[Keys.widgetLastOdometerTenths] = lastOdometerTenths
            }
        }
    }
}
