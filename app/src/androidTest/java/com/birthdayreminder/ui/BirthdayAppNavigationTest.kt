package com.birthdayreminder.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.birthdayreminder.HiltTestActivity
import com.birthdayreminder.ui.theme.BdTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Exercises the real navigation graph and the three-tab shell.
 *
 * The nav labels are uppercased visually but the accessible name is the
 * sentence-case tab label, so the assertions use content descriptions.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class BirthdayAppNavigationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun launch() {
        composeTestRule.setContent {
            BdTheme {
                BirthdayApp()
            }
        }
    }

    @Test
    fun startsOnHome_withTheThreeTabShell() {
        launch()

        composeTestRule.onNodeWithContentDescription("Add birthday").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Birthdays").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Calendar").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun searchIsNotATab() {
        launch()

        composeTestRule.onAllNodesWithContentDescription("Search").assertCountEquals(0)
    }

    @Test
    fun navigatesToCalendar_whenCalendarTabClicked() {
        launch()

        composeTestRule.onNodeWithContentDescription("Calendar").performClick()

        composeTestRule.onNodeWithContentDescription("Previous month").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Next month").assertIsDisplayed()
    }

    @Test
    fun opensTheWizard_whenTheAddButtonIsClicked() {
        launch()

        composeTestRule.onNodeWithContentDescription("Add birthday").performClick()

        composeTestRule.onNodeWithText("Add birthday").assertIsDisplayed()
        composeTestRule.onNodeWithText("STEP 1 OF 3 · IDENTITY").assertIsDisplayed()
    }

    @Test
    fun hidesTheNav_onTheWizard() {
        launch()

        composeTestRule.onNodeWithContentDescription("Add birthday").performClick()

        composeTestRule.onNodeWithContentDescription("Settings").assertDoesNotExist()
    }
}
