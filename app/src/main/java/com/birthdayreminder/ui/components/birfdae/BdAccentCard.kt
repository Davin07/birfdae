package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.util.Locale

/**
 * One accent choice in the Appearance picker.
 *
 * The disc is the accent's own static colour, never the active palette, so all
 * three choices stay legible while any one of them is applied. The selected
 * card gains a 64% accent rim, a 24% outer ring and a 17 dp tick; the tick is
 * an overlay, so selecting never changes the card's bounds.
 *
 * @param accent the accent this card applies
 * @param selected true for the currently applied accent
 * @param onClick applies the accent immediately
 * @param modifier applied to the card
 */
@Composable
fun BdAccentCard(
    accent: BdAccent,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val press = bdPressFraction(source)
    val shape = RoundedCornerShape(16.dp)
    val disc = accent.colors.accent
    val lipOffset by animateFloatAsState(
        targetValue = if (press > 0f) 0f else 2.dp.value,
        animationSpec = tween(if (press > 0f) 90 else 180),
        label = "accentLip",
    )

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = 1f - 0.03f * press
                    scaleY = 1f - 0.03f * press
                }
                .bdFocusRing(16.dp, colors.accent.copy(alpha = 0.55f), focused)
                .selectable(
                    selected = selected,
                    interactionSource = source,
                    indication = null,
                    role = Role.RadioButton,
                    onClick = onClick,
                )
                .semantics {
                    contentDescription = "${accent.name} accent"
                    stateDescription = if (selected) "Selected" else "Not selected"
                }
                .drawBehind {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.34f),
                        topLeft = Offset(0f, lipOffset.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(16.dp.toPx()),
                    )
                    if (selected) {
                        drawRoundRect(
                            color = colors.accent.copy(alpha = 0.24f),
                            size = size,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    }
                }
                .clip(shape)
                .background(colors.scrim)
                .drawBehind {
                    drawRect(
                        brush =
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.05f),
                                    Color.White.copy(alpha = 0.02f),
                                ),
                            ),
                    )
                    drawRoundRect(
                        color =
                            if (selected) {
                                colors.accent.copy(alpha = 0.64f)
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                        topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                        size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                        cornerRadius = CornerRadius(15.5.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                    drawRoundRect(
                        brush =
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                                endY = 2.dp.toPx(),
                            ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), 2.dp.toPx()),
                        cornerRadius = CornerRadius(15.dp.toPx()),
                    )
                },
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, top = 15.dp, bottom = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(46.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = CircleShape,
                            clip = false,
                            ambientColor = Color.Transparent,
                            spotColor = disc.copy(alpha = 0.70f),
                        )
                        .clip(CircleShape)
                        .background(disc)
                        .drawBehind {
                            drawCircle(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.50f), Color.Transparent),
                                        endY = size.height,
                                    ),
                                radius = size.minDimension / 2f - 0.5.dp.toPx(),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        },
            )
            Spacer(Modifier.size(9.dp))
            Text(
                text = accent.name,
                style = BdType.accentName,
                color = colors.ink,
                maxLines = 1,
            )
            Text(
                text = if (selected) "SELECTED" else descriptorOf(accent).uppercase(Locale.US),
                style = BdType.accentDescriptor,
                color = if (selected) colors.accent else colors.muted,
                maxLines = 1,
                modifier = Modifier.offset(y = (-3).dp),
            )
        }

        if (selected) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 16.dp)
                        .size(17.dp)
                        .drawBehind {
                            drawCircle(
                                color = colors.accentLip,
                                radius = size.minDimension / 2f,
                                center = Offset(size.width / 2f, size.height / 2f + 2.dp.toPx()),
                            )
                        }
                        .clip(CircleShape)
                        .background(colors.accent),
                contentAlignment = Alignment.Center,
            ) {
                BdIconView(BdIcon.Check, 10.dp, colors.chipInk)
            }
        }
    }
}

private fun descriptorOf(accent: BdAccent): String =
    when (accent) {
        BdAccent.Aqua -> "Default"
        BdAccent.Rose -> "Warm"
        BdAccent.Jade -> "Calm"
    }
