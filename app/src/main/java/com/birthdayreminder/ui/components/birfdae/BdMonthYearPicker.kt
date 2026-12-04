package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * A compact month/year jump dialog for date pickers that can otherwise only
 * walk one month at a time.
 *
 * The selected decade is shown as ten year cells; the month grid sits below.
 * Confirming returns the chosen [YearMonth] without changing the selected day
 * until the caller's day grid is tapped.
 *
 * @param initialMonth the month currently visible in the calendar
 * @param minYear earliest selectable year
 * @param maxYear latest selectable year
 * @param onDismissRequest called on cancel or outside tap
 * @param onConfirm called with the chosen month
 */
@Composable
fun BdMonthYearPickerDialog(
    initialMonth: YearMonth,
    minYear: Int,
    maxYear: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (YearMonth) -> Unit,
) {
    val colors = LocalBdColors.current
    val safeMin = minYear.coerceAtMost(maxYear)
    val safeMax = maxYear.coerceAtLeast(safeMin)
    var selectedYear by rememberSaveable { mutableIntStateOf(initialMonth.year.coerceIn(safeMin, safeMax)) }
    var selectedMonth by rememberSaveable { mutableIntStateOf(initialMonth.monthValue) }
    var decadeStart by rememberSaveable {
        mutableIntStateOf(
            (initialMonth.year.coerceIn(safeMin, safeMax) / 10 * 10)
                .coerceIn(safeMin / 10 * 10, safeMax / 10 * 10),
        )
    }
    val minDecade = safeMin / 10 * 10
    val maxDecade = safeMax / 10 * 10
    val month = Month.of(selectedMonth)

    BdDialog(
        onDismissRequest = onDismissRequest,
        title = "Jump to month",
        confirmLabel =
            "Show " + month.getDisplayName(TextStyle.FULL, Locale.US) + " " + selectedYear,
        onConfirm = { onConfirm(YearMonth.of(selectedYear, selectedMonth)) },
        dismissLabel = "Cancel",
    ) {
        Text(
            text = "Pick the year, then the month. Your day stays selected.",
            style = BdType.toastMeta,
            color = colors.muted,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BdIconButton(
                onClick = { decadeStart = (decadeStart - 10).coerceAtLeast(minDecade) },
                icon = BdIcon.ChevronLeft,
                contentDescription = "Previous decade",
                size = IconButtonScale.Small,
                enabled = decadeStart > minDecade,
            )
            Text(
                text = "$decadeStart–${minOf(decadeStart + 9, safeMax)}",
                style = BdType.toastTitle,
                color = colors.ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            BdIconButton(
                onClick = { decadeStart = (decadeStart + 10).coerceAtMost(maxDecade) },
                icon = BdIcon.ChevronRight,
                contentDescription = "Next decade",
                size = IconButtonScale.Small,
                enabled = decadeStart < maxDecade,
            )
        }
        Spacer(Modifier.height(4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (0 until 10).chunked(5).forEach { chunk ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    chunk.forEach { offset ->
                        val year = decadeStart + offset
                        val enabled = year in safeMin..safeMax
                        val isSelected = year == selectedYear
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) {
                                            colors.accent.copy(alpha = 0.26f)
                                        } else {
                                            colors.scrim
                                        },
                                    )
                                    .clickable(enabled = enabled) { selectedYear = year }
                                    .clearAndSetSemantics {
                                        contentDescription = year.toString()
                                        role = Role.Button
                                        selected = isSelected
                                        if (enabled) {
                                            onClick {
                                                selectedYear = year
                                                true
                                            }
                                        }
                                    },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = year.toString(),
                                style = BdType.toastTitle,
                                color =
                                    when {
                                        !enabled -> colors.muted.copy(alpha = 0.32f)
                                        isSelected -> colors.accent
                                        else -> colors.ink
                                    },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("MONTH", style = BdType.fieldLabel, color = colors.muted)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..12).chunked(4).forEach { chunk ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    chunk.forEach { value ->
                        val candidate = Month.of(value)
                        val isSelected = value == selectedMonth
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) {
                                            colors.accent.copy(alpha = 0.26f)
                                        } else {
                                            colors.scrim
                                        },
                                    )
                                    .clickable { selectedMonth = value }
                                    .clearAndSetSemantics {
                                        contentDescription =
                                            candidate.getDisplayName(TextStyle.FULL, Locale.US)
                                        role = Role.Button
                                        selected = isSelected
                                        onClick {
                                            selectedMonth = value
                                            true
                                        }
                                    },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text =
                                    candidate
                                        .getDisplayName(TextStyle.SHORT, Locale.US)
                                        .uppercase(Locale.US),
                                style = BdType.capsLabel,
                                color = if (isSelected) colors.accent else colors.ink,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Month/year title that doubles as the jump control when [onJump] is set.
 *
 * The chevron is decorative; the title row is the 48 dp target.
 *
 * @param month visible month
 * @param year visible year
 * @param onJump opens the jump dialog, or null for a static title
 * @param modifier applied to the title row
 */
@Composable
fun BdMonthYearTitle(
    month: Month,
    year: Int,
    onJump: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .height(48.dp)
                .then(
                    if (onJump != null) {
                        Modifier
                            .clickable(role = Role.Button, onClick = onJump)
                            .clearAndSetSemantics {
                                contentDescription =
                                    month.getDisplayName(TextStyle.FULL, Locale.US) +
                                    " " + year + ", jump to month"
                                role = Role.Button
                                onClick {
                                    onJump()
                                    true
                                }
                            }
                    } else {
                        Modifier
                    },
                ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = month.getDisplayName(TextStyle.FULL, Locale.US),
            style = BdType.calendarMonth,
            color = colors.ink,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = year.toString(),
            style = BdType.calendarYear,
            color = colors.muted,
        )
        if (onJump != null) {
            Spacer(Modifier.width(4.dp))
            BdIconView(
                icon = BdIcon.ChevronRight,
                size = 13.dp,
                tint = colors.accent,
                modifier = Modifier.graphicsLayer { rotationZ = 90f },
            )
        }
    }
}
