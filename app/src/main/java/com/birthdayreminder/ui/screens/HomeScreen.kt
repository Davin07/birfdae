package com.birthdayreminder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.domain.model.OverdueBirthday
import com.birthdayreminder.domain.model.listAfterAnnouncements
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdEmptyState
import com.birthdayreminder.ui.components.birfdae.BdGlassStack
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdInlineError
import com.birthdayreminder.ui.components.birfdae.BdPersonRow
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSecondaryButton
import com.birthdayreminder.ui.components.birfdae.BdSectionHeader
import com.birthdayreminder.ui.components.birfdae.BirthdayFormat
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.components.birfdae.HomeHeroSection
import com.birthdayreminder.ui.components.birfdae.HomeTopBar
import com.birthdayreminder.ui.components.birfdae.IconButtonScale
import com.birthdayreminder.ui.components.birfdae.RowDivider
import com.birthdayreminder.ui.components.birfdae.bdNavBarClearance
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.BirthdayListUiState
import com.birthdayreminder.ui.viewmodel.BirthdayListViewModel
import java.time.LocalDate

/**
 * Home: the hero, the overdue group and the first four coming-up rows.
 *
 * @param onAddBirthday opens the add flow
 * @param onOpenPerson opens a person
 * @param onOpenAllBirthdays opens the full month-grouped list
 * @param onOpenCard opens a birthday card
 * @param viewModel screen state
 */
@Composable
fun HomeScreen(
    onAddBirthday: () -> Unit,
    onOpenPerson: (Long) -> Unit,
    onOpenAllBirthdays: () -> Unit,
    onOpenCard: (Long) -> Unit,
    viewModel: BirthdayListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        uiState = uiState,
        onAddBirthday = onAddBirthday,
        onOpenPerson = onOpenPerson,
        onOpenAllBirthdays = onOpenAllBirthdays,
        onOpenCard = onOpenCard,
        onRefresh = viewModel::refresh,
        onSkip = viewModel::skipForThisYear,
        onClearError = viewModel::clearError,
    )
}

/**
 * Stateless home body.
 *
 * @param uiState current state
 * @param onAddBirthday opens the add flow
 * @param onOpenPerson opens a person
 * @param onOpenAllBirthdays opens the full list
 * @param onOpenCard opens a birthday card
 * @param onRefresh retries the load
 * @param onSkip records a skipped year
 * @param onClearError dismisses the inline error
 * @param today the reference date
 */
@Composable
fun HomeContent(
    uiState: BirthdayListUiState,
    onAddBirthday: () -> Unit = {},
    onOpenPerson: (Long) -> Unit = {},
    onOpenAllBirthdays: () -> Unit = {},
    onOpenCard: (Long) -> Unit = {},
    onRefresh: () -> Unit = {},
    onSkip: (Long) -> Unit = {},
    onClearError: () -> Unit = {},
    today: LocalDate = LocalDate.now(),
    bottomPadding: Dp? = null,
) {
    val colors = LocalBdColors.current
    val empty = uiState.showEmptyState
    val navClearance = bottomPadding ?: bdNavBarClearance()
    BdScreen(aurora = if (empty) BdAurora.Empty else BdAurora.Home) {
        Column(Modifier.fillMaxSize()) {
            HomeTopBar(
                today = today,
                onAddClick = onAddBirthday,
                filledAdd = !empty,
            )
            when {
                uiState.isLoading && uiState.birthdays.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            strokeWidth = 3.dp,
                            color = colors.accent,
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Loading birthdays…", style = BdType.body, color = colors.muted)
                    }
                }

                uiState.hasError && uiState.birthdays.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text("Something went wrong", style = BdType.addTitle, color = colors.ink)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            uiState.errorMessage ?: "Please try again.",
                            style = BdType.body,
                            color = colors.muted,
                        )
                        Spacer(Modifier.height(16.dp))
                        BdSecondaryButton(text = "Try again", onClick = onRefresh)
                    }
                }

                empty -> {
                    Box(
                        Modifier.weight(1f).fillMaxWidth().padding(bottom = navClearance),
                        contentAlignment = Alignment.Center,
                    ) {
                        BdEmptyState(
                            count = 0,
                            title = "No birthdays yet",
                            body = BirthdayFormat.EMPTY_BODY,
                            actionLabel = "Add a birthday",
                            onAction = onAddBirthday,
                        )
                    }
                }

                else -> {
                    val heroIds =
                        remember(uiState.hero) {
                            uiState.hero?.people?.map { it.birthdayId }?.toSet().orEmpty()
                        }
                    val overdueIds =
                        remember(uiState.overdue) {
                            uiState.overdue.map { it.id }.toSet()
                        }
                    val upcoming =
                        remember(uiState.birthdays, heroIds, overdueIds) {
                            listAfterAnnouncements(uiState.birthdays, heroIds, overdueIds)
                                .take(4)
                        }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = navClearance),
                    ) {
                        if (uiState.errorResult != null) {
                            item(key = "error") {
                                Box(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                                    BdInlineError(
                                        title = "Something went wrong",
                                        message = uiState.errorMessage ?: "Please try again.",
                                        onDismiss = onClearError,
                                    )
                                }
                            }
                        }

                        if (uiState.overdue.isNotEmpty()) {
                            item(key = "overdue-label") {
                                Text(
                                    text = "OVERDUE",
                                    style = BdType.capsLabel,
                                    color = colors.urgent,
                                    modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 8.dp),
                                )
                            }
                            item(key = "overdue-panel") {
                                OverduePanel(
                                    overdue = uiState.overdue,
                                    onOpenPerson = onOpenPerson,
                                    onOpenCard = onOpenCard,
                                    onSkip = onSkip,
                                )
                            }
                        }

                        uiState.hero?.let { hero ->
                            item(key = "hero") {
                                HomeHeroSection(
                                    hero = hero,
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    onChipClick = { onOpenPerson(hero.primaryBirthdayId) },
                                    onRemind = {
                                        if (hero.isToday) {
                                            onOpenCard(hero.primaryBirthdayId)
                                        } else {
                                            onOpenPerson(hero.primaryBirthdayId)
                                        }
                                    },
                                )
                            }
                        }

                        item(key = "coming-up-head") {
                            BdSectionHeader(
                                title = "Coming up",
                                actionLabel = "All birthdays",
                                onAction = onOpenAllBirthdays,
                            )
                        }

                        if (upcoming.isNotEmpty()) {
                            item(key = "coming-up-panel") {
                                Box(Modifier.padding(start = 18.dp, end = 18.dp, bottom = 10.dp)) {
                                    BdGlassStack {
                                        Column {
                                            upcoming.forEachIndexed { index, birthday ->
                                                ComingUpRow(
                                                    birthday = birthday,
                                                    onClick = { onOpenPerson(birthday.id) },
                                                )
                                                if (index != upcoming.lastIndex) {
                                                    RowDivider()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComingUpRow(
    birthday: BirthdayWithCountdown,
    onClick: () -> Unit,
) {
    BdPersonRow(
        name = birthday.name,
        meta = BirthdayFormat.meta(birthday.birthday.relationship, birthday.age),
        countdown = birthday.daysUntilNext,
        chipTop = BirthdayFormat.chipTop(birthday.nextOccurrence, ChipScale.Row),
        chipDay = birthday.nextOccurrence.dayOfMonth,
        onClick = onClick,
        dateDescription = BirthdayFormat.shortDay(birthday.nextOccurrence),
    )
}

@Composable
private fun OverduePanel(
    overdue: List<OverdueBirthday>,
    onOpenPerson: (Long) -> Unit,
    onOpenCard: (Long) -> Unit,
    onSkip: (Long) -> Unit,
) {
    Box(Modifier.padding(horizontal = 18.dp)) {
        BdGlassStack {
            Column {
                overdue.forEachIndexed { index, item ->
                    OverdueRow(
                        overdue = item,
                        onOpenPerson = { onOpenPerson(item.id) },
                        onOpenCard = { onOpenCard(item.id) },
                        onSkip = { onSkip(item.id) },
                        showDivider = index != 0,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverdueRow(
    overdue: OverdueBirthday,
    onOpenPerson: () -> Unit,
    onOpenCard: () -> Unit,
    onSkip: () -> Unit,
    showDivider: Boolean,
) {
    var menu by remember { mutableStateOf(false) }
    Column {
        if (showDivider) {
            RowDivider()
        }
        Box {
            BdPersonRow(
                name = overdue.name,
                meta = BirthdayFormat.overdueMeta(overdue),
                countdown = overdue.daysOverdue,
                chipTop = BirthdayFormat.chipTop(overdue.occurredOn, ChipScale.Hero),
                chipDay = overdue.occurredOn.dayOfMonth,
                onClick = onOpenPerson,
                late = overdue.daysOverdue,
                dateDescription = BirthdayFormat.shortDay(overdue.occurredOn),
                showChevron = false,
                trailing = {
                    BdIconButton(
                        onClick = { menu = true },
                        icon = BdIcon.More,
                        contentDescription = "Overdue actions for ${overdue.name}",
                        size = IconButtonScale.Small,
                    )
                },
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Send a belated wish") },
                    onClick = {
                        menu = false
                        onOpenCard()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Not this year") },
                    onClick = {
                        menu = false
                        onSkip()
                    },
                )
            }
        }
    }
}
