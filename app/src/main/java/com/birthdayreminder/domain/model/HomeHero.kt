package com.birthdayreminder.domain.model

import com.birthdayreminder.domain.usecase.ReminderStreak
import java.time.LocalDate

/**
 * What the home screen's hero says, and who it is about.
 *
 * The prototype's hero was built around one sentence -- "You've remembered 11
 * of her last 11" -- which is a claim about the user's behaviour. Everything
 * here exists to make that sentence either true or absent. There is no branch
 * that produces a flattering line the data does not support, because the whole
 * point of a streak is that someone else can rely on it.
 *
 * @property people the birthdays the hero is about, never empty
 * @property eyebrow the small caps label above the headline
 * @property headline the large line, naming the people
 * @property subLine `turns 9 · Nephew`, or the shared-date variant
 * @property supportingLine the honest streak or "on your list" detail, or
 *   empty when there is no history to describe
 * @property primaryBirthdayId who the hero's action is for, which is the
 *   first of [people]
 * @property isToday whether these birthdays are actually today
 * @property occasion the next occurrence, countdown and lead time
 */
data class HomeHero(
    val people: List<HeroPerson>,
    val eyebrow: String,
    val headline: String,
    val subLine: String,
    val supportingLine: String,
    val primaryBirthdayId: Long,
    val isToday: Boolean,
    val occasion: HeroOccasion,
) {
    /** The numeral: the turning age today, otherwise the day count. */
    val numeralValue: Int
        get() = if (isToday) people.first().ageTurning else occasion.daysUntil

    /** The unit under the numeral. */
    val unitLabel: String
        get() =
            when {
                isToday -> "today"
                occasion.daysUntil == 1 -> "day"
                else -> "days"
            }

    /** The secondary action's label. */
    val remindLabel: String
        get() =
            when {
                isToday -> "Send a wish"
                occasion.advanceDays == 0 -> "Remind me on the day"
                occasion.advanceDays == 1 -> "Remind me 1 day before"
                else -> "Remind me ${occasion.advanceDays} days before"
            }

    companion object {
        const val MAX_PEOPLE = 2
    }
}

/**
 * One birthday in the hero.
 *
 * @property birthdayId the person
 * @property name their name
 * @property ageTurning the age they turn on this occurrence
 * @property relationship their stored relationship, or null
 */
data class HeroPerson(
    val birthdayId: Long,
    val name: String,
    val ageTurning: Int,
    val relationship: String? = null,
)

/**
 * The date facts the hero's countdown and reminder label need.
 *
 * @property nextOccurrence the date the hero is counting to
 * @property daysUntil whole days until [nextOccurrence]
 * @property advanceDays the primary person's lead time
 */
data class HeroOccasion(
    val nextOccurrence: LocalDate,
    val daysUntil: Int,
    val advanceDays: Int,
)

/**
 * Turns birthdays and a streak into the words the hero shows.
 *
 * Separate from the composable on purpose: every rule about what may be claimed
 * is a rule about copy, and copy is the thing most likely to drift into a lie
 * when it is written inline in a layout.
 */
object HomeHeroCopy {
    /**
     * Builds the hero for the birthdays that matter most.
     *
     * @param dueOn birthdays falling on [on], already sorted
     * @param nextUp the soonest upcoming birthday when nothing is due today
     * @param streak the streak of the person the hero is about, or null when
     *   there is no history to describe
     * @param occasion the date facts for the primary person
     * @param on the day being described
     */
    fun build(
        dueOn: List<HeroPerson>,
        nextUp: HeroPerson?,
        streak: ReminderStreak?,
        occasion: HeroOccasion,
        on: LocalDate = LocalDate.now(),
    ): HomeHero? {
        val people =
            when {
                dueOn.isNotEmpty() -> dueOn.take(HomeHero.MAX_PEOPLE)
                nextUp != null -> listOf(nextUp)
                else -> return null
            }
        val isToday = dueOn.isNotEmpty()

        return HomeHero(
            people = people,
            eyebrow =
                when {
                    isToday -> "TODAY"
                    people.size == 2 -> "TWO BIRTHDAYS"
                    else -> "NEXT BIRTHDAY"
                },
            headline = headlineFor(people),
            subLine = subLineFor(people),
            supportingLine = supportingLineFor(streak, shared = people.size > 1),
            primaryBirthdayId = people.first().birthdayId,
            isToday = isToday,
            occasion = occasion,
        )
    }

    private fun headlineFor(people: List<HeroPerson>): String = people.joinToString(" & ") { it.name }

    /**
     * `turns 9` or `turn 9 and 11`, with the relationship only when every
     * person shares it.
     */
    private fun subLineFor(people: List<HeroPerson>): String {
        val ages =
            if (people.size == 1) {
                "turns ${people[0].ageTurning}"
            } else {
                "turn ${people.map { it.ageTurning }.joinToString(" and ")}"
            }
        val relationships = people.mapNotNull { it.relationship?.takeIf(String::isNotBlank) }.toSet()
        val relationship = relationships.singleOrNull().takeIf { relationships.size == 1 }
        return if (relationship != null) "$ages · $relationship" else ages
    }

    /**
     * The honest detail line. Empty when there is no history, so the caller
     * can omit the row entirely.
     */
    private fun supportingLineFor(
        streak: ReminderStreak?,
        shared: Boolean,
    ): String =
        if (shared) {
            ""
        } else {
            when {
                streak == null -> ""
                streak.isMeaningful ->
                    "You've remembered ${streak.streakYears} of ${streak.name}'s " +
                        "last ${streak.trackedYears}."
                else -> "On your list since ${streak.addedYear}."
            }
        }
}
