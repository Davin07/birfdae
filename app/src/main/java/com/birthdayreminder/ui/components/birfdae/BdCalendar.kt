package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/** The four visual states of one calendar day cell. */
enum class BdCalendarDayState {
    InMonth,
    OutsideMonth,
    Today,
    Selected,
}

/**
 * One 44 dp calendar cell with its 48 dp touch wrapper.
 *
 * @param day day of month
 * @param state in-month, outside-month, today or selected
 * @param contentDescription what a screen reader announces for the cell
 * @param onClick selects the day
 * @param modifier applied to the cell
 * @param hasBirthday draws the 4 dp marker
 * @param enabled false for future dates in the add wizard
 */
@Composable
fun BdCalendarDay(
    day: Int,
    state: BdCalendarDayState,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasBirthday: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val selected = state == BdCalendarDayState.Selected
    val outside = state == BdCalendarDayState.OutsideMonth
    val today = state == BdCalendarDayState.Today
    val shape = RoundedCornerShape(BdRadii.tile)
    val label =
        when {
            selected -> colors.chipInk
            today -> colors.accent
            outside -> colors.muted.copy(alpha = 0.32f)
            else -> colors.ink
        }

    Box(
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .clip(shape)
                .semantics {
                    this.contentDescription = contentDescription
                    this.selected = selected
                    role = Role.Button
                }
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(BdSizes.calendarCell)
                    .drawBehind {
                        if (selected) {
                            drawRoundRect(
                                color = colors.chipLo,
                                topLeft = Offset(0f, 2.dp.toPx()),
                                size = size,
                                cornerRadius = CornerRadius(BdRadii.tile.toPx()),
                            )
                        }
                    }
                    .clip(shape)
                    .background(
                        if (selected) {
                            Brush.verticalGradient(
                                0f to colors.chipHi,
                                0.62f to colors.chip,
                                1f to colors.chip,
                            )
                        } else {
                            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        },
                    )
                    .drawBehind {
                        if (today) {
                            drawRoundRect(
                                color = colors.accent.copy(alpha = 0.55f),
                                topLeft = Offset(0.75.dp.toPx(), 0.75.dp.toPx()),
                                size = Size(size.width - 1.5.dp.toPx(), size.height - 1.5.dp.toPx()),
                                cornerRadius = CornerRadius(BdRadii.tile.toPx()),
                                style = Stroke(width = 1.5.dp.toPx()),
                            )
                        }
                        if (hasBirthday) {
                            drawCircle(
                                color = if (selected) colors.chipInk else colors.accent,
                                radius = 2.dp.toPx(),
                                center = Offset(size.width / 2f, size.height - 5.dp.toPx()),
                            )
                        }
                    },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.toString(),
                style = BdType.calendarDay,
                color = if (enabled) label else label.copy(alpha = 0.38f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

/**
 * A week row header, Monday through Sunday.
 *
 * @param modifier applied to the row
 */
@Composable
fun BdCalendarWeekHeader(modifier: Modifier = Modifier) {
    val colors = LocalBdColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        DayOfWeek.entries
            .sortedBy { if (it == DayOfWeek.SUNDAY) 7 else it.value }
            .forEach { day ->
                Text(
                    text = day.getDisplayName(TextStyle.NARROW, Locale.US).take(1),
                    style = BdType.weekdayLabel,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
            }
    }
}

/**
 * A fixed 7 × 6 month grid.
 *
 * @param month the month to draw
 * @param selectedDate the selected day, or null
 * @param today today, for the ring
 * @param birthdayDays days of the month with at least one birthday
 * @param onDateSelected invoked with the tapped date
 * @param modifier applied to the grid
 * @param selectableDates whether a date can be selected; future dates are
 *   disabled in the add wizard
 */
@Composable
fun BdCalendarGrid(
    month: YearMonth,
    selectedDate: LocalDate?,
    today: LocalDate,
    birthdayDays: Set<Int>,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    selectableDates: (LocalDate) -> Boolean = { true },
) {
    val first = month.atDay(1)
    val leading = (first.dayOfWeek.value + 6) % 7
    val start = first.minusDays(leading.toLong())

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(6) { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                repeat(7) { column ->
                    val date = start.plusDays((week * 7 + column).toLong())
                    val inMonth = date.month == month.month && date.year == month.year
                    val isSelected = date == selectedDate
                    val isToday = date == today
                    val state =
                        when {
                            isSelected -> BdCalendarDayState.Selected
                            isToday -> BdCalendarDayState.Today
                            !inMonth -> BdCalendarDayState.OutsideMonth
                            else -> BdCalendarDayState.InMonth
                        }
                    val hasBirthday = inMonth && birthdayDays.contains(date.dayOfMonth)
                    val description =
                        buildString {
                            append(date.dayOfMonth)
                            append(' ')
                            append(date.month.getDisplayName(TextStyle.FULL, Locale.US))
                            append(' ')
                            append(date.year)
                            if (isToday) append(", today")
                            if (isSelected) append(", selected")
                            if (hasBirthday) append(", birthday")
                        }
                    BdCalendarDay(
                        modifier = Modifier.weight(1f),
                        day = date.dayOfMonth,
                        state = state,
                        contentDescription = description,
                        onClick = { if (inMonth) onDateSelected(date) },
                        hasBirthday = hasBirthday,
                        enabled = enabledDate(date, month, selectableDates),
                    )
                }
            }
        }
    }
}

private fun enabledDate(
    date: LocalDate,
    month: YearMonth,
    selectableDates: (LocalDate) -> Boolean,
): Boolean {
    if (date.month != month.month || date.year != month.year) return false
    return selectableDates(date)
}

/**
 * The calendar card used by Add step 2 and the Calendar tab.
 *
 * @param month the visible month
 * @param selectedDate the selected day
 * @param today today's date
 * @param birthdayDays days of this month with a birthday
 * @param onDateSelected selects a day
 * @param onPreviousMonth moves one month back
 * @param onNextMonth moves one month forward
 * @param modifier applied to the card
 * @param showHeader true draws the month/year and arrows inside the card
 * @param selectableDates future dates are disabled in the add wizard
 */
@Composable
fun BdCalendarCard(
    month: YearMonth,
    selectedDate: LocalDate?,
    today: LocalDate,
    birthdayDays: Set<Int>,
    onDateSelected: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    selectableDates: (LocalDate) -> Boolean = { true },
) {
    val colors = LocalBdColors.current
    BdGlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (showHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = month.month.getDisplayName(TextStyle.FULL, Locale.US),
                        style = BdType.calendarMonth,
                        color = colors.ink,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = month.year.toString(),
                        style = BdType.calendarYear,
                        color = colors.muted,
                        modifier = Modifier.weight(1f),
                    )
                    BdIconButton(
                        onClick = onPreviousMonth,
                        icon = BdIcon.ChevronLeft,
                        contentDescription = "Previous month",
                        size = IconButtonScale.Small,
                    )
                    Spacer(Modifier.width(4.dp))
                    BdIconButton(
                        onClick = onNextMonth,
                        icon = BdIcon.ChevronRight,
                        contentDescription = "Next month",
                        size = IconButtonScale.Small,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            BdCalendarWeekHeader()
            Spacer(Modifier.height(4.dp))
            BdCalendarGrid(
                month = month,
                selectedDate = selectedDate,
                today = today,
                birthdayDays = birthdayDays,
                onDateSelected = onDateSelected,
                selectableDates = selectableDates,
            )
        }
    }
}

/** The month tile used by Search's browse grid. */
@Composable
fun BdMonthTile(
    month: Month,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    val colors = LocalBdColors.current
    val shape = RoundedCornerShape(BdRadii.tile)
    Box(
        modifier =
            modifier
                .height(BdSizes.monthTile)
                .clip(shape)
                .background(
                    if (selected) {
                        Brush.verticalGradient(
                            0f to colors.chipHi,
                            0.62f to colors.chip,
                            1f to colors.chip,
                        )
                    } else {
                        Brush.verticalGradient(listOf(colors.scrim, colors.scrim))
                    },
                )
                .drawBehind {
                    drawRoundRect(
                        color =
                            if (selected) {
                                colors.chipLo
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.tile.toPx()),
                        style = if (selected) Stroke(width = 0.dp.toPx()) else Stroke(width = 1.dp.toPx()),
                    )
                }
                .clickable(onClick = onClick)
                .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = month.getDisplayName(TextStyle.SHORT, Locale.US).uppercase(Locale.US),
                style = BdType.monthTileLabel,
                color = if (selected) colors.chipInk else colors.muted,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = count.toString(),
                style = BdType.monthTileCount,
                color = if (selected) colors.chipInk else colors.ink,
            )
        }
    }
}
