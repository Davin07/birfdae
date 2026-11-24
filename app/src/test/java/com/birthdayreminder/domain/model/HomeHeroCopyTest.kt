package com.birthdayreminder.domain.model

import com.birthdayreminder.domain.usecase.ReminderStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/**
 * The hero is the one screen that makes a claim about the user's behaviour, so
 * these tests are mostly about what it must *not* say.
 */
class HomeHeroCopyTest {
    private val on = LocalDate.of(2026, 11, 9)

    private fun person(
        id: Long,
        name: String,
        age: Int,
        relationship: String? = null,
    ) = HeroPerson(birthdayId = id, name = name, ageTurning = age, relationship = relationship)

    private fun occasion(
        days: Int = 5,
        advance: Int = 1,
    ) = HeroOccasion(
        nextOccurrence = on.plusDays(days.toLong()),
        daysUntil = days,
        advanceDays = advance,
    )

    private fun streak(
        name: String = "Amma",
        streakYears: Int = 11,
        trackedYears: Int = 11,
        sharedYears: Int = 0,
        firstTrackedYear: Int = 2015,
    ) = ReminderStreak(
        birthdayId = 1,
        name = name,
        streakYears = streakYears,
        trackedYears = trackedYears,
        sharedYears = sharedYears,
        firstTrackedYear = firstTrackedYear,
    )

    @Test
    fun `no birthdays means no hero, rather than an empty shell`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = emptyList(),
                nextUp = null,
                streak = null,
                occasion = occasion(),
                on = on,
            )

        assertNull("A hero with nobody in it is worse than none", hero)
    }

    @Test
    fun `a birthday today is the TODAY eyebrow and the age is the numeral`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55)),
                nextUp = null,
                streak = null,
                occasion = occasion(days = 0),
                on = on,
            )

        assertEquals("TODAY", hero?.eyebrow)
        assertEquals("Amma", hero?.headline)
        assertEquals(55, hero?.numeralValue)
        assertEquals("today", hero?.unitLabel)
        assertEquals("Send a wish", hero?.remindLabel)
        assertTrue(hero?.isToday == true)
    }

    @Test
    fun `nothing today is NEXT BIRTHDAY and the numeral is the day count`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = emptyList(),
                nextUp = person(2, "Karthik", 33, relationship = "Friend"),
                streak = null,
                occasion = occasion(days = 12),
                on = on,
            )

        assertEquals("NEXT BIRTHDAY", hero?.eyebrow)
        assertEquals("Karthik", hero?.headline)
        assertEquals(12, hero?.numeralValue)
        assertEquals("days", hero?.unitLabel)
        assertEquals("Remind me 1 day before", hero?.remindLabel)
        assertFalse(hero!!.isToday)
        assertEquals("turns 33 · Friend", hero.subLine)
    }

    @Test
    fun `two birthdays on the same day are named together`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55), person(2, "Appa", 57)),
                nextUp = null,
                streak = null,
                occasion = occasion(days = 0),
                on = on,
            )

        assertEquals("Amma & Appa", hero?.headline)
        assertEquals("TODAY", hero?.eyebrow)
        assertEquals("turn 55 and 57", hero?.subLine)
    }

    @Test
    fun `a relationship is appended only when everyone shares it`() {
        val shared =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55, "Family"), person(2, "Appa", 57, "Family")),
                nextUp = null,
                streak = null,
                occasion = occasion(days = 0),
                on = on,
            )
        assertEquals("turn 55 and 57 · Family", shared?.subLine)

        val mixed =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55, "Family"), person(2, "Appa", 57, "Friend")),
                nextUp = null,
                streak = null,
                occasion = occasion(days = 0),
                on = on,
            )
        assertEquals("turn 55 and 57", mixed?.subLine)
    }

    @Test
    fun `a real streak is stated as a streak`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55)),
                nextUp = null,
                streak = streak(streakYears = 11, trackedYears = 11),
                occasion = occasion(days = 0),
                on = on,
            )

        assertTrue(hero!!.supportingLine.contains("remembered 11 of Amma's last 11"))
    }

    @Test
    fun `a single tracked year does not claim a streak`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55)),
                nextUp = null,
                streak = streak(streakYears = 1, trackedYears = 1, firstTrackedYear = 2026),
                occasion = occasion(days = 0),
                on = on,
            )

        assertFalse(hero!!.supportingLine.contains("remembered"))
        assertTrue(hero.supportingLine.contains("On your list since 2026"))
    }

    @Test
    fun `a broken streak is still shown honestly`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(1, "Amma", 55)),
                nextUp = null,
                streak = streak(streakYears = 4, trackedYears = 11),
                occasion = occasion(days = 0),
                on = on,
            )

        assertTrue(hero!!.supportingLine.contains("remembered 4 of Amma's last 11"))
    }

    @Test
    fun `the action is for the first person named`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = listOf(person(7, "Amma", 55), person(8, "Appa", 57)),
                nextUp = null,
                streak = null,
                occasion = occasion(days = 0),
                on = on,
            )

        assertEquals(7L, hero?.primaryBirthdayId)
    }

    @Test
    fun `lead time zero uses the on-the-day label`() {
        val hero =
            HomeHeroCopy.build(
                dueOn = emptyList(),
                nextUp = person(1, "Amma", 55),
                streak = null,
                occasion = occasion(days = 5, advance = 0),
                on = on,
            )

        assertEquals("Remind me on the day", hero?.remindLabel)
    }
}
