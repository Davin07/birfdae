package com.birthdayreminder.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshContainer
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdEmptyState
import com.birthdayreminder.ui.components.birfdae.BdGlassStack
import com.birthdayreminder.ui.components.birfdae.BdInlineError
import com.birthdayreminder.ui.components.birfdae.BdMonthHeader
import com.birthdayreminder.ui.components.birfdae.BdPersonRow
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSearchField
import com.birthdayreminder.ui.components.birfdae.BdSecondaryButton
import com.birthdayreminder.ui.components.birfdae.BirthdayFormat
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.components.birfdae.RowDensity
import com.birthdayreminder.ui.components.birfdae.RowDivider
import com.birthdayreminder.ui.components.birfdae.bdNavBarClearance
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.BirthdayListUiState
import com.birthdayreminder.ui.viewmodel.BirthdayListViewModel
import java.time.Month

/**
 * All birthdays, grouped by month.
 *
 * @param onOpenPerson opens a person
 * @param onAddBirthday opens the add flow
 * @param onOpenSearch opens search
 * @param modifier applied to the screen
 * @param viewModel screen state
 */
@Composable
fun BirthdayListScreen(
    onOpenPerson: (Long) -> Unit,
    onAddBirthday: () -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BirthdayListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BirthdayListContent(
        uiState = uiState,
        onOpenPerson = onOpenPerson,
        onAddBirthday = onAddBirthday,
        onOpenSearch = onOpenSearch,
        onRefresh = viewModel::refresh,
        onClearError = viewModel::clearError,
        modifier = modifier,
    )
}

/**
 * Stateless month-grouped list.
 *
 * @param uiState current state
 * @param onOpenPerson opens a person
 * @param onAddBirthday opens the add flow
 * @param onOpenSearch opens search
 * @param onRefresh retries the load
 * @param onClearError dismisses the inline error
 * @param modifier applied to the screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthdayListContent(
    uiState: BirthdayListUiState,
    onOpenPerson: (Long) -> Unit = {},
    onAddBirthday: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onClearError: () -> Unit = {},
    modifier: Modifier = Modifier,
    bottomPadding: Dp? = null,
) {
    val colors = LocalBdColors.current
    val pullRefreshState = rememberPullToRefreshState()
    val navClearance = bottomPadding ?: bdNavBarClearance()

    LaunchedEffect(uiState.isRefreshing) {
        if (uiState.isRefreshing) {
            pullRefreshState.startRefresh()
        } else {
            pullRefreshState.endRefresh()
        }
    }
    LaunchedEffect(pullRefreshState.isRefreshing) {
        if (pullRefreshState.isRefreshing) {
            onRefresh()
        }
    }

    BdScreen(aurora = BdAurora.List, modifier = modifier) {
        Box(Modifier.fillMaxSize().nestedScroll(pullRefreshState.nestedScrollConnection)) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Text("Birthdays", style = BdType.pageTitle, color = colors.ink)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = BirthdayFormat.peopleCount(uiState.birthdays.size),
                        style = BdType.capsLabel.copy(letterSpacing = 0.18.em),
                        color = colors.accent,
                        modifier = Modifier.padding(bottom = 4.dp),
                        maxLines = 1,
                    )
                }
                BdSearchField(
                    query = "",
                    onQueryChange = {},
                    readOnly = true,
                    onClick = onOpenSearch,
                )

                when {
                    uiState.isLoading && uiState.birthdays.isEmpty() -> {
                        LoadingSkeleton(Modifier.fillMaxSize())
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

                    uiState.showEmptyState -> {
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
                        Column(Modifier.fillMaxSize()) {
                            if (uiState.errorResult != null) {
                                Box(Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp)) {
                                    BdInlineError(
                                        title = "Something went wrong",
                                        message = uiState.errorMessage ?: "Please try again.",
                                        onDismiss = onClearError,
                                    )
                                }
                            }
                            MonthList(
                                birthdays = uiState.birthdays,
                                onOpenPerson = onOpenPerson,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (pullRefreshState.progress > 0f || pullRefreshState.isRefreshing) {
                PullToRefreshContainer(
                    state = pullRefreshState,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun MonthList(
    birthdays: List<BirthdayWithCountdown>,
    onOpenPerson: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = birthdays.groupBy { it.nextOccurrence.month }
    LazyColumn(
        modifier = modifier,
        contentPadding =
            PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 12.dp,
                bottom = bdNavBarClearance(),
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        groups.entries.forEachIndexed { index, (month, people) ->
            item(key = "month-${month.name}") {
                MonthGroup(
                    month = month,
                    people = people,
                    isFirst = index == 0,
                    onOpenPerson = onOpenPerson,
                )
            }
        }
    }
}

@Composable
private fun MonthGroup(
    month: Month,
    people: List<BirthdayWithCountdown>,
    isFirst: Boolean,
    onOpenPerson: (Long) -> Unit,
) {
    Column {
        BdMonthHeader(month = month, count = people.size, isFirst = isFirst)
        Spacer(Modifier.height(6.dp))
        BdGlassStack {
            Column {
                people.forEachIndexed { index, birthday ->
                    BdPersonRow(
                        name = birthday.name,
                        meta = BirthdayFormat.meta(birthday.birthday.relationship, birthday.age),
                        countdown = birthday.daysUntilNext,
                        chipTop = BirthdayFormat.chipTop(birthday.nextOccurrence, ChipScale.Row),
                        chipDay = birthday.nextOccurrence.dayOfMonth,
                        onClick = { onOpenPerson(birthday.id) },
                        density = RowDensity.List,
                        dateDescription = BirthdayFormat.shortDay(birthday.nextOccurrence),
                    )
                    if (index != people.lastIndex) {
                        RowDivider()
                    }
                }
            }
        }
    }
}

/** 6 static skeleton rows while the first load is in flight. */
@Composable
private fun LoadingSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(6) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f)),
            )
        }
    }
}
