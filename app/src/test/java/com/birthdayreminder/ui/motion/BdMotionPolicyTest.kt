package com.birthdayreminder.ui.motion

import com.birthdayreminder.ui.navigation.BirthdayNavigation
import org.junit.Assert.assertEquals
import org.junit.Test

class BdMotionPolicyTest {
    @Test
    fun `all bottom bar destinations are tab routes`() {
        assertEquals(
            setOf(
                BirthdayNavigation.HOME,
                BirthdayNavigation.BIRTHDAY_LIST,
                BirthdayNavigation.CALENDAR,
                BirthdayNavigation.NOTIFICATION_SETTINGS,
            ),
            BdTabRoutes,
        )
    }

    @Test
    fun `tab to tab uses the tab transition`() {
        assertEquals(
            BdTransitionKind.Tab,
            transitionKind(BirthdayNavigation.HOME, BirthdayNavigation.CALENDAR),
        )
        assertEquals(
            BdTransitionKind.Tab,
            transitionKind(BirthdayNavigation.NOTIFICATION_SETTINGS, BirthdayNavigation.BIRTHDAY_LIST),
        )
    }

    @Test
    fun `a pushed detail uses the detail transition`() {
        assertEquals(
            BdTransitionKind.Detail,
            transitionKind(BirthdayNavigation.HOME, BirthdayNavigation.PERSON_WITH_ID),
        )
        assertEquals(
            BdTransitionKind.Detail,
            transitionKind(BirthdayNavigation.CALENDAR, BirthdayNavigation.PERSON_WITH_ID),
        )
    }

    @Test
    fun `returning from a detail is still a detail transition`() {
        assertEquals(
            BdTransitionKind.Detail,
            transitionKind(BirthdayNavigation.PERSON_WITH_ID, BirthdayNavigation.HOME),
        )
    }

    @Test
    fun `an absent route falls back to the detail transition`() {
        assertEquals(BdTransitionKind.Detail, transitionKind(null, BirthdayNavigation.HOME))
        assertEquals(BdTransitionKind.Detail, transitionKind(BirthdayNavigation.HOME, null))
    }
}
