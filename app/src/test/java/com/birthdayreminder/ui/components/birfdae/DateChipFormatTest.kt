package com.birthdayreminder.ui.components.birfdae

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

/**
 * Locks the date-chip labels.
 *
 * The chip is the anchor of the whole system, so its two strings must not
 * drift: weekday in the chronological list, month on the hero and person, and
 * the day never padded.
 */
class DateChipFormatTest {
    @Test
    fun `row chips use the weekday and other scales use the month`() {
        val date = LocalDate.of(2026, 11, 14)

        assertEquals("SAT", chipMonthLabel(date, ChipScale.Row))
        assertEquals("NOV", chipMonthLabel(date, ChipScale.Hero))
        assertEquals("NOV", chipMonthLabel(date, ChipScale.Person))
    }

    @Test
    fun `day labels never carry a leading zero`() {
        assertEquals("1", chipDayLabel(LocalDate.of(2026, 3, 1)))
        assertEquals("14", chipDayLabel(LocalDate.of(2026, 11, 14)))
        assertEquals("31", chipDayLabel(LocalDate.of(2026, 12, 31)))
    }

    @Test
    fun `year-end labels stay uppercase`() {
        val date = LocalDate.of(2026, 12, 31)

        assertEquals("THU", chipMonthLabel(date, ChipScale.Row))
        assertEquals("DEC", chipMonthLabel(date, ChipScale.Hero))
    }
}
