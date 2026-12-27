package com.northfield.waxmatrix

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class WaxMatrixComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `landing deck renders turntable dial and saves preset to crate vault`() {
        composeRule.onNodeWithTag("turntable_platter_dial").assertIsDisplayed()

        composeRule.onNodeWithTag("preset_zeppelin_rl").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("verdict_title"), timeoutMillis = 5_000)
        composeRule.onNodeWithTag("verdict_title").performScrollTo().assertTextContains("First-Press Candidate")

        composeRule.onNodeWithTag("btn_save_to_crate").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("vault_total_value"), timeoutMillis = 5_000)

        composeRule.onNodeWithTag("vault_total_value").assertIsDisplayed()
        composeRule.onNodeWithTag("vault_record_counts").assertTextContains("1 LPs", substring = true)
    }

    @Test
    fun `goldmine grader applies defect deductions and pro preview switch unlocks ai scan`() {
        composeRule.onNodeWithTag("nav_grader").performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("goldmine_overall_grade"), timeoutMillis = 5_000)

        composeRule.onNodeWithTag("defect_AUDIBLE_SCRATCH").performScrollTo().performClick()
        composeRule.onNodeWithTag("goldmine_media_badge_value").assertTextContains("G+", substring = true)

        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("switch_debug_pro_preview"), timeoutMillis = 10_000)
        composeRule.mainClock.advanceTimeBy(400)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("switch_debug_pro_preview") and isOn(), timeoutMillis = 10_000)
        composeRule.onNodeWithTag("switch_debug_pro_preview").assertIsOn()
        composeRule.onNodeWithTag("btn_close_settings").performScrollTo().performClick()
        composeRule.waitUntilExactlyOneExists(hasTestTag("btn_pro_badge_text") and hasText("PRO"), timeoutMillis = 10_000)

        composeRule.onNodeWithTag("btn_pro_badge_text").assertTextContains("PRO")
    }
}
