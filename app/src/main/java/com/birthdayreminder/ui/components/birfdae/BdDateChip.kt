package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.LocalDate
import java.util.Locale
import java.time.format.TextStyle as JavaTextStyle

/**
 * The three date-chip scales.
 *
 * @property dimension the chip body's square size
 * @property radius the corner radius
 * @property topStyle the top label's style
 * @property dayStyle the day's style
 */
enum class ChipScale(
    val dimension: Dp,
    val radius: Dp,
    val topStyle: TextStyle,
    val dayStyle: TextStyle,
) {
    Row(46.dp, 10.dp, BdType.chipMonthRow, BdType.chipDayRow),
    Hero(56.dp, 20.dp, BdType.chipMonthHero, BdType.chipDayHero),
    Person(104.dp, 24.dp, BdType.chipMonthPerson, BdType.chipDayPerson),
}

/**
 * The anchor object: a rounded square, month/weekday over day, on the chip
 * gradient with a 2 dp lip and a 1 dp inner highlight.
 *
 * Decorative: the parent row or identity block announces the date, so the chip
 * clears its own semantics.
 *
 * @param top three uppercase characters, supplied by the caller
 * @param day day of month, no leading zero
 * @param size row, hero or person scale
 * @param modifier applied to the chip
 * @param interactionSource the parent's source, so row press compresses the lip
 * @param enabled false renders at 40%
 */
@Composable
fun BdDateChip(
    top: String,
    day: Int,
    size: ChipScale = ChipScale.Row,
    modifier: Modifier = Modifier,
    interactionSource: InteractionSource? = null,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec = tween(durationMillis = if (pressed) 90 else 180, easing = BdMotion.easeOut),
        label = "chipPress",
    )
    val shape = RoundedCornerShape(size.radius)
    val contentGap = (size.dimension.value * 0.015f).dp
    val chipRadius = size.radius

    Box(
        modifier =
            modifier
                .size(size.dimension)
                .graphicsLayer {
                    scaleX = 1f - 0.03f * press
                    scaleY = 1f - 0.03f * press
                    alpha = if (enabled) 1f else 0.40f
                }
                .bdFocusRing(
                    radius = chipRadius,
                    color = colors.ink.copy(alpha = 0.40f),
                    visible = focused,
                )
                .drawBehind {
                    if (enabled) {
                        drawRoundRect(
                            color = colors.chipLo,
                            topLeft = Offset(0f, 2.dp.toPx() * (1f - press)),
                            size = this.size,
                            cornerRadius = CornerRadius(chipRadius.toPx()),
                        )
                    }
                }
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0f to colors.chipHi,
                        0.62f to colors.chip,
                        1f to colors.chip,
                    ),
                )
                .drawBehind {
                    drawRoundRect(
                        brush =
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.50f), Color.Transparent),
                                endY = 1.dp.toPx(),
                            ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(this.size.width - 2.dp.toPx(), 1.dp.toPx()),
                        cornerRadius = CornerRadius(chipRadius.toPx() - 1.dp.toPx()),
                    )
                }
                .clearAndSetSemantics {},
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            Text(
                text = top.uppercase(Locale.US),
                style = size.topStyle,
                color = colors.chipInk.copy(alpha = 0.82f),
                maxLines = 1,
            )
            Spacer(Modifier.height(contentGap))
            Text(
                text = day.toString(),
                style = size.dayStyle,
                color = colors.chipInk,
                maxLines = 1,
            )
        }
    }
}

/**
 * The top label for a chip: weekday in the chronological list, month
 * everywhere else.
 *
 * @param date the date the chip represents
 * @param size the chip scale
 * @return three uppercase characters, e.g. `SAT` or `NOV`
 */
fun chipMonthLabel(
    date: LocalDate,
    size: ChipScale,
): String =
    if (size == ChipScale.Row) {
        date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, Locale.US).uppercase(Locale.US)
    } else {
        date.month.getDisplayName(JavaTextStyle.SHORT, Locale.US).uppercase(Locale.US)
    }

/**
 * The day label for a chip: the day of month, no leading zero.
 *
 * @param date the date the chip represents
 * @return e.g. `9`
 */
fun chipDayLabel(date: LocalDate): String = date.dayOfMonth.toString()
