package com.birthdayreminder.ui.components.birfdae

import com.birthdayreminder.domain.model.OverdueBirthday
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** The date, count and reminder strings the new screens share. */
object BirthdayFormat {
    /** The Home/list empty body, exact per DESIGN_SYSTEM §4.7. */
    const val EMPTY_BODY =
        "Add the first one and we’ll remind you in time — on the day, or up to two weeks before."

    private val heroDateFormat = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)
    private val capsDateFormat = DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)
    private val longDayFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)
    private val shortDayFormat = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
    private val timeFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)

    /** `Sat 14 Nov`. */
    fun heroDate(date: LocalDate): String = heroDateFormat.format(date)

    /** `MON 9 NOV`. */
    fun capsDate(date: LocalDate): String = capsDateFormat.format(date).uppercase(Locale.ENGLISH)

    /** `SATURDAY, 21 NOVEMBER`. */
    fun longDay(date: LocalDate): String = longDayFormat.format(date).uppercase(Locale.ENGLISH)

    /** `12 August`. */
    fun shortDay(date: LocalDate): String = shortDayFormat.format(date)

    /** Month chip label: `NOV` on home/person, `SAT` in the list. */
    fun chipTop(
        date: LocalDate,
        scale: ChipScale,
    ): String = chipMonthLabel(date, scale)

    /** `Family · turns 68`, or `turns 68` when no relationship is stored. */
    fun meta(
        relationship: String?,
        age: Int,
    ): String = if (relationship.isNullOrBlank()) "turns $age" else "$relationship · turns $age"

    /** `Turned 41 · 12 August`. */
    fun overdueMeta(overdue: OverdueBirthday): String = "Turned ${overdue.ageTurned} · ${shortDay(overdue.occurredOn)}"

    /** `1 PERSON` / `8 PEOPLE`. */
    fun peopleCount(count: Int): String = if (count == 1) "1 PERSON" else "$count PEOPLE"

    /** `On the day`, `1 day before`, `7 days before`. */
    fun leadLabel(days: Int): String =
        when (days) {
            0 -> "On the day"
            1 -> "1 day before"
            else -> "$days days before"
        }

    /** `9:00 AM`. */
    fun timeLabel(time: LocalTime): String = timeFormat.format(time)

    /** `14 November, 9:00 AM · 7 days before`, dropping the lead clause at 0. */
    fun reminderFooter(
        date: LocalDate,
        time: LocalTime,
        leadDays: Int,
    ): String {
        val base = "${shortDay(date)}, ${timeLabel(time)}"
        return if (leadDays > 0) "$base · ${leadLabel(leadDays)}" else base
    }

    /** `5 days to go`, `1 day to go`, `Today`. */
    fun countdownAnnouncement(days: Int): String =
        when (days) {
            0 -> "Today"
            1 -> "1 day to go"
            else -> "$days days to go"
        }
}
