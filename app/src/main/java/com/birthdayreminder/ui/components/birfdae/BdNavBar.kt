package com.birthdayreminder.ui.components.birfdae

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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

/** The birthday cake sits low in its viewBox; lift it in the label stack too. */
private fun BdIcon.opticalOffset(): Dp = if (this == BdIcon.Birthday) (-1).dp else 0.dp

/** The active item's measured magnification inside the lens. */
private const val LENS_MAGNIFICATION = 1.24f

/**
 * The three-tab glass bar from the reference.
 *
 * The bar is a real sheet of smoked glass over the scrolling screen: a 60%
 * scrim, a sheen, a 1 dp rim and a top specular, with no blur layer (the
 * verification phone is API 30). The active indicator is a separate glass lens
 * that overhangs the bar's top and bottom edges, carries its own bright rim,
 * an inner thickness line, a top specular and a faint accent fringe, and shows
 * the active icon and title-case label magnified inside it.
 *
 * The lens follows a horizontal drag and stretches with the drag velocity, then
 * springs to the nearest tab with a small wobble. Bubble position, stretch and
 * the lens content all move in `graphicsLayer` only; the three tab cells never
 * recompose per frame. Every tab crossing and the release tick, as well as a
 * tap, fires the text-handle haptic, and reduced motion snaps the bubble with
 * a 0 ms state change.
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
    val density = LocalDensity.current
    val tabs = BdTab.entries
    var bubblePosition by remember { mutableFloatStateOf(selected.ordinal.toFloat()) }
    var dragging by remember { mutableStateOf(false) }
    var stretch by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(selected.ordinal) }

    // The lens reads the copy nearest its centre while dragging, matching the
    // reference: crossing updates the magnified content, never a per-frame
    // recomposition.
    val lensIndex by remember {
        derivedStateOf { bubblePosition.roundToInt().coerceIn(0, tabs.lastIndex) }
    }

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
                .padding(top = BdSpacing.navTop, bottom = BdSpacing.navBottom),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val barWidth = minOf(maxWidth * BdSizes.navWidthFraction, BdSizes.navMaxWidth)
            Box(
                modifier =
                    Modifier
                        .width(barWidth)
                        .height(BdSizes.nav + BdSizes.navLensOverhang * 2),
            ) {
                val tabWidth = barWidth / tabs.size
                val tabWidthPx = with(density) { tabWidth.toPx() }
                val barWidthPx = with(density) { barWidth.toPx() }
                // Wider than tall, and wider than one tab, as measured from the
                // reference's travelling lens.
                val lensWidth = tabWidth * 1.35f
                val lensWidthPx = with(density) { lensWidth.toPx() }
                val lensEndpointInsetPx = with(density) { 5.dp.toPx() }

                // The bar body: scrim over the live screen, sheen, rim, specular
                // and the hairline, with the existing soft shadow below.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(BdSizes.nav)
                            .align(Alignment.Center)
                            .drawWithCache {
                                val radius = size.height / 2f
                                val scrim = colors.scrim
                                val sheen =
                                    Brush.verticalGradient(
                                        0f to Color.White.copy(alpha = 0.05f),
                                        1f to Color.White.copy(alpha = 0.022f),
                                    )
                                val specular =
                                    Brush.verticalGradient(
                                        0f to Color.White.copy(alpha = 0.14f),
                                        1f to Color.Transparent,
                                        endY = 11.dp.toPx(),
                                    )
                                val rim = Color.White.copy(alpha = 0.075f)
                                val hairline = Color.White.copy(alpha = 0.05f)
                                val shadow =
                                    Brush.verticalGradient(
                                        0.00f to Color.Black.copy(alpha = 0.55f),
                                        0.25f to Color.Black.copy(alpha = 0.275f),
                                        0.60f to Color.Black.copy(alpha = 0.077f),
                                        1.00f to Color.Transparent,
                                    )
                                // Every offset, size and radius is built once, per
                                // cache invalidation, never per frame.
                                val corner = CornerRadius(radius)
                                val lipTopLeft = Offset(0f, 2.dp.toPx())
                                val shadowTopLeft = Offset(14.dp.toPx(), size.height - 2.dp.toPx())
                                val shadowSize = Size(size.width - 28.dp.toPx(), 30.dp.toPx())
                                val shadowCorner = CornerRadius(12.dp.toPx())
                                val specularTopLeft = Offset(1.dp.toPx(), 1.dp.toPx())
                                val specularSize = Size(size.width - 2.dp.toPx(), 11.dp.toPx())
                                val rimTopLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx())
                                val rimSize = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx())
                                val rimCorner = CornerRadius(radius - 0.5.dp.toPx())
                                val hairlineTopLeft = Offset(size.width * 0.12f, size.height - 1.4.dp.toPx())
                                val hairlineSize = Size(size.width * 0.76f, 1.dp.toPx())
                                val hairlineCorner = CornerRadius(0.5.dp.toPx())
                                val rimStroke = Stroke(width = 1.dp.toPx())
                                onDrawBehind {
                                    drawRoundRect(
                                        brush = shadow,
                                        topLeft = shadowTopLeft,
                                        size = shadowSize,
                                        cornerRadius = shadowCorner,
                                    )
                                    drawRoundRect(
                                        color = Color.Black.copy(alpha = 0.40f),
                                        topLeft = lipTopLeft,
                                        size = size,
                                        cornerRadius = corner,
                                    )
                                    drawRoundRect(color = scrim, size = size, cornerRadius = corner)
                                    drawRoundRect(brush = sheen, size = size, cornerRadius = corner)
                                    drawRoundRect(
                                        brush = specular,
                                        topLeft = specularTopLeft,
                                        size = specularSize,
                                        cornerRadius = corner,
                                    )
                                    drawRoundRect(
                                        color = rim,
                                        topLeft = rimTopLeft,
                                        size = rimSize,
                                        cornerRadius = rimCorner,
                                        style = rimStroke,
                                    )
                                    drawRoundRect(
                                        color = hairline,
                                        topLeft = hairlineTopLeft,
                                        size = hairlineSize,
                                        cornerRadius = hairlineCorner,
                                    )
                                }
                            },
                )

                // Tab layer. Every copy stays muted; the lens supplies the active ink.
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(BdSizes.nav)
                            .align(Alignment.Center),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .pointerInput(tabWidthPx) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { offset ->
                                            val nearest = pointerIndex(offset.x, tabWidthPx).roundToInt()
                                            dragging = true
                                            stretch = 0.07f
                                            lastHapticIndex = nearest
                                            bubblePosition = pointerIndex(offset.x, tabWidthPx)
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            bubblePosition = pointerIndex(change.position.x, tabWidthPx)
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
                                    // The lens draws the tab it covers; its muted
                                    // copy would ghost through the glass.
                                    if (tab.ordinal != lensIndex) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center,
                                        ) {
                                            BdIconView(
                                                icon = tab.icon,
                                                size = 22.dp,
                                                tint = colors.muted,
                                                modifier = Modifier.offset(y = tab.icon.opticalOffset()),
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = tab.label,
                                                style = BdType.navLabel,
                                                color = colors.muted,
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

                // The lens sits above the tab layer, so neighbouring labels are
                // covered by its edge exactly as in the reference.
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.CenterStart)
                            .width(lensWidth)
                            .height(BdSizes.nav + BdSizes.navLensOverhang * 2)
                            .clearAndSetSemantics {}
                            .graphicsLayer {
                                val travel =
                                    bubblePosition * tabWidthPx + (tabWidthPx - lensWidthPx) / 2f
                                translationX =
                                    travel.coerceIn(
                                        lensEndpointInsetPx,
                                        (barWidthPx - lensWidthPx - lensEndpointInsetPx)
                                            .coerceAtLeast(lensEndpointInsetPx),
                                    )
                                scaleX = 1f + stretch
                                scaleY = 1f - stretch * 0.18f
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            }
                            .clip(RoundedCornerShape(percent = 50))
                            .drawWithCache {
                                val radius = size.height / 2f
                                val fill =
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.78f),
                                            Color.Black.copy(alpha = 0.90f),
                                        ),
                                    )
                                val specular =
                                    Brush.verticalGradient(
                                        0f to Color.White.copy(alpha = 0.16f),
                                        1f to Color.Transparent,
                                        endY = size.height * 0.40f,
                                    )
                                val rim =
                                    Brush.linearGradient(
                                        colors =
                                            listOf(
                                                Color.White.copy(alpha = 0.88f),
                                                Color.White.copy(alpha = 0.30f),
                                                colors.accent.copy(alpha = 0.55f),
                                                Color.White.copy(alpha = 0.34f),
                                                Color.White.copy(alpha = 0.80f),
                                            ),
                                        start = Offset.Zero,
                                        end = Offset(size.width, size.height),
                                    )
                                val inner = Color.Black.copy(alpha = 0.55f)
                                val corner = CornerRadius(radius)
                                val shadeTopLeft = Offset(0f, 2.dp.toPx())
                                val innerTopLeft = Offset(1.2.dp.toPx(), 1.2.dp.toPx())
                                val innerSize =
                                    Size(size.width - 2.4.dp.toPx(), size.height - 2.4.dp.toPx())
                                val innerCorner = CornerRadius(radius - 1.2.dp.toPx())
                                val outerStroke = Stroke(width = 1.2.dp.toPx())
                                val innerStroke = Stroke(width = 0.6.dp.toPx())
                                onDrawBehind {
                                    drawRoundRect(
                                        color = Color.Black.copy(alpha = 0.38f),
                                        topLeft = shadeTopLeft,
                                        size = size,
                                        cornerRadius = corner,
                                    )
                                    drawRoundRect(brush = fill, size = size, cornerRadius = corner)
                                    drawRoundRect(brush = specular, size = size, cornerRadius = corner)
                                    drawRoundRect(
                                        brush = rim,
                                        size = size,
                                        cornerRadius = corner,
                                        style = outerStroke,
                                    )
                                    drawRoundRect(
                                        color = inner,
                                        topLeft = innerTopLeft,
                                        size = innerSize,
                                        cornerRadius = innerCorner,
                                        style = innerStroke,
                                    )
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    val lensTab = tabs[lensIndex]
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        BdIconView(
                            icon = lensTab.icon,
                            size = 22.dp * LENS_MAGNIFICATION,
                            tint = colors.ink,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lensTab.label,
                            style = BdType.navLabelActive,
                            color = colors.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
        }
    }
}

private fun pointerIndex(
    x: Float,
    tabWidthPx: Float,
): Float = ((x / tabWidthPx) - 0.5f).coerceIn(0f, BdTab.entries.lastIndex.toFloat())
