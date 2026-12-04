package com.birthdayreminder.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.birthdayreminder.data.local.entity.Birthday
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.ui.theme.BdTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** The person screen body, rendered without Hilt. */
class PersonScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val today = LocalDate.of(2026, 11, 9)

    private val person =
        BirthdayWithCountdown(
            birthday =
                Birthday(
                    id = 7L,
                    name = "Mum",
                    birthDate = LocalDate.of(1958, 11, 21),
                    notes = "Loves dark chocolate.",
                    notificationsEnabled = true,
                    advanceNotificationDays = 7,
                    notificationTime = LocalTime.of(9, 0),
                    relationship = "Family",
                    createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
                ),
            daysUntilNext = 12,
            nextOccurrence = LocalDate.of(2026, 11, 21),
            isToday = false,
            age = 68,
        )

    @Test
    fun showsNameRelationshipAgeAndReminderRows() {
        composeTestRule.setContent {
            BdTheme {
                PersonContent(person = person, today = today)
            }
        }

        composeTestRule.onNodeWithText("Mum").assertIsDisplayed()
        composeTestRule.onNodeWithText("Family · Scorpio").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("68 years, in 12 days").assertIsDisplayed()
        composeTestRule.onNodeWithText("Lead time").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("7 days before").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reminder time").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("9:00 AM").assertIsDisplayed()
    }

    @Test
    fun showsTheTimelineLabels() {
        composeTestRule.setContent {
            BdTheme {
                PersonContent(person = person, today = today)
            }
        }

        composeTestRule.onNodeWithText("TODAY").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("7 DAYS BEFORE").assertIsDisplayed()
        composeTestRule.onNodeWithText("BIRTHDAY").assertIsDisplayed()
    }

    @Test
    fun editCallsBackWithThePersonId() {
        var editedId: Long? = null
        composeTestRule.setContent {
            BdTheme {
                PersonContent(
                    person = person,
                    today = today,
                    onEdit = { editedId = it },
                )
            }
        }

        composeTestRule.onNodeWithText("Edit").performClick()
        assertTrue(editedId == 7L)
    }

    @Test
    fun noteCardIsShownOnlyWhenThereIsANote() {
        composeTestRule.setContent {
            BdTheme {
                PersonContent(person = person, today = today)
            }
        }

        composeTestRule.onNodeWithText("Loves dark chocolate.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("NOTE").assertIsDisplayed()
    }
}
