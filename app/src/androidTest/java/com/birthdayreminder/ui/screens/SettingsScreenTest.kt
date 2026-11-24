package com.birthdayreminder.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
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
 * The Settings tab exposes the real reminder/data rows and no Material You
 * control.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun settingsRowsAreVisible() {
        composeTestRule.setContent {
            BdTheme {
                NotificationSettingsScreen(
                    onNavigateBack = {},
                    onNavigateToPerPerson = {},
                    onNavigateToLeadTime = {},
                    onNavigateToBackup = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Birthday notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reminder time").assertIsDisplayed()
        composeTestRule.onNodeWithText("Per-person reminders").assertIsDisplayed()
        composeTestRule.onNodeWithText("Backup & restore").assertIsDisplayed()
    }

    @Test
    fun materialYouRowIsGone() {
        composeTestRule.setContent {
            BdTheme {
                NotificationSettingsScreen(
                    onNavigateBack = {},
                    onNavigateToPerPerson = {},
                    onNavigateToLeadTime = {},
                    onNavigateToBackup = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Use wallpaper colours").assertDoesNotExist()
    }
}
