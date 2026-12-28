package com.northfield.quarterset

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.quarterset.glance.QuarterSetWidget
import com.northfield.quarterset.ui.QuarterSetViewModel
import com.northfield.quarterset.ui.QuarterSetWorkbenchRoot
import com.northfield.quarterset.ui.WorkbenchAction
import com.northfield.quarterset.ui.WorkbenchDestination
import com.northfield.quarterset.ui.theme.QuarterSetTheme

class MainActivity : ComponentActivity() {
    private val viewModel: QuarterSetViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val action = if (savedInstanceState == null) intent?.action else null
        val quickTrip = action == QuarterSetWidget.ACTION_LOG_TRIP || action == ACTION_SHORTCUT_TRIP
        val quickIncome = action == ACTION_SHORTCUT_INCOME
        if (quickTrip) {
            viewModel.onAction(WorkbenchAction.SelectDestination(WorkbenchDestination.OFFICE_MILES))
        }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            QuarterSetTheme(useDynamicColor = state.useDynamicColor) {
                QuarterSetWorkbenchRoot(
                    state = state,
                    viewModel = viewModel,
                    initialQuickTrip = quickTrip,
                    initialQuickIncome = quickIncome,
                    onShareFile = ::launchShareSheet,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    private fun launchShareSheet(uri: Uri, mimeType: String, title: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            startActivity(Intent.createChooser(shareIntent, title))
        }
    }

    companion object {
        const val ACTION_SHORTCUT_TRIP = "com.northfield.quarterset.SHORTCUT_LOG_TRIP"
        const val ACTION_SHORTCUT_INCOME = "com.northfield.quarterset.SHORTCUT_ADD_INCOME"
    }
}
