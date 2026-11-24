package com.birthdayreminder.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.birthdayreminder.data.local.entity.Birthday
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.domain.model.OverdueBirthday
import com.birthdayreminder.ui.theme.BdTheme
import com.birthdayreminder.ui.viewmodel.BirthdayListUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Home and All birthdays are stateless below their ViewModels, so these tests
 * render the bodies directly and do not need Hilt.
 */
class BirthdayListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val today = LocalDate.of(2026, 11, 9)

    @Test
    fun homeEmptyState_usesTheNewCopy() {
        composeTestRule.setContent {
            BdTheme {
                HomeContent(
                    uiState = BirthdayListUiState(birthdays = emptyList(), isLoading = false),
                    today = today,
                    bottomPadding = 0.dp,
                )
            }
        }

        composeTestRule.onNodeWithText("No birthdays yet").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("Add the first one and we’ll remind you in time — on the day, or up to two weeks before.")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Add a birthday").assertIsDisplayed()
    }

    @Test
    fun homeEmptyState_ctaCallsAdd() {
        var added = false
        composeTestRule.setContent {
            BdTheme {
                HomeContent(
                    uiState = BirthdayListUiState(birthdays = emptyList(), isLoading = false),
                    today = today,
                    onAddBirthday = { added = true },
                    bottomPadding = 0.dp,
                )
            }
        }

        composeTestRule.onNodeWithText("Add a birthday").performClick()
        assertTrue(added)
    }

    @Test
    fun homeOverdueGroup_showsTheLateCount() {
        val late = overdue("Late Person", daysOverdue = 3)
        composeTestRule.setContent {
            BdTheme {
                HomeContent(
                    uiState =
                        BirthdayListUiState(
                            birthdays = listOf(mockBirthday("Late Person", 250, id = 1L)),
                            overdue = listOf(late),
                            isLoading = false,
                        ),
                    today = today,
                )
            }
        }

        composeTestRule.onNodeWithText("OVERDUE").assertIsDisplayed()
        composeTestRule.onNodeWithText("Late Person").assertIsDisplayed()
        composeTestRule.onNodeWithText("DAYS LATE").assertIsDisplayed()
    }

    @Test
    fun homeComingUp_showsAnUpcomingPerson() {
        composeTestRule.setContent {
            BdTheme {
                HomeContent(
                    uiState =
                        BirthdayListUiState(
                            birthdays = listOf(mockBirthday("Mum", 12)),
                            isLoading = false,
                        ),
                    today = today,
                )
            }
        }

        composeTestRule.onNodeWithText("Coming up").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Mum, 21 November, turns 68, 12 days")
            .assertIsDisplayed()
    }

    @Test
    fun listShowsPageTitleMonthHeaderAndRow() {
        composeTestRule.setContent {
            BdTheme {
                BirthdayListContent(
                    uiState =
                        BirthdayListUiState(
                            birthdays = listOf(mockBirthday("Mum", 12)),
                            isLoading = false,
                        ),
                )
            }
        }

        composeTestRule.onNodeWithText("Birthdays").assertIsDisplayed()
        composeTestRule.onNodeWithText("NOVEMBER").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("Mum, 21 November, turns 68, 12 days")
            .assertIsDisplayed()
    }

    @Test
    fun listEmptyState_usesTheNewCopy() {
        composeTestRule.setContent {
            BdTheme {
                BirthdayListContent(
                    uiState = BirthdayListUiState(birthdays = emptyList(), isLoading = false),
                    bottomPadding = 0.dp,
                )
            }
        }

        composeTestRule.onNodeWithText("No birthdays yet").assertIsDisplayed()
    }

    private fun mockBirthday(
        name: String,
        daysUntilNext: Int,
        id: Long = 1L,
    ) = BirthdayWithCountdown(
        birthday =
            Birthday(
                id = id,
                name = name,
                birthDate = LocalDate.of(1958, 11, 21),
                notes = null,
                notificationsEnabled = true,
                advanceNotificationDays = 7,
                createdAt = LocalDateTime.of(2026, 1, 1, 9, 0),
            ),
        daysUntilNext = daysUntilNext,
        nextOccurrence = today.plusDays(daysUntilNext.toLong()),
        isToday = daysUntilNext == 0,
        age = 68,
    )

    private fun overdue(
        name: String,
        daysOverdue: Int,
    ) = OverdueBirthday(
        birthday = mockBirthday(name, 250).birthday,
        occurredOn = today.minusDays(daysOverdue.toLong()),
        daysOverdue = daysOverdue,
    )
}
