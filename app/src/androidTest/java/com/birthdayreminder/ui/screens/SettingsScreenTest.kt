package com.birthdayreminder.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.birthdayreminder.HiltTestActivity
import com.birthdayreminder.data.settings.SettingsRepository
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * The Settings tab exposes the real reminder/data/appearance rows and no
 * Material You control.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @Inject lateinit var settingsRepository: SettingsRepository

    @Before
    fun setUp() {
        hiltRule.inject()
        runBlocking { settingsRepository.setAccent(BdAccent.Aqua) }
    }

    @After
    fun tearDown() {
        runBlocking { settingsRepository.setAccent(BdAccent.Aqua) }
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
                    onNavigateToAppearance = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Birthday notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reminder time").assertIsDisplayed()
        composeTestRule.onNodeWithText("Per-person reminders").assertIsDisplayed()
        composeTestRule.onNodeWithText("Backup & restore").assertIsDisplayed()
        composeTestRule.onNodeWithText("Appearance").assertIsDisplayed()
    }

    @Test
    fun appearanceRowOpensThePicker() {
        var opened = false

        composeTestRule.setContent {
            BdTheme {
                NotificationSettingsScreen(
                    onNavigateBack = {},
                    onNavigateToPerPerson = {},
                    onNavigateToLeadTime = {},
                    onNavigateToBackup = {},
                    onNavigateToAppearance = { opened = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Appearance").performClick()
        assertTrue(opened)
    }

    @Test
    fun appearanceRowShowsTheStoredAccent() {
        runBlocking { settingsRepository.setAccent(BdAccent.Rose) }

        composeTestRule.setContent {
            BdTheme {
                NotificationSettingsScreen(
                    onNavigateBack = {},
                    onNavigateToPerPerson = {},
                    onNavigateToLeadTime = {},
                    onNavigateToBackup = {},
                    onNavigateToAppearance = {},
                )
            }
        }

        composeTestRule.waitUntil(5_000) {
            composeTestRule.onAllNodesWithText("Rose").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Rose").assertIsDisplayed()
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
                    onNavigateToAppearance = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Use wallpaper colours").assertDoesNotExist()
    }
}
