package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.Month
import java.util.Locale
import java.time.format.TextStyle as JavaTextStyle

/** The two row densities. */
enum class RowDensity {
    Panel,
    List,
}

/**
 * The workhorse person row: date chip · name + meta · countdown · chevron.
 *
 * There is no avatar at either density; the chip is the anchor. The whole row
 * is one semantics node.
 *
 * @param name the person's name
 * @param meta relationship and turning age, e.g. `Family · turns 68`
 * @param countdown days until the birthday, 0 today
 * @param chipTop weekday (list) or month (panel)
 * @param chipDay day of month
 * @param onClick opens the person
 * @param modifier applied to the row
 * @param density 78 dp panel or 52 dp list
 * @param showChevron false for the appearance preview row
 * @param enabled false renders at 38% with no wash
 */
@Composable
fun BdPersonRow(
    name: String,
    meta: String,
    countdown: Int,
    chipTop: String,
    chipDay: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    density: RowDensity = RowDensity.Panel,
    showChevron: Boolean = true,
    enabled: Boolean = true,
    late: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    dateDescription: String? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val hovered by source.collectIsHoveredAsState()
    val press = bdPressFraction(source, enabled)
    val panel = density == RowDensity.Panel
    val height = if (panel) BdSizes.rowPanel else BdSizes.rowList
    val horizontal = if (panel) BdSpacing.rowPaddingPanel else BdSpacing.rowPaddingList
    val gap = if (panel) 14.dp else 12.dp
    val spoken =
        listOfNotNull(
            name,
            dateDescription,
            meta.replace(" · ", ", ").takeIf { meta.isNotEmpty() },
            if (late != null) lateSpoken(late) else countdownSpoken(countdown),
        ).joinToString(", ")

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(height)
                .graphicsLayer {
                    scaleX = 1f - 0.005f * press
                    scaleY = 1f - 0.005f * press
                    alpha = if (enabled) 1f else 0.38f
                }
                .background(
                    Color.White.copy(
                        alpha = 0.085f * press + if (hovered) 0.045f else 0f,
                    ),
                )
                .drawBehind {
                    if (focused) {
                        drawRoundRect(
                            color = colors.accent.copy(alpha = 0.55f),
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .then(
                    if (trailing == null) {
                        Modifier.clearAndSetSemantics {
                            contentDescription = spoken
                            role = Role.Button
                            onClick {
                                onClick()
                                true
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .padding(horizontal = horizontal),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BdDateChip(
            top = chipTop,
            day = chipDay,
            size = ChipScale.Row,
            interactionSource = source,
            enabled = enabled,
        )
        Spacer(Modifier.width(gap))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = if (panel) BdType.rowName else BdType.rowNameList,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (meta.isNotEmpty()) {
                Spacer(Modifier.height(if (panel) 3.dp else 2.dp))
                Text(
                    text = meta,
                    style = if (panel) BdType.rowMeta else BdType.rowMetaList,
                    color = colors.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(gap))
        BdCountdownValue(days = late ?: countdown, list = !panel, late = late != null)
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (showChevron) {
            Spacer(Modifier.width(gap))
            BdIconView(
                icon = BdIcon.ChevronRight,
                size = if (panel) 15.dp else 12.dp,
                tint = colors.ink.copy(alpha = 0.55f),
            )
        }
    }
}

/**
 * The quiet month separator inside a grouped list.
 *
 * @param month the month group
 * @param count birthdays in the group
 * @param modifier applied to the header
 * @param isFirst true for the first group, which has no separator above
 */
@Composable
fun BdMonthHeader(
    month: Month,
    count: Int,
    modifier: Modifier = Modifier,
    isFirst: Boolean = false,
) {
    val colors = LocalBdColors.current
    Column(modifier.fillMaxWidth()) {
        if (!isFirst) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.07f)),
            )
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(if (isFirst) BdSizes.monthHeader else BdSizes.monthHeaderRest)
                    .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = month.getDisplayName(JavaTextStyle.FULL, Locale.US).uppercase(Locale.US),
                style = BdType.monthHeaderLabel,
                color = colors.muted,
                maxLines = 1,
            )
            Spacer(Modifier.width(10.dp))
            Box(
                Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.09f)),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = count.toString(),
                style = BdType.monthHeaderCount,
                color = colors.accent,
                maxLines = 1,
            )
        }
    }
}

private fun countdownSpoken(days: Int): String =
    when (days) {
        0 -> "today"
        1 -> "1 day"
        else -> "$days days"
    }

private fun lateSpoken(days: Int): String =
    when (days) {
        0 -> "today"
        1 -> "1 day late"
        else -> "$days days late"
    }

/**
 * Derives up to two uppercase initials from a name.
 *
 * Only letters are accepted, so a name like "123" falls back to "?" rather
 * than rendering the digits as an avatar.
 *
 * @param name the person's name
 * @return initials, or "?" when the name has no letters
 */
fun initialsOf(name: String): String =
    name
        .split(Regex("\\s+"))
        .mapNotNull { word -> word.firstOrNull { it.isLetter() }?.toString() }
        .take(2)
        .joinToString("")
        .uppercase()
        .ifEmpty { "?" }
