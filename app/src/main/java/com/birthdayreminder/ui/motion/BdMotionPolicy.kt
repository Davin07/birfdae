package com.birthdayreminder.ui.motion

import com.birthdayreminder.ui.navigation.BirthdayNavigation

/** Which transition family a destination pair uses. */
enum class BdTransitionKind {
    /** Bottom-bar destinations: crossfade and a small depth lift, never a lateral push. */
    Tab,

    /** Pushed destinations: a short shared-axis slide with the page settling in. */
    Detail,
}

/** Destinations that keep the bottom bar visible. */
val BdTabRoutes: Set<String> =
    setOf(
        BirthdayNavigation.HOME,
        BirthdayNavigation.BIRTHDAY_LIST,
        BirthdayNavigation.CALENDAR,
        BirthdayNavigation.NOTIFICATION_SETTINGS,
    )

/**
 * Chooses the transition family from the two routes in a navigation change.
 *
 * A tab change must not look like a push: both routes are bar destinations, so
 * they crossfade and lift instead of sliding sideways. Every other change is a
 * detail push, including a push from a tab and the matching pop.
 *
 * @param initialRoute the route being left, or null for the first destination
 * @param targetRoute the route being entered, or null while a destination exits
 * @return the transition family for this pair
 */
fun transitionKind(
    initialRoute: String?,
    targetRoute: String?,
): BdTransitionKind =
    if (initialRoute in BdTabRoutes && targetRoute in BdTabRoutes) {
        BdTransitionKind.Tab
    } else {
        BdTransitionKind.Detail
    }
