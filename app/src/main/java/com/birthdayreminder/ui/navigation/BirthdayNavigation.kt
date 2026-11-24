package com.birthdayreminder.ui.navigation

/** Navigation routes for the Birthday Reminder app. */
object BirthdayNavigation {
    /** Home: the hero, overdue group and coming-up panel. */
    const val HOME = "home"

    /** All birthdays, grouped by month. */
    const val BIRTHDAY_LIST = "birthday_list"

    const val CALENDAR = "calendar"
    const val SEARCH = "search"
    const val ADD_EDIT_BIRTHDAY = "add_edit_birthday"
    const val NOTIFICATION_SETTINGS = "notification_settings"
    const val APPEARANCE = "appearance"
    const val BACKUP = "backup"
    const val PER_PERSON_REMINDERS = "per_person_reminders"

    /** One person's identity, age and reminder editor. */
    const val PERSON_WITH_ID = "person/{personId}"

    /**
     * @param personId the person to open
     */
    fun person(personId: Long): String = "person/$personId"

    // The shareable birthday card. This is the growth surface, so it gets its
    // own route rather than living inside the edit screen.
    const val CARD_WITH_ID = "birthday_card/{birthdayId}"

    /**
     * Builds the route to a person's shareable card.
     *
     * @param birthdayId the person whose card to show
     */
    fun createCardRoute(birthdayId: Long): String = "birthday_card/$birthdayId"

    const val ADD_EDIT_BIRTHDAY_WITH_ID = "add_edit_birthday/{birthdayId}"

    fun createAddEditBirthdayRoute(birthdayId: Long? = null): String =
        if (birthdayId != null) {
            "add_edit_birthday/$birthdayId"
        } else {
            ADD_EDIT_BIRTHDAY
        }
}
