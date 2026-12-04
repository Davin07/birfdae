package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The three navigation destinations.
 *
 * @property label the accessible name and the visible short label
 * @property icon the tab glyph
 */
enum class BdTab(
    val label: String,
    val icon: BdIcon,
) {
    Birthdays("Birthdays", BdIcon.Birthday),
    Calendar("Calendar", BdIcon.Calendar),
    Settings("Settings", BdIcon.Settings),
}

private val liquidSpring =
    spring<Float>(
        dampingRatio = 0.66f,
        stiffness = 420f,
    )

private val iconSpring =
    spring<Float>(
        dampingRatio = 0.64f,
        stiffness = 520f,
    )

/** The birthday cake sits low in its viewBox; lift it in the label stack too. */
private fun BdIcon.opticalOffset(): Dp = if (this == BdIcon.Birthday) (-1).dp else 0.dp

/**
 * The labelled three-tab glass bar from the reference: a soft translucent pill,
 * a dark active capsule with a bright travelling rim, and labels under each icon.
 *
 * The capsule follows a horizontal drag and stretches with the drag velocity,
 * then springs to the nearest tab with a small wobble. Every tab crossing and
 * the release tick, as well as a tap, fires the text-handle haptic. Bubble
 * position and stretch are read only inside `graphicsLayer`, so dragging does
 * not recompose the three label cells on every move.
 *
 * @param selected the active tab
 * @param onSelect invoked with the chosen tab
 * @param modifier applied to the bar wrapper
 */
@Composable
fun BdNavBar(
    selected: BdTab,
    onSelect: (BdTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val reduceMotion = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val tabs = BdTab.entries
    var bubblePosition by remember { mutableFloatStateOf(selected.ordinal.toFloat()) }
    var dragging by remember { mutableStateOf(false) }
    var stretch by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(selected.ordinal) }
    val rimAlpha = if (dragging) 0.88f else 0.58f

    fun selectTab(tab: BdTab) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onSelect(tab)
    }

    LaunchedEffect(selected, dragging) {
        if (!dragging) {
            val target = selected.ordinal.toFloat()
            if (reduceMotion) {
                bubblePosition = target
            } else {
                animate(
                    initialValue = bubblePosition,
                    targetValue = target,
                    animationSpec = liquidSpring,
                ) { value, _ ->
                    bubblePosition = value
                }
            }
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 20.dp, bottom = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        BdGlassSurface(
            modifier =
                Modifier
                    .width(BdSizes.navWidth)
                    .height(BdSizes.nav),
            variant = BdGlassVariant.NavPill,
            shape = RoundedCornerShape(percent = 50),
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().padding(4.dp),
            ) {
                val tabWidth = maxWidth / tabs.size
                val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
                val bubbleWidth = tabWidth - 8.dp
                val bubbleWidthPx = with(LocalDensity.current) { bubbleWidth.toPx() }

                fun pointerIndex(x: Float): Float = ((x / tabWidthPx) - 0.5f).coerceIn(0f, tabs.lastIndex.toFloat())

                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .pointerInput(tabWidthPx) {
                                detectHorizontalDragGestures(
                                    onDragStart = { offset ->
                                        val nearest = pointerIndex(offset.x).roundToInt()
                                        dragging = true
                                        stretch = 0.07f
                                        lastHapticIndex = nearest
                                        bubblePosition = pointerIndex(offset.x)
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        bubblePosition = pointerIndex(change.position.x)
                                        stretch =
                                            (abs(dragAmount) / tabWidthPx * 2.5f)
                                                .coerceIn(0.035f, 0.18f)
                                        val nearest = bubblePosition.roundToInt()
                                        if (nearest != lastHapticIndex) {
                                            lastHapticIndex = nearest
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    },
                                    onDragEnd = {
                                        val target =
                                            bubblePosition
                                                .roundToInt()
                                                .coerceIn(0, tabs.lastIndex)
                                        dragging = false
                                        stretch = 0f
                                        selectTab(tabs[target])
                                    },
                                    onDragCancel = {
                                        dragging = false
                                        stretch = 0f
                                    },
                                )
                            },
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(bubbleWidth)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    translationX =
                                        bubblePosition * tabWidthPx + (tabWidthPx - bubbleWidthPx) / 2f
                                    scaleX = 1f + stretch
                                    scaleY = 1f - stretch * 0.18f
                                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                                }
                                .drawWithCache {
                                    val radius = size.height / 2f
                                    val fill =
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.24f),
                                                Color.Black.copy(alpha = 0.38f),
                                            ),
                                        )
                                    val rim =
                                        Brush.linearGradient(
                                            colors =
                                                listOf(
                                                    Color.White.copy(alpha = rimAlpha),
                                                    Color.White.copy(alpha = 0.18f),
                                                    colors.accent.copy(alpha = 0.42f),
                                                    Color.White.copy(alpha = 0.20f),
                                                    Color.White.copy(alpha = rimAlpha * 0.82f),
                                                ),
                                            start = Offset.Zero,
                                            end = Offset(size.width, size.height),
                                        )
                                    val inner =
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.09f),
                                                Color.Transparent,
                                            ),
                                        )
                                    onDrawBehind {
                                        drawRoundRect(
                                            color = Color.Black.copy(alpha = 0.34f),
                                            topLeft = Offset(0f, 3.dp.toPx()),
                                            size = Size(size.width, size.height),
                                            cornerRadius = CornerRadius(radius),
                                        )
                                        drawRoundRect(
                                            brush = fill,
                                            size = size,
                                            cornerRadius = CornerRadius(radius),
                                        )
                                        drawRoundRect(
                                            brush = inner,
                                            size = size,
                                            cornerRadius = CornerRadius(radius),
                                        )
                                        drawRoundRect(
                                            brush = rim,
                                            size = size,
                                            cornerRadius = CornerRadius(radius),
                                            style = Stroke(width = 1.15.dp.toPx()),
                                        )
                                    }
                                },
                    )

                    Row(modifier = Modifier.fillMaxSize()) {
                        tabs.forEach { tab ->
                            val active = tab == selected
                            val source = remember { MutableInteractionSource() }
                            val pressed by source.collectIsPressedAsState()
                            val press =
                                animateFloatAsState(
                                    targetValue = if (pressed) 1f else 0f,
                                    animationSpec =
                                        tween(
                                            durationMillis =
                                                if (pressed) BdMotion.pressDown else BdMotion.pressUp,
                                            easing = BdMotion.easeOut,
                                        ),
                                    label = "navPress",
                                )
                            val tint by animateColorAsState(
                                targetValue = if (active) colors.accent else colors.muted,
                                animationSpec =
                                    tween(
                                        durationMillis = if (reduceMotion) 0 else BdMotion.stateChange,
                                        easing = BdMotion.easeOut,
                                    ),
                                label = "navTint",
                            )
                            val iconScale =
                                animateFloatAsState(
                                    targetValue = if (active) 1.08f else 1f,
                                    animationSpec = iconSpring,
                                    label = "navIcon",
                                )

                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .graphicsLayer {
                                            val value = press.value
                                            scaleX = 1f - 0.018f * value
                                            scaleY = 1f - 0.018f * value
                                        }
                                        .selectable(
                                            selected = active,
                                            interactionSource = source,
                                            indication = null,
                                            role = Role.Tab,
                                            onClick = { selectTab(tab) },
                                        )
                                        .clearAndSetSemantics {
                                            contentDescription = tab.label
                                            role = Role.Tab
                                            this.selected = active
                                            onClick {
                                                selectTab(tab)
                                                true
                                            }
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    BdIconView(
                                        icon = tab.icon,
                                        size = 20.dp,
                                        tint = tint,
                                        modifier =
                                            Modifier
                                                .offset(y = tab.icon.opticalOffset())
                                                .graphicsLayer {
                                                    scaleX = iconScale.value
                                                    scaleY = iconScale.value
                                                },
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tab.label.uppercase(Locale.US),
                                        style = BdType.navLabel,
                                        color = tint,
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
