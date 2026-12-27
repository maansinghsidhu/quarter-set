package com.northfield.quarterset

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.quarterset.ui.QuarterSetViewModel
import com.northfield.quarterset.ui.QuarterSetWorkbenchRoot
import com.northfield.quarterset.ui.theme.QuarterSetTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class QuarterSetUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun workbenchLoadsColdStartAndNavigatesAcrossAllFourDestinations() {
        val app: Application = RuntimeEnvironment.getApplication()
        val vm = QuarterSetViewModel(app)

        composeRule.setContent {
            val state = vm.uiState.collectAsStateWithLifecycle().value
            QuarterSetTheme {
                QuarterSetWorkbenchRoot(
                    state = state,
                    viewModel = vm,
                    initialQuickTrip = false,
                    initialQuickIncome = false,
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(15)
            !vm.uiState.value.isLoading
        }

        composeRule.onNodeWithTag("screen_pipeline").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_pipeline").performScrollToNode(hasTestTag("btn_load_sample"))
        composeRule.onNodeWithTag("btn_load_sample").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(20)
            vm.uiState.value.summary.grossIncomeCents > 0L
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("screen_pipeline").performScrollToNode(hasTestTag("canvas_tax_buckets"))
        composeRule.onNodeWithTag("canvas_tax_buckets").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_ledger").performClick()
        composeRule.onNodeWithTag("screen_ledger").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_office_miles").performClick()
        composeRule.onNodeWithTag("screen_office_miles").assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_home_office_floorplan").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_cpa_packet").performClick()
        composeRule.onNodeWithTag("screen_cpa_packet").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_schedule_c_csv").assertIsDisplayed()
    }
}
