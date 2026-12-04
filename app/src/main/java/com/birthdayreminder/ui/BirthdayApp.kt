package com.birthdayreminder.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.birthdayreminder.ui.components.birfdae.BdMotion
import com.birthdayreminder.ui.components.birfdae.BdNavBar
import com.birthdayreminder.ui.components.birfdae.BdTab
import com.birthdayreminder.ui.motion.BdTabRoutes
import com.birthdayreminder.ui.motion.BdTransitionKind
import com.birthdayreminder.ui.motion.transitionKind
import com.birthdayreminder.ui.navigation.BirthdayNavigation
import com.birthdayreminder.ui.screens.AddEditBirthdayScreen
import com.birthdayreminder.ui.screens.AppearanceScreen
import com.birthdayreminder.ui.screens.BackupScreen
import com.birthdayreminder.ui.screens.BirthdayCardScreen
import com.birthdayreminder.ui.screens.BirthdayListScreen
import com.birthdayreminder.ui.screens.CalendarScreen
import com.birthdayreminder.ui.screens.HomeScreen
import com.birthdayreminder.ui.screens.NotificationSettingsScreen
import com.birthdayreminder.ui.screens.PerPersonReminderScreen
import com.birthdayreminder.ui.screens.PersonScreen
import com.birthdayreminder.ui.screens.SearchScreen
import com.birthdayreminder.ui.viewmodel.BirthdayCardViewModel

/**
 * The app shell: a NavHost with the 3-tab glass nav over the tab screens.
 *
 * @param navController the navigation graph
 * @param notificationBirthdayId the person a notification was tapped for
 * @param onNotificationHandled clears the consumed notification id
 */
@Composable
fun BirthdayApp(
    navController: NavHostController = rememberNavController(),
    notificationBirthdayId: Long? = null,
    onNotificationHandled: () -> Unit = {},
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val route = navBackStackEntry?.destination?.route

    LaunchedEffect(notificationBirthdayId) {
        val id = notificationBirthdayId
        if (id != null) {
            navController.navigate(BirthdayNavigation.createCardRoute(id))
            onNotificationHandled()
        }
    }

    val showNav = route in BdTabRoutes
    val selectedTab =
        when (route) {
            BirthdayNavigation.CALENDAR -> BdTab.Calendar
            BirthdayNavigation.NOTIFICATION_SETTINGS -> BdTab.Settings
            else -> BdTab.Birthdays
        }

    // Calendar is the most expensive first composition in the app. Keep the
    // real screen mounted behind the other destinations and reveal it with an
    // alpha/offset animation. Its 42-cell grid therefore composes once at
    // launch instead of on every tab visit.
    val calendarVisible = route == BirthdayNavigation.CALENDAR
    // Start fully opaque behind Home: the hidden pass warms the calendar's
    // glyphs and render layer before the user ever selects the tab.
    val calendarAlpha = remember { Animatable(1f) }
    LaunchedEffect(calendarVisible) {
        calendarAlpha.animateTo(
            targetValue = if (calendarVisible) 1f else 0f,
            animationSpec = tween(BdMotion.navTabIn, easing = BdMotion.easeOut),
        )
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val alpha = calendarAlpha.value
                        this.alpha = alpha
                        translationY = (1f - alpha) * 8.dp.toPx()
                    }
                    .pointerInput(calendarVisible) {
                        if (!calendarVisible) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    }
                    .then(
                        if (calendarVisible) {
                            Modifier
                        } else {
                            Modifier.clearAndSetSemantics { }
                        },
                    ),
        ) {
            CalendarScreen(
                onBirthdayClick = { birthday ->
                    navController.navigate(BirthdayNavigation.person(birthday.id))
                },
                onOpenAllBirthdays = {
                    navController.navigate(BirthdayNavigation.BIRTHDAY_LIST)
                },
            )
        }

        NavHost(
            navController = navController,
            startDestination = BirthdayNavigation.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                when (transitionKind(initialState.destination.route, targetState.destination.route)) {
                    BdTransitionKind.Tab -> tabEnter()
                    BdTransitionKind.Detail -> detailEnter()
                }
            },
            exitTransition = {
                when (transitionKind(initialState.destination.route, targetState.destination.route)) {
                    BdTransitionKind.Tab -> tabExit()
                    BdTransitionKind.Detail -> detailExit()
                }
            },
            popEnterTransition = {
                when (transitionKind(initialState.destination.route, targetState.destination.route)) {
                    BdTransitionKind.Tab -> tabEnter()
                    BdTransitionKind.Detail -> detailPopEnter()
                }
            },
            popExitTransition = {
                when (transitionKind(initialState.destination.route, targetState.destination.route)) {
                    BdTransitionKind.Tab -> tabExit()
                    BdTransitionKind.Detail -> detailPopExit()
                }
            },
        ) {
            composable(BirthdayNavigation.HOME) {
                HomeScreen(
                    onAddBirthday = { navController.navigate(BirthdayNavigation.ADD_EDIT_BIRTHDAY) },
                    onOpenPerson = { id -> navController.navigate(BirthdayNavigation.person(id)) },
                    onOpenAllBirthdays = { navController.navigate(BirthdayNavigation.BIRTHDAY_LIST) },
                    onOpenCard = { id -> navController.navigate(BirthdayNavigation.createCardRoute(id)) },
                )
            }

            composable(BirthdayNavigation.BIRTHDAY_LIST) {
                BirthdayListScreen(
                    onOpenPerson = { id -> navController.navigate(BirthdayNavigation.person(id)) },
                    onAddBirthday = { navController.navigate(BirthdayNavigation.ADD_EDIT_BIRTHDAY) },
                    onOpenSearch = { navController.navigate(BirthdayNavigation.SEARCH) },
                )
            }

            composable(
                route = BirthdayNavigation.PERSON_WITH_ID,
                arguments = listOf(navArgument("personId") { type = NavType.LongType }),
            ) {
                PersonScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(BirthdayNavigation.createAddEditBirthdayRoute(id)) },
                    onShareCard = { id -> navController.navigate(BirthdayNavigation.createCardRoute(id)) },
                    onDeleted = { navController.popBackStack() },
                )
            }

            composable(BirthdayNavigation.CARD_WITH_ID) { backStackEntry ->
                val vm: BirthdayCardViewModel = hiltViewModel(backStackEntry)
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                BirthdayCardScreen(
                    birthday = uiState.birthday,
                    nextOccurrence = uiState.nextOccurrence,
                    ageTurning = uiState.ageTurning,
                    senderName = uiState.senderName,
                    onNavigateBack = { navController.popBackStack() },
                    onShared = { _, year -> vm.recordShare(year) },
                )
            }

            // The visible Calendar is the persistent layer below; this route
            // owns the back-stack entry, tab selection and transition timing.
            composable(BirthdayNavigation.CALENDAR) {
                Box(Modifier.fillMaxSize())
            }

            composable(BirthdayNavigation.SEARCH) {
                SearchScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenPerson = { id -> navController.navigate(BirthdayNavigation.person(id)) },
                )
            }

            composable(BirthdayNavigation.ADD_EDIT_BIRTHDAY) {
                AddEditBirthdayScreen(
                    birthdayId = null,
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(BirthdayNavigation.ADD_EDIT_BIRTHDAY_WITH_ID) { backStackEntry ->
                val birthdayId = backStackEntry.arguments?.getString("birthdayId")?.toLongOrNull()
                AddEditBirthdayScreen(
                    birthdayId = birthdayId,
                    onNavigateBack = { navController.popBackStack() },
                )
            }

            composable(BirthdayNavigation.NOTIFICATION_SETTINGS) {
                NotificationSettingsScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToPerPerson = {
                        navController.navigate(BirthdayNavigation.PER_PERSON_REMINDERS)
                    },
                    onNavigateToLeadTime = {
                        navController.navigate(BirthdayNavigation.PER_PERSON_REMINDERS)
                    },
                    onNavigateToBackup = {
                        navController.navigate(BirthdayNavigation.BACKUP)
                    },
                    onNavigateToAppearance = {
                        navController.navigate(BirthdayNavigation.APPEARANCE)
                    },
                )
            }

            composable(BirthdayNavigation.APPEARANCE) {
                AppearanceScreen(onNavigateBack = { navController.popBackStack() })
            }

            composable(BirthdayNavigation.PER_PERSON_REMINDERS) {
                PerPersonReminderScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onOpenPerson = { personId ->
                        navController.navigate(BirthdayNavigation.person(personId))
                    },
                )
            }

            composable(BirthdayNavigation.BACKUP) {
                BackupScreen(onNavigateBack = { navController.popBackStack() })
            }
        }

        AnimatedVisibility(
            visible = showNav,
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(2f),
            enter =
                slideInVertically(
                    animationSpec = tween(BdMotion.navTabIn, easing = BdMotion.easeOut),
                    initialOffsetY = { it / 3 },
                ) + fadeIn(tween(BdMotion.navTabOut, easing = BdMotion.easeOut)),
            exit =
                slideOutVertically(
                    animationSpec = tween(BdMotion.navTabOut, easing = BdMotion.easeOut),
                    targetOffsetY = { it / 3 },
                ) + fadeOut(tween(BdMotion.navTabOut, easing = BdMotion.easeOut)),
        ) {
            BdNavBar(
                selected = selectedTab,
                onSelect = { tab ->
                    val target =
                        when (tab) {
                            BdTab.Birthdays -> BirthdayNavigation.HOME
                            BdTab.Calendar -> BirthdayNavigation.CALENDAR
                            BdTab.Settings -> BirthdayNavigation.NOTIFICATION_SETTINGS
                        }
                    navController.navigate(target) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        }
    }
}

/** A tab change lifts in from just below full size instead of sliding sideways. */
private fun tabEnter(): EnterTransition =
    fadeIn(tween(BdMotion.navTabIn, easing = BdMotion.easeOut)) +
        slideInVertically(
            animationSpec = tween(BdMotion.navTabIn, easing = BdMotion.easeOut),
            initialOffsetY = { it / 40 },
        )

/** The outgoing tab recedes a hair while its sibling lifts in. */
private fun tabExit(): ExitTransition =
    fadeOut(tween(BdMotion.navTabOut, easing = BdMotion.easeOut)) +
        slideOutVertically(
            animationSpec = tween(BdMotion.navTabOut, easing = BdMotion.easeOut),
            targetOffsetY = { -it / 50 },
        )

/** A pushed page enters with a short shared-axis slide, not a full-screen swipe. */
private fun detailEnter(): EnterTransition =
    fadeIn(tween(BdMotion.navDetailIn, easing = BdMotion.easeOut)) +
        slideInHorizontally(tween(BdMotion.navDetailIn, easing = BdMotion.easeOut)) { it / 8 } +
        scaleIn(
            initialScale = 0.985f,
            animationSpec = tween(BdMotion.navDetailIn, easing = BdMotion.easeOut),
        )

/** The page underneath stays almost still while a detail covers it. */
private fun detailExit(): ExitTransition =
    fadeOut(tween(BdMotion.navDetailOut, easing = BdMotion.easeOut)) +
        slideOutHorizontally(tween(BdMotion.navDetailOut, easing = BdMotion.easeOut)) { -it / 18 } +
        scaleOut(
            targetScale = 1.012f,
            animationSpec = tween(BdMotion.navDetailOut, easing = BdMotion.easeOut),
        )

/** A pop enters from the side the detail covered. */
private fun detailPopEnter(): EnterTransition =
    fadeIn(tween(BdMotion.navDetailIn, easing = BdMotion.easeOut)) +
        slideInHorizontally(tween(BdMotion.navDetailIn, easing = BdMotion.easeOut)) { -it / 10 }

/** A popped detail follows the finger back to the right. */
private fun detailPopExit(): ExitTransition =
    fadeOut(tween(BdMotion.navDetailOut, easing = BdMotion.easeOut)) +
        slideOutHorizontally(tween(BdMotion.navDetailOut, easing = BdMotion.easeOut)) { it / 12 }
