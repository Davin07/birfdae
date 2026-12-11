package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.util.Locale

/**
 * A section heading with an optional accent action.
 *
 * @param title the 15 sp heading
 * @param modifier applied to the header
 * @param actionLabel optional uppercase action
 * @param onAction invoked by the action
 */
@Composable
fun BdSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title,
            style = BdType.sectionTitle,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            val source = remember { MutableInteractionSource() }
            val press = bdPressFraction(source)
            val focused by source.collectIsFocusedAsState()
            Box(
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .bdFocusRing(6.dp, colors.accent.copy(alpha = 0.24f), focused)
                        .clickable(
                            interactionSource = source,
                            indication = null,
                            onClick = onAction,
                        ),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    text = actionLabel.uppercase(Locale.US),
                    style = BdType.linkLabel,
                    color = colors.accent.copy(alpha = if (press > 0f) 0.80f else 1f),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * A flow toolbar: back affordance, 29 sp title, trailing slot.
 *
 * @param title the flow title
 * @param modifier applied to the toolbar
 * @param onBackClick optional back action
 * @param trailing optional trailing content
 */
@Composable
fun BdToolbar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBackClick != null) {
            BdIconButton(
                onClick = onBackClick,
                icon = BdIcon.Back,
                contentDescription = "Back",
            )
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = BdType.addTitle,
            color = colors.ink,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/**
 * A lighter section label with an optional action.
 *
 * @param title the label
 * @param modifier applied to the row
 * @param actionLabel optional action text
 * @param onActionClick invoked by the action
 */
@Composable
fun BdSectionLabel(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, style = BdType.sectionTitle, color = colors.ink)
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel.uppercase(Locale.US),
                style = BdType.linkLabel,
                color = colors.accent,
                modifier =
                    Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onActionClick)
                        .padding(4.dp),
            )
        }
    }
}

/**
 * A caps label, muted by default.
 *
 * @param text the label
 * @param modifier applied to the text
 * @param accent true renders the accent instead of muted
 */
@Composable
fun BdCapsLabel(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val colors = LocalBdColors.current
    Text(
        text = text.uppercase(Locale.US),
        modifier = modifier,
        style = BdType.capsLabel,
        color = if (accent) colors.accent else colors.muted,
        maxLines = 1,
    )
}

/**
 * A 26 dp caps pill: scrim, 1 dp rim, no backdrop layer.
 *
 * @param text the label
 * @param modifier applied to the pill
 */
@Composable
fun BdCapsPill(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val shape = RoundedCornerShape(BdRadii.eyebrow)
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(colors.scrim)
                .drawBehind {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.10f),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(BdRadii.eyebrow.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                }
                .padding(horizontal = 11.dp, vertical = 0.dp)
                .heightIn(min = 26.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(Locale.US),
            style = BdType.eyebrow,
            color = colors.ink,
            maxLines = 1,
        )
    }
}

/**
 * The three-segment wizard progress bar.
 *
 * @param step the active step, 1..total
 * @param modifier applied to the row
 * @param total total segments
 */
@Composable
fun BdStepProgress(
    step: Int,
    modifier: Modifier = Modifier,
    total: Int = 3,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .semantics { contentDescription = "Step $step of $total" },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(total) { index ->
            val target = if (index < step) 1f else 0f
            val fill by animateFloatAsState(
                targetValue = target,
                animationSpec = tween(durationMillis = 260, easing = BdMotion.easeOut),
                label = "stepFill$index",
            )
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(BdRadii.progressSegment))
                        .background(Color.White.copy(alpha = 0.12f))
                        .drawBehind {
                            if (fill > 0f) {
                                drawRoundRect(
                                    color = colors.accent.copy(alpha = fill),
                                    size = size,
                                    cornerRadius = CornerRadius(BdRadii.progressSegment.toPx()),
                                )
                            }
                        },
            )
        }
    }
}
