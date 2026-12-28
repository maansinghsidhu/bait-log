package com.northfield.baitlog

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class BaitLogUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun dropPinAndCycleStationStatusPersistsOnWorkspace() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_station_pill_S-04").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_site_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_perimeter_canvas").assertIsDisplayed()

        composeRule.onNodeWithTag("tag_btn_drop_pin").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_station_pill_S-05").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_station_pill_S-05").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_btn_cycle_selected_station").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Station S-05 · Partial Feed").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun calculateTankMixAndLogEpaTreatmentAppearsInLogbook() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Oakridge Warehouse").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("tag_dose_drawer_handle").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_dose_drawer_handle").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_btn_log_treatment").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_preset_termiticide_trench").performScrollTo().performClick()
        composeRule.onNodeWithTag("tag_btn_log_treatment").performScrollTo().performClick()
        composeRule.onNodeWithTag("tag_dose_drawer_handle").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tag_btn_logbook").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_sheet_logbook").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_log_item_0").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_log_item_0").assertIsDisplayed()
    }

    @Test
    fun proPreviewSwitchUnlocksAiScannerSampleExtraction() {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_btn_settings").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_btn_settings").performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_switch_pro_preview")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.advanceTimeBy(300)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_pro_active_badge").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_btn_close_settings")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_sheet_settings").fetchSemanticsNodes().isEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tag_btn_ai_scan").performClick()
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_sheet_ai_scanner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_btn_sample_label").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_btn_sample_label")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_btn_apply_ai").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_btn_apply_ai").performScrollTo().assertIsDisplayed()
    }
}
