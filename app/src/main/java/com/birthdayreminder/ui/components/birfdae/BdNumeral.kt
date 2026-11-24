package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The three numeral scales.
 *
 * @property style the type style carrying size, weight, tracking and line height
 */
enum class NumeralScale(
    val style: TextStyle,
) {
    Hero(BdType.numeralHero),
    Empty(BdType.numeralEmpty),
    Turning(BdType.numeralTurning),
}

/**
 * One enormous numeral with the two-pass bloom halo.
 *
 * The glyph is decorative to a screen reader; [contentDescription] is the
 * sentence the surrounding block wants announced.
 *
 * @param value digits only, no separators
 * @param contentDescription the spoken meaning
 * @param modifier applied to the numeral box
 * @param scale hero, empty or turning
 */
@Composable
fun BdNumeral(
    value: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    scale: NumeralScale = NumeralScale.Hero,
) {
    val colors = LocalBdColors.current
    val reduceMotion = LocalReduceMotion.current
    val tickDistance = with(LocalDensity.current) { 8.dp.roundToPx() }
    val duration = if (reduceMotion) 0 else BdMotion.numeralTick

    Box(
        modifier =
            modifier
                .offset(x = (-6).dp)
                .drawBehind {
                    val center = Offset(size.width * 0.32f, size.height * 0.58f)
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                listOf(colors.bloom1.copy(alpha = 0.30f), Color.Transparent),
                                center = center,
                                radius = 34.dp.toPx(),
                            ),
                        radius = 34.dp.toPx(),
                        center = center,
                    )
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                listOf(colors.bloom1.copy(alpha = 0.16f), Color.Transparent),
                                center = center,
                                radius = 96.dp.toPx(),
                            ),
                        radius = 96.dp.toPx(),
                        center = center,
                    )
                }
                .clearAndSetSemantics { this.contentDescription = contentDescription },
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    (
                        slideInVertically(tween(duration, easing = BdMotion.tick)) { tickDistance } +
                            fadeIn(tween(duration, easing = BdMotion.tick))
                    ) togetherWith (
                        slideOutVertically(tween(duration, easing = BdMotion.tick)) { -tickDistance } +
                            fadeOut(tween(duration, easing = BdMotion.tick))
                    )
                }
            },
            label = "numeral",
        ) { displayed ->
            Text(
                text = displayed.toString(),
                style = scale.style,
                color = colors.ink,
                maxLines = 1,
            )
        }
    }
}

/**
 * The countdown value and unit.
 *
 * `0` renders `TODAY`; otherwise the number and a separate unit label. The
 * urgent hue is used for today and for the ≤ 7 day window only.
 *
 * @param days days until the birthday; 0 means today
 * @param list list density, 13 sp, or panel density, 19 sp
 * @param modifier applied to the value
 */
@Composable
fun BdCountdownValue(
    days: Int,
    modifier: Modifier = Modifier,
    list: Boolean = false,
    late: Boolean = false,
) {
    val colors = LocalBdColors.current
    val urgent = days in 2..7
    val color = if (late || days == 0 || urgent) colors.urgent else colors.ink

    if (late) {
        if (days == 0) {
            Text(
                text = "TODAY",
                modifier = modifier,
                style = if (list) BdType.countUnitList else BdType.countUnit,
                color = colors.urgent,
                maxLines = 1,
            )
            return
        }
        val unit = if (days == 1) "DAY LATE" else "DAYS LATE"
        if (list) {
            Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
                Text(days.toString(), style = BdType.countValueList, color = colors.urgent, maxLines = 1)
                Spacer(Modifier.width(3.dp))
                Text(unit, style = BdType.countUnitList, color = colors.urgent, maxLines = 1)
            }
        } else {
            Column(modifier = modifier, horizontalAlignment = Alignment.End) {
                Text(days.toString(), style = BdType.countValue, color = colors.urgent, maxLines = 1)
                Spacer(Modifier.height(4.dp))
                Text(unit, style = BdType.countUnit, color = colors.urgent, maxLines = 1)
            }
        }
        return
    }

    if (days == 0) {
        Text(
            text = "TODAY",
            modifier = modifier,
            style = if (list) BdType.countUnitList else BdType.countUnit,
            color = colors.urgent,
            maxLines = 1,
        )
        return
    }

    if (list) {
        Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
            Text(
                text = days.toString(),
                style = BdType.countValueList,
                color = color,
                maxLines = 1,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = countdownUnitLabel(days).uppercase(),
                style = BdType.countUnitList,
                color = colors.muted,
                maxLines = 1,
            )
        }
    } else {
        Column(modifier = modifier, horizontalAlignment = Alignment.End) {
            Text(
                text = days.toString(),
                style = BdType.countValue,
                color = color,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = countdownUnitLabel(days).uppercase(),
                style = BdType.countUnit,
                color = colors.muted,
                maxLines = 1,
            )
        }
    }
}

/**
 * The unit under a countdown.
 *
 * @param days days until the birthday
 * @return `today`, `day` or `days`
 */
fun countdownUnitLabel(days: Int): String =
    when (days) {
        0 -> "today"
        1 -> "day"
        else -> "days"
    }
