package com.birthdayreminder.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdCalendarCard
import com.birthdayreminder.ui.components.birfdae.BdCapsLabel
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdMonthYearPickerDialog
import com.birthdayreminder.ui.components.birfdae.BdMonthYearTitle
import com.birthdayreminder.ui.components.birfdae.BdPersonRow
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.components.birfdae.IconButtonScale
import com.birthdayreminder.ui.components.birfdae.RowDensity
import com.birthdayreminder.ui.components.birfdae.bdNavBarClearance
import com.birthdayreminder.ui.components.birfdae.chipDayLabel
import com.birthdayreminder.ui.components.birfdae.chipMonthLabel
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.CalendarViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.MonthDay
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

private const val CALENDAR_PAGE_OFFSET = 1000
private const val CALENDAR_PAGE_COUNT = 2001

/**
 * Month calendar with per-day markers, a selected-day card and the month list.
 *
 * @param viewModel screen ViewModel
 * @param onBirthdayClick opens a person
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel = hiltViewModel(),
    onBirthdayClick: (BirthdayWithCountdown) -> Unit = {},
    onOpenAllBirthdays: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalBdColors.current
    val today = LocalDate.now()
    val todayMonth = remember { YearMonth.from(today) }
    val scope = rememberCoroutineScope()
    var showJump by remember { mutableStateOf(false) }
    val pagerState =
        rememberPagerState(
            initialPage = CALENDAR_PAGE_OFFSET,
            pageCount = { CALENDAR_PAGE_COUNT },
        )
    LaunchedEffect(pagerState.currentPage) {
        val target = todayMonth.plusMonths((pagerState.currentPage - CALENDAR_PAGE_OFFSET).toLong())
        viewModel.navigateToMonth(target)
    }
    LaunchedEffect(uiState.currentMonth) {
        val target =
            CALENDAR_PAGE_OFFSET +
                ChronoUnit.MONTHS.between(todayMonth, uiState.currentMonth).toInt()
        if (!pagerState.isScrollInProgress && pagerState.currentPage != target) {
            pagerState.scrollToPage(target)
        }
    }
    val month = uiState.currentMonth
    val monthBirthdays =
        remember(month, uiState.allBirthdays) {
            uiState.allBirthdays
                .filter { occursInMonth(it, month) }
                .sortedBy { it.birthDate.dayOfMonth }
        }
    val selected = uiState.selectedDate
    val selectedBirthdays =
        remember(selected, uiState.allBirthdays) {
            selected?.let { date -> uiState.allBirthdays.filter { occursOn(it, date) } }.orEmpty()
        }
    BdScreen(aurora = BdAurora.Calendar) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = bdNavBarClearance()),
        ) {
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdCapsLabel("Calendar", accent = true)
                    Spacer(Modifier.weight(1f))
                    BdCapsLabel(
                        text = "${monthBirthdays.size} ${if (monthBirthdays.size == 1) "birthday" else "birthdays"}",
                        accent = true,
                    )
                }
            }
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdMonthYearTitle(
                        month = month.month,
                        year = month.year,
                        onJump = { showJump = true },
                    )
                    Spacer(Modifier.weight(1f))
                    BdIconButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        },
                        icon = BdIcon.ChevronLeft,
                        contentDescription = "Previous month",
                        size = IconButtonScale.Small,
                    )
                    Spacer(Modifier.width(4.dp))
                    BdIconButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        },
                        icon = BdIcon.ChevronRight,
                        contentDescription = "Next month",
                        size = IconButtonScale.Small,
                    )
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth().height(350.dp),
                ) { page ->
                    val pageMonth =
                        todayMonth.plusMonths((page - CALENDAR_PAGE_OFFSET).toLong())
                    val pageBirthdays =
                        remember(pageMonth, uiState.allBirthdays) {
                            uiState.allBirthdays
                                .filter { occursInMonth(it, pageMonth) }
                                .sortedBy { it.birthDate.dayOfMonth }
                        }
                    val pageDays =
                        remember(pageMonth, pageBirthdays) {
                            pageBirthdays.map { clampedDay(it.birthDate, pageMonth) }.toSet()
                        }
                    BdCalendarCard(
                        month = pageMonth,
                        selectedDate = selected,
                        today = today,
                        birthdayDays = pageDays,
                        onDateSelected = { date ->
                            if (date == selected) viewModel.clearSelectedDate() else viewModel.selectDate(date)
                        },
                        onPreviousMonth = {
                            scope.launch { pagerState.animateScrollToPage(page - 1) }
                        },
                        onNextMonth = {
                            scope.launch { pagerState.animateScrollToPage(page + 1) }
                        },
                        modifier = Modifier.padding(horizontal = 18.dp),
                        showHeader = false,
                    )
                }
            }
            item {
                Spacer(Modifier.height(12.dp))
                if (selected != null) {
                    OnThisDayCard(
                        date = selected,
                        birthdays = selectedBirthdays,
                        onBirthdayClick = onBirthdayClick,
                        onOpenAllBirthdays = onOpenAllBirthdays,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                } else {
                    ThisMonthCard(
                        birthdays = monthBirthdays,
                        onBirthdayClick = onBirthdayClick,
                        onOpenAllBirthdays = onOpenAllBirthdays,
                        modifier = Modifier.padding(horizontal = 18.dp),
                    )
                }
            }
            if (selected == null && monthBirthdays.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "All birthdays in ${month.month.getDisplayName(TextStyle.FULL, Locale.US)}",
                        style = BdType.capsLabel,
                        color = colors.muted,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
                items(monthBirthdays, key = { it.id }) { birthday ->
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                    ) {
                        BdPersonRow(
                            name = birthday.name,
                            meta = birthdayMeta(birthday),
                            countdown = birthday.daysUntilNext,
                            chipTop = chipMonthLabel(birthday.nextOccurrence, ChipScale.Row),
                            chipDay = birthday.nextOccurrence.dayOfMonth,
                            onClick = { onBirthdayClick(birthday) },
                            density = RowDensity.List,
                            dateDescription = chipDayLabel(birthday.nextOccurrence),
                        )
                    }
                }
            }
        }
        if (showJump) {
            BdMonthYearPickerDialog(
                initialMonth = month,
                minYear = todayMonth.minusMonths(CALENDAR_PAGE_OFFSET.toLong()).year,
                maxYear = todayMonth.plusMonths((CALENDAR_PAGE_COUNT - 1 - CALENDAR_PAGE_OFFSET).toLong()).year,
                onDismissRequest = { showJump = false },
                onConfirm = {
                    viewModel.navigateToMonth(it)
                    showJump = false
                },
            )
        }
    }
}

@Composable
private fun OnThisDayCard(
    date: LocalDate,
    birthdays: List<BirthdayWithCountdown>,
    onBirthdayClick: (BirthdayWithCountdown) -> Unit,
    onOpenAllBirthdays: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val shown = birthdays.take(3)
    val extra = birthdays.size - shown.size
    BdGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BdCapsLabel(
                    text = "On this day · ${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.SHORT, Locale.US)}",
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${birthdays.size} ${if (birthdays.size == 1) "birthday" else "birthdays"}",
                    style = BdType.capsLabel,
                    color = colors.accent,
                )
            }
            Spacer(Modifier.height(6.dp))
            if (shown.isEmpty()) {
                Text(
                    text = "No birthdays on this day.",
                    style = BdType.body,
                    color = colors.muted,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            } else {
                shown.forEach { birthday ->
                    BdPersonRow(
                        name = birthday.name,
                        meta = birthdayMeta(birthday),
                        countdown = birthday.daysUntilNext,
                        chipTop = chipMonthLabel(birthday.nextOccurrence, ChipScale.Hero),
                        chipDay = birthday.nextOccurrence.dayOfMonth,
                        onClick = { onBirthdayClick(birthday) },
                        density = RowDensity.Panel,
                    )
                }
            }
            if (extra > 0) {
                Text(
                    text = "+$extra more",
                    style = BdType.linkLabel,
                    color = colors.accent,
                    modifier =
                        Modifier
                            .clickable(onClick = onOpenAllBirthdays)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun ThisMonthCard(
    birthdays: List<BirthdayWithCountdown>,
    onBirthdayClick: (BirthdayWithCountdown) -> Unit,
    onOpenAllBirthdays: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    BdGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BdCapsLabel("This month")
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${birthdays.size} ${if (birthdays.size == 1) "birthday" else "birthdays"}",
                    style = BdType.capsLabel,
                    color = colors.accent,
                )
            }
            Spacer(Modifier.height(10.dp))
            if (birthdays.isEmpty()) {
                Text(
                    text = "No birthdays this month.",
                    style = BdType.body,
                    color = colors.muted,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    birthdays.take(3).forEach { birthday ->
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .semantics(mergeDescendants = true) {
                                        val monthName =
                                            birthday.birthDate.month.getDisplayName(TextStyle.FULL, Locale.US)
                                        contentDescription =
                                            "${birthday.name}, ${birthday.birthDate.dayOfMonth} $monthName"
                                        role = Role.Button
                                    }
                                    .clickable { onBirthdayClick(birthday) }
                                    .padding(vertical = 6.dp),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = birthday.birthDate.dayOfMonth.toString(),
                                    style = BdType.numeralTurning.copy(fontSize = 22.sp),
                                    color = colors.ink,
                                )
                                Text(
                                    text = "${birthday.name} · ${birthday.age}",
                                    style = BdType.body.copy(fontSize = 11.sp),
                                    color = colors.muted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    if (birthdays.size < 3) {
                        repeat(3 - birthdays.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                if (birthdays.size > 3) {
                    Text(
                        text = "+${birthdays.size - 3} more",
                        style = BdType.linkLabel,
                        color = colors.accent,
                        modifier =
                            Modifier
                                .clickable(onClick = onOpenAllBirthdays)
                                .padding(top = 4.dp),
                    )
                }
            }
        }
    }
}

private fun birthdayMeta(birthday: BirthdayWithCountdown): String {
    val relationship = birthday.birthday.relationship?.takeIf { it.isNotBlank() }
    val turns = "turns ${birthday.age}"
    return if (relationship == null) turns else "$relationship · $turns"
}

private fun occursInMonth(
    birthday: BirthdayWithCountdown,
    month: YearMonth,
): Boolean = birthday.birthDate.monthValue == month.monthValue

private fun occursOn(
    birthday: BirthdayWithCountdown,
    date: LocalDate,
): Boolean {
    val month = YearMonth.from(date)
    return occursInMonth(birthday, month) && clampedDay(birthday.birthDate, month) == date.dayOfMonth
}

private fun clampedDay(
    birthDate: LocalDate,
    month: YearMonth,
): Int {
    val desired = MonthDay.of(birthDate.monthValue, birthDate.dayOfMonth)
    val resolved = desired.atYear(month.year)
    return if (birthDate.monthValue == 2 && birthDate.dayOfMonth == 29 && !month.isLeapYear) {
        28
    } else {
        resolved.dayOfMonth
    }
}
