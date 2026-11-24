package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.card.CardTone
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * A 46 dp option pill: scrim when unselected, chip gradient with a 2 dp lip
 * when selected.
 *
 * Wraps to a 48 dp touch target.
 *
 * @param label one-line label
 * @param selected selected state
 * @param onClick invoked on click
 * @param modifier applied to the chip
 */
@Composable
fun BdChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val press = bdPressFraction(source, enabled)
    val shape = RoundedCornerShape(23.dp)

    Box(
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .height(46.dp)
                    .graphicsLayer {
                        scaleX = 1f - 0.03f * press
                        scaleY = 1f - 0.03f * press
                        alpha = if (enabled) 1f else 0.38f
                    }
                    .bdFocusRing(23.dp, colors.ink.copy(alpha = 0.40f), focused)
                    .drawBehind {
                        if (selected) {
                            drawRoundRect(
                                color = colors.chipLo,
                                topLeft = Offset(0f, 2.dp.toPx() * (1f - press)),
                                size = size,
                                cornerRadius = CornerRadius(23.dp.toPx()),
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
                            Brush.verticalGradient(listOf(colors.scrim, colors.scrim))
                        },
                    )
                    .drawBehind {
                        if (selected) {
                            drawRoundRect(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.40f), Color.Transparent),
                                        endY = 1.dp.toPx(),
                                    ),
                                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                                size = Size(size.width - 2.dp.toPx(), 1.dp.toPx()),
                                cornerRadius = CornerRadius(22.dp.toPx()),
                            )
                        } else {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.10f),
                                size = size,
                                cornerRadius = CornerRadius(23.dp.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                    .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = BdType.relationshipChip,
                color = if (selected) colors.chipInk else colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                softWrap = false,
            )
        }
    }
}

/**
 * A horizontally scrolling single-select chip row.
 *
 * @param chips the options
 * @param selected the current choice, or null
 * @param labelOf what each option shows
 * @param onSelect invoked with the tapped option
 * @param modifier applied to the row
 * @param trailingLabel optional trailing action label
 * @param trailingAction invoked by the trailing action
 */
@Composable
fun <T> BdChipRow(
    chips: List<T>,
    selected: T?,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    trailingLabel: String? = null,
    trailingAction: (() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        chips.forEach { chip ->
            BdChip(
                label = labelOf(chip),
                selected = chip == selected,
                onClick = { onSelect(chip) },
            )
        }
        if (trailingLabel != null && trailingAction != null) {
            BdActionChip(label = trailingLabel, onClick = trailingAction)
        }
    }
}

/**
 * A 38 dp relationship chip, or the 42 dp grid variant.
 *
 * @param text one-line label
 * @param selected selected state
 * @param onClick invoked on click
 * @param modifier applied to the chip
 * @param wide 42 dp grid form
 */
@Composable
fun BdRelationChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    wide: Boolean = false,
    enabled: Boolean = true,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val press = bdPressFraction(source, enabled)
    val height = if (wide) BdSizes.relationshipChipWide else BdSizes.relationshipChip
    val horizontal = if (wide) 6.dp else 15.dp
    val shape = RoundedCornerShape(BdRadii.relationshipChip)

    Box(
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = source,
                    indication = null,
                    enabled = enabled,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .then(if (wide) Modifier.fillMaxWidth() else Modifier.widthIn(min = 56.dp))
                    .height(height)
                    .graphicsLayer {
                        scaleX = 1f - 0.03f * press
                        scaleY = 1f - 0.03f * press
                        alpha = if (enabled) 1f else 0.38f
                    }
                    .bdFocusRing(BdRadii.relationshipChip, colors.ink.copy(alpha = 0.40f), focused)
                    .drawBehind {
                        if (selected) {
                            drawRoundRect(
                                color = colors.chipLo,
                                topLeft = Offset(0f, 2.dp.toPx() * (1f - press)),
                                size = size,
                                cornerRadius = CornerRadius(BdRadii.relationshipChip.toPx()),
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
                            Brush.verticalGradient(listOf(colors.scrim, colors.scrim))
                        },
                    )
                    .drawBehind {
                        if (selected) {
                            drawRoundRect(
                                brush =
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = 0.40f), Color.Transparent),
                                        endY = 1.dp.toPx(),
                                    ),
                                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                                size = Size(size.width - 2.dp.toPx(), 1.dp.toPx()),
                                cornerRadius = CornerRadius(BdRadii.relationshipChip.toPx() - 1.dp.toPx()),
                            )
                        } else {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.10f),
                                size = size,
                                cornerRadius = CornerRadius(BdRadii.relationshipChip.toPx()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                    .padding(horizontal = horizontal),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = text,
                style = BdType.relationshipChip,
                color = if (selected) colors.chipInk else colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                softWrap = false,
            )
        }
    }
}

/**
 * The share-card tone selector, with the trailing "Another" action and the
 * unfilled re-roll button.
 *
 * @param selected the current tone
 * @param onSelect invoked with the chosen tone
 * @param onReroll invoked by "Another" and the refresh button
 * @param modifier applied to the row
 */
@Composable
fun BdToneChipRow(
    selected: CardTone,
    onSelect: (CardTone) -> Unit,
    onReroll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CardTone.entries.forEach { tone ->
            BdChip(
                label = tone.label,
                selected = tone == selected,
                onClick = { onSelect(tone) },
            )
        }
        BdActionChip(label = "Another", onClick = onReroll)
        BdIconButton(
            onClick = onReroll,
            icon = BdIcon.Refresh,
            contentDescription = "Try another line",
            size = IconButtonScale.Regular,
        )
    }
}

@Composable
private fun BdActionChip(
    label: String,
    onClick: () -> Unit,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val press = bdPressFraction(source)
    val shape = RoundedCornerShape(23.dp)

    Box(
        modifier =
            Modifier
                .minimumInteractiveComponentSize()
                .clickable(
                    interactionSource = source,
                    indication = null,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .height(46.dp)
                    .graphicsLayer {
                        scaleX = 1f - 0.03f * press
                        scaleY = 1f - 0.03f * press
                    }
                    .bdFocusRing(23.dp, colors.ink.copy(alpha = 0.40f), focused)
                    .clip(shape)
                    .drawBehind {
                        drawRoundRect(
                            color = colors.accent.copy(alpha = 0.46f),
                            size = size,
                            cornerRadius = CornerRadius(23.dp.toPx()),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                        )
                    }
                    .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = label,
                style = BdType.relationshipChip,
                color = colors.accent,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}
