package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The 42 × 24 switch, wrapped in a 48 dp target.
 *
 * The label is caller content; when supplied it becomes the control's
 * content description.
 *
 * @param checked current value
 * @param onCheckedChange invoked with the new value
 * @param modifier applied to the 48 dp target
 * @param enabled false renders at 38% and blocks changes
 * @param label spoken label
 */
@Composable
fun BdToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val press = bdPressFraction(source, enabled)
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.accent else Color.White.copy(alpha = 0.14f),
        animationSpec = tween(durationMillis = 160),
        label = "toggleTrack",
    )
    val travel by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(durationMillis = 160, easing = BdMotion.snap),
        label = "toggleTravel",
    )
    val knobScale = 1f - 0.06f * press
    val knobTravel =
        BdSizes.toggleInset +
            (BdSizes.toggleWidth - BdSizes.toggleKnob - BdSizes.toggleInset * 2) * travel

    Box(
        modifier =
            modifier
                .size(BdSizes.touchTarget)
                .toggleable(
                    value = checked,
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange,
                )
                .semantics { if (label != null) contentDescription = label }
                .graphicsLayer { alpha = if (enabled) 1f else 0.38f },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(BdSizes.toggleWidth, BdSizes.toggleHeight)
                    .bdFocusRing(12.dp, colors.accent.copy(alpha = 0.55f), focused)
                    .clip(CircleShape)
                    .background(trackColor)
                    .drawBehind {
                        drawCircle(
                            color =
                                if (checked) {
                                    Color.Black.copy(alpha = 0.15f)
                                } else {
                                    Color.White.copy(alpha = 0.08f)
                                },
                            radius = size.minDimension / 2f - 0.5.dp.toPx(),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                        )
                    },
        ) {
            Box(
                modifier =
                    Modifier
                        .offset(x = knobTravel)
                        .align(Alignment.CenterStart)
                        .size(BdSizes.toggleKnob)
                        .graphicsLayer {
                            scaleX = knobScale
                            scaleY = knobScale
                        }
                        .clip(CircleShape)
                        .drawBehind {
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.40f),
                                radius = size.minDimension / 2f,
                                center =
                                    androidx.compose.ui.geometry.Offset(
                                        size.width / 2f,
                                        size.height / 2f + 1.dp.toPx(),
                                    ),
                            )
                        }
                        .background(if (checked) colors.chipInk else colors.ink.copy(alpha = 0.80f)),
            )
        }
    }
}
