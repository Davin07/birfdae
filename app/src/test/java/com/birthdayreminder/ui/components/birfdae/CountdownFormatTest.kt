package com.birthdayreminder.ui.components.birfdae

import org.junit.Assert.assertEquals
import org.junit.Test

/** Locks the countdown unit and reminder lead-time labels. */
class CountdownFormatTest {
    @Test
    fun `countdown uses today day and days`() {
        assertEquals("today", countdownUnitLabel(0))
        assertEquals("day", countdownUnitLabel(1))
        assertEquals("days", countdownUnitLabel(2))
        assertEquals("days", countdownUnitLabel(365))
    }

    @Test
    fun `reminder lead label is derived and uppercase`() {
        assertEquals("7 DAYS BEFORE", reminderLeadLabel(7))
        assertEquals("1 DAY BEFORE", reminderLeadLabel(1))
        assertEquals("0 DAYS BEFORE", reminderLeadLabel(0))
    }

    @Test
    fun `compact reminder label drops the word days`() {
        assertEquals("7D BEFORE", reminderLeadLabel(7, compact = true))
        assertEquals("1D BEFORE", reminderLeadLabel(1, compact = true))
    }
}
