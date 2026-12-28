package com.northfield.baitlog

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.baitlog.shortcuts.DynamicShortcutManager
import com.northfield.baitlog.ui.BaitLogViewModel
import com.northfield.baitlog.ui.screens.AiLabelScannerSheet
import com.northfield.baitlog.ui.screens.BaitLogWorkspaceScreen
import com.northfield.baitlog.ui.screens.ComplianceLogbookSheet
import com.northfield.baitlog.ui.screens.SettingsAndProSheet
import com.northfield.baitlog.ui.screens.SiteSwitcherDialog
import com.northfield.baitlog.ui.theme.BaitLogTheme

private enum class ActiveModalSheet {
    NONE,
    LOGBOOK,
    AI_SCANNER,
    SETTINGS,
    SITE_DIALOG,
}

class MainActivity : ComponentActivity() {

    private val viewModel: BaitLogViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        handleShortcutIntent(intent, isInitialCreate = savedInstanceState == null)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            var activeSheetName by rememberSaveable { mutableStateOf(ActiveModalSheet.NONE.name) }
            val activeSheet = runCatching { ActiveModalSheet.valueOf(activeSheetName) }
                .getOrDefault(ActiveModalSheet.NONE)

            LaunchedEffect(Unit) {
                viewModel.onResumeRefresh()
            }

            BaitLogTheme(
                useDynamicColor = uiState.preferences.useDynamicColor,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { testTagsAsResourceId = true },
                ) {
                    BaitLogWorkspaceScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onOpenLogbook = { activeSheetName = ActiveModalSheet.LOGBOOK.name },
                        onOpenAiScanner = { activeSheetName = ActiveModalSheet.AI_SCANNER.name },
                        onOpenSettings = { activeSheetName = ActiveModalSheet.SETTINGS.name },
                        onOpenSiteDialog = { activeSheetName = ActiveModalSheet.SITE_DIALOG.name },
                    )

                    when (activeSheet) {
                        ActiveModalSheet.LOGBOOK -> ComplianceLogbookSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onOpenSettingsForPro = { activeSheetName = ActiveModalSheet.SETTINGS.name },
                            onDismiss = { activeSheetName = ActiveModalSheet.NONE.name },
                        )

                        ActiveModalSheet.AI_SCANNER -> AiLabelScannerSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onOpenSettingsForPro = { activeSheetName = ActiveModalSheet.SETTINGS.name },
                            onDismiss = { activeSheetName = ActiveModalSheet.NONE.name },
                        )

                        ActiveModalSheet.SETTINGS -> SettingsAndProSheet(
                            uiState = uiState,
                            viewModel = viewModel,
                            onDismiss = { activeSheetName = ActiveModalSheet.NONE.name },
                        )

                        ActiveModalSheet.SITE_DIALOG -> SiteSwitcherDialog(
                            uiState = uiState,
                            onSelectSite = viewModel::selectSite,
                            onCreateSite = viewModel::createSite,
                            onDismiss = { activeSheetName = ActiveModalSheet.NONE.name },
                        )

                        ActiveModalSheet.NONE -> Unit
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResumeRefresh()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShortcutIntent(intent, isInitialCreate = true)
    }

    private fun handleShortcutIntent(
        intent: Intent?,
        isInitialCreate: Boolean,
    ) {
        if (!isInitialCreate) return
        val presetId = intent?.getStringExtra(DynamicShortcutManager.EXTRA_PRESET_ID)
        if (!presetId.isNullOrBlank()) {
            viewModel.applyShortcutPreset(presetId)
        }
    }
}
