package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared press progress: 0 at rest, 1 while held, 90 ms down / 180 ms up.
 *
 * @param source the component's interaction source
 * @param enabled false never animates
 * @return the animated press fraction
 */
@Composable
internal fun bdPressFraction(
    source: InteractionSource,
    enabled: Boolean = true,
): Float {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = if (pressed) BdMotion.pressDown else BdMotion.pressUp,
                easing = BdMotion.easeOut,
            ),
        label = "bdPress",
    ).value
}

/**
 * The 2 dp focus ring, drawn 2 dp outside the component's bounds.
 *
 * The ring is decorative; the component's focusable semantics are supplied by
 * its click/select modifier.
 *
 * @param radius the component's corner radius
 * @param color the ring colour
 * @param visible true while focused
 * @param circle true for circular icon buttons
 */
internal fun Modifier.bdFocusRing(
    radius: Dp,
    color: Color,
    visible: Boolean,
    circle: Boolean = false,
): Modifier {
    if (!visible) return this
    return drawBehind {
        val stroke = Stroke(width = 2.dp.toPx())
        if (circle) {
            drawCircle(
                color = color,
                radius = size.minDimension / 2f + 2.dp.toPx(),
                style = stroke,
            )
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                cornerRadius = CornerRadius(radius.toPx() + 2.dp.toPx()),
                style = stroke,
            )
        }
    }
}
