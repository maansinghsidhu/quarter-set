package com.northfield.quarterset

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.quarterset.ui.QuarterSetViewModel
import com.northfield.quarterset.ui.QuarterSetWorkbenchRoot
import com.northfield.quarterset.ui.theme.QuarterSetTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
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

        composeRule.onNodeWithTag("screen_pipeline").assertIsDisplayed()
        composeRule.onNodeWithTag("canvas_tax_buckets").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_load_sample").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            vm.uiState.value.summary.grossIncomeCents > 0L
        }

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
