package com.birthdayreminder.ui.components

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.birthdayreminder.ui.components.birfdae.BdMonthYearPickerDialog
import com.birthdayreminder.ui.theme.BdTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.YearMonth

/** Proves a decade-old month is reachable without paging the day calendar. */
class BdMonthYearPickerTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun previousDecadeThenYearAndMonthProducesTheChosenMonth() {
        var picked: YearMonth? = null
        composeTestRule.setContent {
            BdTheme {
                BdMonthYearPickerDialog(
                    initialMonth = YearMonth.of(2026, 12),
                    minYear = 1900,
                    maxYear = 2026,
                    onDismissRequest = {},
                    onConfirm = { picked = it },
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Previous decade").performClick()
        composeTestRule.onNodeWithContentDescription("2016").performClick()
        composeTestRule.onNodeWithContentDescription("March").performClick()
        composeTestRule.onNodeWithText("Show March 2016").performClick()

        composeTestRule.runOnIdle {
            assertEquals(YearMonth.of(2016, 3), picked)
        }
    }
}
