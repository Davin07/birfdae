package com.birthdayreminder.ui.screens

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.birthdayreminder.HiltTestActivity
import com.birthdayreminder.data.settings.SettingsRepository
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * The accent picker: three choices, one stored selection, and a live preview.
 * The selected tick is an overlay, so choosing an accent must not move a card.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AppearanceScreenTest {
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
    fun threeAccentCardsRenderWithAquaSelected() {
        setAppearanceContent()

        composeTestRule.onNodeWithText("Appearance").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Aqua accent").assertIsSelected()
        composeTestRule.onNodeWithContentDescription("Rose accent").assertIsNotSelected()
        composeTestRule.onNodeWithContentDescription("Jade accent").assertIsNotSelected()
    }

    @Test
    fun tappingRoseAppliesItWithoutMovingTheCard() {
        setAppearanceContent()
        val before = composeTestRule.onNodeWithContentDescription("Rose accent").getUnclippedBoundsInRoot()

        composeTestRule.onNodeWithContentDescription("Rose accent").performClick()

        composeTestRule.waitUntil(5_000) {
            composeTestRule.onAllNodesWithText("ROSE · PINK / LILAC / INDIGO")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithContentDescription("Rose accent").assertIsSelected()
        assertEquals(before, composeTestRule.onNodeWithContentDescription("Rose accent").getUnclippedBoundsInRoot())
        composeTestRule.onNodeWithText("ROSE · PINK / LILAC / INDIGO").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backReturnsWithoutChangingTheAccent() {
        var backPressed = false
        setAppearanceContent(onNavigateBack = { backPressed = true })

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertTrue(backPressed)
        composeTestRule.onNodeWithContentDescription("Aqua accent").assertIsSelected()
    }

    private fun setAppearanceContent(onNavigateBack: () -> Unit = {}) {
        composeTestRule.setContent {
            val accent by settingsRepository.accent.collectAsState(initial = BdAccent.Aqua)
            BdTheme(accent = accent) {
                AppearanceScreen(onNavigateBack = onNavigateBack)
            }
        }
    }
}
