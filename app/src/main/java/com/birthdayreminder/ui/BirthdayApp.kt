package com.birthdayreminder.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.birthdayreminder.ui.components.birfdae.BdNavBar
import com.birthdayreminder.ui.components.birfdae.BdTab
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

    val showNav =
        route in
            setOf(
                BirthdayNavigation.HOME,
                BirthdayNavigation.BIRTHDAY_LIST,
                BirthdayNavigation.CALENDAR,
                BirthdayNavigation.NOTIFICATION_SETTINGS,
            )
    val selectedTab =
        when (route) {
            BirthdayNavigation.CALENDAR -> BdTab.Calendar
            BirthdayNavigation.NOTIFICATION_SETTINGS -> BdTab.Settings
            else -> BdTab.Birthdays
        }

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = BirthdayNavigation.HOME,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { fadeIn(tween(180)) },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(180)) },
            popExitTransition = { fadeOut(tween(180)) },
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

            composable(BirthdayNavigation.CALENDAR) {
                CalendarScreen(
                    onBirthdayClick = { birthday ->
                        navController.navigate(BirthdayNavigation.person(birthday.id))
                    },
                    onOpenAllBirthdays = {
                        navController.navigate(BirthdayNavigation.BIRTHDAY_LIST)
                    },
                )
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

            composable(
                route = BirthdayNavigation.APPEARANCE,
                enterTransition = {
                    slideInHorizontally(animationSpec = tween(300)) { it } + fadeIn(tween(300))
                },
                exitTransition = { fadeOut(tween(300)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = {
                    slideOutHorizontally(animationSpec = tween(300)) { it } + fadeOut(tween(300))
                },
            ) {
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

        if (showNav) {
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
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}
