package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The filled accent action.
 *
 * Reserved for the action that advances a flow. One line, never wrapped; the
 * label is the visible copy.
 *
 * @param text the label
 * @param onClick invoked on click
 * @param modifier applied to the button
 * @param enabled false renders at 38% with no lip or glow
 * @param loading keeps the label, swaps the leading slot for a spinner, and
 *   blocks clicks
 * @param fillWidth fills the available width instead of wrapping the label
 * @param leadingIcon optional leading glyph
 * @param trailingIcon optional trailing glyph
 */
@Composable
fun BdPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    fillWidth: Boolean = true,
    leadingIcon: BdIcon? = null,
    trailingIcon: BdIcon? = BdIcon.ChevronRight,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val active = enabled && !loading
    val press = pressFraction(source, active)
    val focused by source.collectIsFocusedAsState()
    val shape = RoundedCornerShape(BdRadii.button)

    Box(
        modifier =
            modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
                .graphicsLayer {
                    translationY = press * 1.dp.toPx()
                    alpha =
                        if (loading) {
                            1f
                        } else if (enabled) {
                            1f
                        } else {
                            0.38f
                        }
                }
                .then(
                    if (active) {
                        Modifier.shadow(
                            elevation = 14.dp,
                            shape = shape,
                            clip = false,
                            ambientColor = Color.Transparent,
                            spotColor = colors.accent.copy(alpha = 0.60f),
                        )
                    } else {
                        Modifier
                    },
                )
                .drawBehind {
                    if (active) {
                        drawRoundRect(
                            color = colors.accentLip,
                            topLeft = Offset(0f, 2.dp.toPx() * (1f - press)),
                            size = size,
                            cornerRadius = CornerRadius(BdRadii.button.toPx()),
                        )
                    }
                }
                .clip(shape)
                .background(Brush.verticalGradient(listOf(colors.accentFillTop, colors.accent)))
                .drawBehind {
                    drawRoundRect(
                        color = colors.accentFillBorder,
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.button.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                    drawRoundRect(
                        brush =
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                                endY = 2.dp.toPx(),
                            ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), 1.dp.toPx()),
                        cornerRadius = CornerRadius(BdRadii.button.toPx() - 1.dp.toPx()),
                    )
                    if (press > 0f) {
                        drawRect(
                            brush =
                                Brush.verticalGradient(
                                    listOf(Color.Black.copy(alpha = 0.22f * press), Color.Transparent),
                                    endY = 6.dp.toPx(),
                                ),
                        )
                    }
                }
                .bdFocusRing(BdRadii.button, colors.accent.copy(alpha = 0.24f), focused)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = active,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { if (loading) stateDescription = "Saving" },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier.wrapContentWidth())
                    .height(BdSizes.button)
                    .padding(horizontal = if (leadingIcon != null || loading) 16.dp else 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colors.accentInk,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(9.dp))
            } else if (leadingIcon != null) {
                BdIconView(leadingIcon, 15.dp, colors.accentInk)
                Spacer(Modifier.width(9.dp))
            }
            Text(
                text = text,
                style = BdType.primaryButton,
                color = colors.accentInk,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                softWrap = false,
            )
            if (!loading && trailingIcon != null) {
                Spacer(Modifier.width(9.dp))
                BdIconView(trailingIcon, 15.dp, colors.accentInk)
            }
        }
    }
}

/**
 * The quiet outlined action.
 *
 * @param text the label
 * @param onClick invoked on click
 * @param modifier applied to the button
 * @param enabled false renders at 38% with a 20% border
 * @param leadingIcon optional leading glyph
 */
@Composable
fun BdSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: BdIcon? = null,
) {
    val colors = LocalBdColors.current
    val active = enabled && !loading
    val source = remember { MutableInteractionSource() }
    val press = pressFraction(source, active)
    val focused by source.collectIsFocusedAsState()
    val shape = RoundedCornerShape(BdRadii.button)
    val fill = Color.White.copy(alpha = 0.03f + 0.06f * press)

    Row(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = 1f - 0.015f * press
                    scaleY = 1f - 0.015f * press
                    alpha =
                        when {
                            loading -> 1f
                            enabled -> 1f
                            else -> 0.38f
                        }
                }
                .drawBehind {
                    if (active) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.28f * (1f - press)),
                            topLeft = Offset(0f, 2.dp.toPx() * (1f - press)),
                            size = size,
                            cornerRadius = CornerRadius(BdRadii.button.toPx()),
                        )
                    }
                }
                .clip(shape)
                .background(fill)
                .drawBehind {
                    drawRoundRect(
                        color = colors.accent.copy(alpha = if (active) 0.46f else 0.20f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.button.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                }
                .bdFocusRing(BdRadii.button, colors.accent.copy(alpha = 0.24f), focused)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = active,
                    role = Role.Button,
                    onClick = onClick,
                )
                .height(BdSizes.button)
                .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = colors.accent,
            )
            Spacer(Modifier.width(8.dp))
        } else if (leadingIcon != null) {
            BdIconView(leadingIcon, 17.dp, colors.accent)
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            style = BdType.secondaryButton,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            softWrap = false,
        )
    }
}

/**
 * The lowest-priority text action.
 *
 * @param text the label
 * @param onClick invoked on click
 * @param modifier applied to the button
 * @param enabled false renders at 30%
 */
@Composable
fun BdGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val press = pressFraction(source, enabled)
    val focused by source.collectIsFocusedAsState()
    val shape = RoundedCornerShape(BdRadii.button)

    Box(
        modifier =
            modifier
                .wrapContentWidth()
                .height(BdSizes.button)
                .clip(shape)
                .background(Color.White.copy(alpha = 0.04f * press))
                .bdFocusRing(BdRadii.button, colors.accent.copy(alpha = 0.24f), focused)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .graphicsLayer { alpha = if (enabled) 1f else 0.30f }
                .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = BdType.secondaryButton,
            color = if (press > 0f) colors.ink else colors.muted,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            softWrap = false,
        )
    }
}

/** The two icon-button sizes. */
enum class IconButtonScale(
    val visual: Dp,
) {
    Regular(48.dp),
    Small(40.dp),
}

/**
 * A circular icon button.
 *
 * @param onClick invoked on click
 * @param icon the glyph
 * @param contentDescription required; back is "Back", add is "Add birthday"
 * @param modifier applied to the button
 * @param size regular 48 or small 40 visual
 * @param filled true for the single accent-filled home `+`
 * @param enabled false renders at 38% with no lip or glow
 */
@Composable
fun BdIconButton(
    onClick: () -> Unit,
    icon: BdIcon,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: IconButtonScale = IconButtonScale.Regular,
    filled: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val press = pressFraction(source, enabled)
    val focused by source.collectIsFocusedAsState()
    val shape: Shape = CircleShape
    val visual = size.visual

    Box(
        modifier =
            modifier
                .size(BdSizes.touchTarget)
                .clip(shape)
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics { this.contentDescription = contentDescription }
                .graphicsLayer { alpha = if (enabled) 1f else 0.38f },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(visual)
                    .graphicsLayer {
                        scaleX = 1f - 0.06f * press
                        scaleY = 1f - 0.06f * press
                    }
                    .then(
                        if (filled && enabled) {
                            Modifier.shadow(
                                elevation = 12.dp,
                                shape = shape,
                                clip = false,
                                ambientColor = Color.Transparent,
                                spotColor = colors.accent.copy(alpha = 0.62f),
                            )
                        } else {
                            Modifier
                        },
                    )
                    .drawBehind {
                        if (enabled) {
                            drawCircle(
                                color =
                                    if (filled) {
                                        colors.accentLip
                                    } else {
                                        Color.Black.copy(
                                            alpha = if (size == IconButtonScale.Small) 0.28f else 0.32f,
                                        )
                                    },
                                radius = visual.toPx() / 2f,
                                center =
                                    Offset(
                                        this.size.width / 2f,
                                        this.size.height / 2f + 2.dp.toPx() * (1f - press),
                                    ),
                            )
                        }
                    }
                    .clip(shape)
                    .background(
                        if (filled) {
                            Brush.verticalGradient(listOf(colors.accentFillTop, colors.accent))
                        } else {
                            Brush.verticalGradient(listOf(colors.scrim, colors.scrim))
                        },
                    )
                    .drawBehind {
                        drawCircle(
                            color =
                                if (filled) {
                                    colors.accentFillBorder
                                } else {
                                    Color.White.copy(alpha = 0.10f)
                                },
                            radius = this.size.minDimension / 2f - 0.5.dp.toPx(),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                        )
                    }
                    .bdFocusRing(0.dp, colors.accent.copy(alpha = 0.24f), focused, circle = true),
            contentAlignment = Alignment.Center,
        ) {
            val iconSize =
                if (filled) {
                    21.dp
                } else if (size == IconButtonScale.Small) {
                    16.dp
                } else {
                    20.dp
                }
            BdIconView(
                icon = icon,
                size = iconSize,
                tint = if (filled) colors.accentInk else colors.ink,
            )
        }
    }
}

@Composable
private fun pressFraction(
    source: InteractionSource,
    enabled: Boolean,
): Float {
    val pressed by source.collectIsPressedAsState()
    return animateFloatAsState(
        targetValue = if (pressed && enabled) 1f else 0f,
        animationSpec =
            tween(
                durationMillis = if (pressed) BdMotion.pressDown else BdMotion.pressUp,
                easing = BdMotion.easeOut,
            ),
        label = "press",
    ).value
}
