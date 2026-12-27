package com.northfield.waxmatrix

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WaxMatrixComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `landing deck renders turntable dial and saves preset to crate vault`() {
        composeRule.onNodeWithTag("turntable_platter_dial").assertIsDisplayed()

        composeRule.onNodeWithTag("preset_zeppelin_rl").performScrollTo().performClick()
        composeRule.onNodeWithTag("verdict_title").performScrollTo().assertTextContains("First-Press Candidate")

        composeRule.onNodeWithTag("btn_save_to_crate").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("vault_total_value").assertIsDisplayed()
        composeRule.onNodeWithTag("vault_record_counts").assertTextContains("1 LPs")
    }

    @Test
    fun `goldmine grader applies defect deductions and pro preview switch unlocks ai scan`() {
        composeRule.onNodeWithTag("nav_grader").performClick()
        composeRule.onNodeWithTag("goldmine_overall_grade").assertIsDisplayed()

        composeRule.onNodeWithTag("defect_AUDIBLE_SCRATCH").performScrollTo().performClick()
        composeRule.onNodeWithTag("goldmine_media_badge").assertTextContains("G+")

        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_close_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("btn_pro_badge").assertTextContains("PRO")
    }
}
