package com.birthdayreminder.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.components.birfdae.BdCalendarGrid
import com.birthdayreminder.ui.theme.BdTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** Guards the 48 dp target that was clipping the 44 dp selected tile into a flat pill. */
class BdCalendarGeometryTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun selectedDayIsSquareAndUsesTheFullTouchTarget() {
        composeTestRule.setContent {
            BdTheme {
                BdCalendarGrid(
                    month = YearMonth.of(2026, 12),
                    selectedDate = LocalDate.of(2026, 12, 18),
                    today = LocalDate.of(2026, 12, 4),
                    birthdayDays = emptySet(),
                    onDateSelected = {},
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("18 December 2026, selected")
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
    }

    @Test
    fun tappingADayReportsTheDate() {
        var picked: LocalDate? = null
        composeTestRule.setContent {
            BdTheme {
                BdCalendarGrid(
                    month = YearMonth.of(2026, 12),
                    selectedDate = null,
                    today = LocalDate.of(2026, 12, 4),
                    birthdayDays = emptySet(),
                    onDateSelected = { picked = it },
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("18 December 2026").performClick()
        composeTestRule.runOnIdle {
            assertEquals(LocalDate.of(2026, 12, 18), picked)
        }
    }
}
