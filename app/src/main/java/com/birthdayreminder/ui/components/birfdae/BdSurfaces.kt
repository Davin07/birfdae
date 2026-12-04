package com.birthdayreminder.ui.components.birfdae

import android.graphics.RenderEffect
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdColors
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import kotlin.math.abs
import kotlin.math.max
import android.graphics.Shader.TileMode as AndroidTileMode

/**
 * The aurora composition for one screen layout.
 *
 * Centres are per layout, matching the prototype; alpha and colour belong to
 * the theme and never change per screen. The blooms are drawn 1, 2, 3 over the
 * ground.
 */
enum class BdAurora {
    Home,
    List,
    Person,
    Add,
    AddStep1,
    AddStep3,
    Calendar,
    Settings,
    Search,
    Empty,
}

/**
 * Whether the device renders the blurred glass or the opaque fallback.
 *
 * Decided once at app start and provided through [LocalGlassCapability]. The
 * default is opaque, matching DESIGN.md's recommendation for mid-range
 * devices; the two modes must never be mixed on one device.
 */
enum class GlassCapability {
    Blurred,
    Opaque,
}

val LocalGlassCapability = staticCompositionLocalOf { GlassCapability.Opaque }

private val auroraBlooms: Map<BdAurora, List<BloomSpec>> =
    mapOf(
        BdAurora.Home to
            listOf(
                BloomSpec(1, -0.26f, 0.16f, 520f, 430f, 0.72f),
                BloomSpec(2, -0.22f, 0.30f, 420f, 380f, 0.70f),
                BloomSpec(3, 0.18f, -0.12f, 430f, 300f, 0.72f),
            ),
        BdAurora.List to
            listOf(
                BloomSpec(1, -0.30f, 0.25f, 470f, 400f, 0.72f),
                BloomSpec(2, -0.28f, 0.02f, 440f, 400f, 0.70f),
                BloomSpec(3, 0.26f, -0.16f, 380f, 280f, 0.72f),
            ),
        BdAurora.Person to
            listOf(
                BloomSpec(1, 0.44f, 0.26f, 480f, 400f, 0.72f, centered = true),
                BloomSpec(2, -0.26f, 0.38f, 380f, 340f, 0.70f),
                BloomSpec(3, -0.20f, -0.14f, 420f, 330f, 0.72f),
            ),
        BdAurora.Add to
            listOf(
                BloomSpec(1, -0.18f, 0.32f, 380f, 330f, 0.72f),
                BloomSpec(2, -0.24f, 0.10f, 400f, 340f, 0.70f),
                BloomSpec(3, 0.30f, -0.18f, 400f, 300f, 0.72f),
            ),
        BdAurora.AddStep1 to
            listOf(
                BloomSpec(1, 0.50f, 0.30f, 440f, 400f, 0.72f, centered = true),
                BloomSpec(2, -0.30f, 0.02f, 400f, 340f, 0.70f),
                BloomSpec(3, -0.22f, -0.10f, 380f, 300f, 0.72f),
            ),
        BdAurora.AddStep3 to
            listOf(
                BloomSpec(1, -0.20f, 0.36f, 400f, 340f, 0.72f),
                BloomSpec(2, -0.26f, 0.06f, 420f, 360f, 0.70f),
                BloomSpec(3, 0.30f, -0.14f, 380f, 280f, 0.72f),
            ),
        BdAurora.Calendar to
            listOf(
                BloomSpec(1, -0.24f, 0.38f, 400f, 340f, 0.72f),
                BloomSpec(2, -0.26f, 0.08f, 420f, 360f, 0.70f),
                BloomSpec(3, 0.24f, -0.12f, 360f, 260f, 0.72f),
            ),
        BdAurora.Settings to
            listOf(
                BloomSpec(1, -0.28f, 0.14f, 440f, 380f, 0.72f),
                BloomSpec(2, -0.24f, 0.34f, 360f, 320f, 0.70f),
            ),
        BdAurora.Search to
            listOf(
                BloomSpec(1, -0.26f, 0.08f, 420f, 360f, 0.72f),
                BloomSpec(2, -0.24f, 0.30f, 360f, 320f, 0.70f),
            ),
        BdAurora.Empty to
            listOf(
                BloomSpec(1, 0.50f, 0.22f, 520f, 440f, 0.74f, centered = true),
                BloomSpec(2, -0.30f, 0.00f, 380f, 340f, 0.70f),
                BloomSpec(3, -0.26f, 0.02f, 380f, 320f, 0.72f),
            ),
    )

/**
 * One radial bloom in screen-relative CSS geometry.
 *
 * @property slot 1, 2 or 3, selecting the theme colour and alpha
 * @property leftPct CSS `left` as a fraction of screen width
 * @property bottomPct CSS `bottom` as a fraction of screen height
 * @property width CSS width in dp
 * @property height CSS height in dp
 * @property stop the radial gradient's transparent stop
 * @property centered true when the CSS box is translated left by 50% of its
 *   own width (a `left: 44%; transform: translateX(-50%)` box)
 */
private data class BloomSpec(
    val slot: Int,
    val leftPct: Float,
    val bottomPct: Float,
    val width: Float,
    val height: Float,
    val stop: Float,
    val centered: Boolean = false,
)

/**
 * Paints the three static aurora blooms behind a screen.
 *
 * The prototype's 44 px CSS blur is not a layer here: the radial falloff is
 * the blur, and the bloom is drawn once per screen. The shader brushes are
 * built inside `drawWithCache`, so scrolling and high-refresh frames only
 * submit cached draw commands instead of rebuilding three radial gradients.
 */
@Composable
fun BdBloom(
    aurora: BdAurora,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .drawWithCache {
                    val screenWidth = size.width
                    val screenHeight = size.height
                    val paints =
                        auroraBlooms[aurora].orEmpty().map { bloom ->
                            val (color, alpha) =
                                when (bloom.slot) {
                                    1 -> colors.bloom1 to colors.bloom1Alpha
                                    2 -> colors.bloom2 to colors.bloom2Alpha
                                    else -> colors.bloom3 to colors.bloom3Alpha
                                }
                            val boxWidth = bloom.width.dp.toPx()
                            val boxHeight = bloom.height.dp.toPx()
                            val left = screenWidth * bloom.leftPct - if (bloom.centered) boxWidth / 2f else 0f
                            val center =
                                Offset(
                                    left + boxWidth / 2f,
                                    screenHeight - screenHeight * bloom.bottomPct - boxHeight / 2f,
                                )
                            val longest = max(boxWidth, boxHeight)
                            CachedBloom(
                                center = center,
                                radius = longest / 2f,
                                scaleX = boxWidth / longest,
                                scaleY = boxHeight / longest,
                                brush =
                                    Brush.radialGradient(
                                        colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                                        center = center,
                                        radius = longest / 2f,
                                        tileMode = TileMode.Clamp,
                                    ),
                            )
                        }
                    onDrawBehind {
                        paints.forEach { bloom ->
                            scale(scaleX = bloom.scaleX, scaleY = bloom.scaleY, pivot = bloom.center) {
                                drawCircle(
                                    brush = bloom.brush,
                                    radius = bloom.radius,
                                    center = bloom.center,
                                )
                            }
                        }
                    }
                },
    )
}

private data class CachedBloom(
    val center: Offset,
    val radius: Float,
    val scaleX: Float,
    val scaleY: Float,
    val brush: Brush,
)

/** The glass surface variants; the only place their values appear. */
enum class BdGlassVariant(
    val radius: Dp,
    val rimAlpha: Float,
    val sheenTop: Float,
    val sheenBottom: Float,
    val highlightAlpha: Float,
    val lipAlpha: Float,
    val shadowAlpha: Float,
    val blurRadius: Dp,
    val hasShadow: Boolean,
) {
    Card(
        radius = 16.dp,
        rimAlpha = 0.075f,
        sheenTop = 0.05f,
        sheenBottom = 0.022f,
        highlightAlpha = 0.10f,
        lipAlpha = 0.40f,
        shadowAlpha = 0.55f,
        blurRadius = 24.dp,
        hasShadow = true,
    ),
    ListStack(
        radius = 14.dp,
        rimAlpha = 0.07f,
        sheenTop = 0.045f,
        sheenBottom = 0.018f,
        highlightAlpha = 0.08f,
        lipAlpha = 0.36f,
        shadowAlpha = 0.48f,
        blurRadius = 22.dp,
        hasShadow = true,
    ),
    Nav(
        radius = 18.dp,
        rimAlpha = 0.075f,
        sheenTop = 0.05f,
        sheenBottom = 0.022f,
        highlightAlpha = 0.10f,
        lipAlpha = 0.40f,
        shadowAlpha = 0.55f,
        blurRadius = 18.dp,
        hasShadow = true,
    ),
    NavPill(
        radius = 28.dp,
        rimAlpha = 0.09f,
        sheenTop = 0.06f,
        sheenBottom = 0.025f,
        highlightAlpha = 0.12f,
        lipAlpha = 0.45f,
        shadowAlpha = 0.62f,
        blurRadius = 28.dp,
        hasShadow = true,
    ),
    Field(
        radius = 12.dp,
        rimAlpha = 0.09f,
        sheenTop = 0f,
        sheenBottom = 0f,
        highlightAlpha = 0.07f,
        lipAlpha = 0.30f,
        shadowAlpha = 0f,
        blurRadius = 18.dp,
        hasShadow = false,
    ),
    Search(
        radius = 12.dp,
        rimAlpha = 0.09f,
        sheenTop = 0f,
        sheenBottom = 0f,
        highlightAlpha = 0.07f,
        lipAlpha = 0.30f,
        shadowAlpha = 0f,
        blurRadius = 18.dp,
        hasShadow = false,
    ),
}

/**
 * Smoked glass: scrim, white sheen, 1 dp rim, inner top highlight, 2 dp lip
 * and a soft shadow band.
 *
 * The lip is drawn before the clip, so it can fall below the body edge. The
 * variant is the only place the alphas live.
 *
 * @param modifier applied to the surface
 * @param variant card, list stack, nav, field or search
 * @param shape the corner shape; defaults to the variant's radius
 * @param content the surface content
 */
@Composable
fun BdGlassSurface(
    modifier: Modifier = Modifier,
    variant: BdGlassVariant = BdGlassVariant.Card,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(variant.radius),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = LocalBdColors.current
    Box(
        modifier =
            modifier
                .drawWithCache {
                    val radius = variant.radius.toPx()
                    val lipTop = 2.dp.toPx()
                    val lipColor = Color.Black.copy(alpha = variant.lipAlpha)
                    val shadowBrush =
                        if (variant.hasShadow) {
                            val inset = 14.dp.toPx()
                            Brush.verticalGradient(
                                0.00f to Color.Black.copy(alpha = variant.shadowAlpha),
                                0.25f to Color.Black.copy(alpha = variant.shadowAlpha * 0.50f),
                                0.60f to Color.Black.copy(alpha = variant.shadowAlpha * 0.14f),
                                1.00f to Color.Transparent,
                            ) to inset
                        } else {
                            null
                        }
                    onDrawBehind {
                        shadowBrush?.let { (brush, inset) ->
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(inset, size.height - 2.dp.toPx()),
                                size = Size(size.width - inset * 2f, 30.dp.toPx()),
                                cornerRadius = CornerRadius(12.dp.toPx()),
                            )
                        }
                        drawRoundRect(
                            color = lipColor,
                            topLeft = Offset(0f, lipTop),
                            size = size,
                            cornerRadius = CornerRadius(radius),
                        )
                    }
                }
                .clip(shape)
                .drawWithCache {
                    val radius = variant.radius.toPx()
                    val scrim = colors.scrim
                    val sheen =
                        if (variant.sheenTop > 0f) {
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = variant.sheenTop),
                                1f to Color.White.copy(alpha = variant.sheenBottom),
                            )
                        } else {
                            null
                        }
                    val rim = Color.White.copy(alpha = variant.rimAlpha)
                    val highlight =
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = variant.highlightAlpha), Color.Transparent),
                            endY = 2.dp.toPx(),
                        )
                    onDrawBehind {
                        drawRoundRect(color = scrim)
                        sheen?.let { drawRoundRect(brush = it) }
                        drawRoundRect(
                            color = rim,
                            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
                            size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
                            cornerRadius = CornerRadius(radius - 0.5.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawRoundRect(
                            brush = highlight,
                            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                            size = Size(size.width - 2.dp.toPx(), 2.dp.toPx()),
                            cornerRadius = CornerRadius(radius - 1.dp.toPx()),
                        )
                    }
                },
        content = content,
    )
}

/** A 16 dp card surface. */
@Composable
fun BdGlassCard(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    BdGlassSurface(modifier, BdGlassVariant.Card, content = content)
}

/** A 14 dp grouped-list surface. */
@Composable
fun BdGlassStack(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    BdGlassSurface(modifier, BdGlassVariant.ListStack, content = content)
}

/** The 18 dp bottom-navigation surface. */
@Composable
fun BdGlassNav(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    BdGlassSurface(modifier, BdGlassVariant.Nav, content = content)
}

/** A 1 dp rule at the structural hairline alpha. */
@Composable
fun BdHairline(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.07f)),
    )
}

/** 1 dp row separator, full width, white 6%. */
@Composable
fun RowDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.06f)),
    )
}

/** 1 dp group separator, 16 dp inset, white 7%. */
@Composable
fun GroupDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(Color.White.copy(alpha = 0.07f)),
    )
}

/**
 * Dismissible error strip.
 *
 * @param title what failed, in the past tense
 * @param message what to do next
 * @param modifier applied to the strip
 */
@Composable
fun BdInlineError(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    val shape = RoundedCornerShape(BdRadii.toast)
    val density = LocalDensity.current
    val threshold = with(density) { 80.dp.toPx() }
    val fadeDistance = with(density) { 200.dp.toPx() }
    val appeared = remember { androidx.compose.runtime.mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared.value = true }
    val appear by animateFloatAsState(
        targetValue = if (appeared.value) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = BdMotion.easeOut),
        label = "inlineErrorEnter",
    )
    var dragX by remember { mutableFloatStateOf(0f) }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = BdSizes.inlineErrorMin)
                .graphicsLayer {
                    alpha = appear * (1f - (abs(dragX) / fadeDistance).coerceIn(0f, 1f))
                    translationY = (1f - appear) * 12.dp.toPx()
                    translationX = dragX
                }
                .clip(shape)
                .background(colors.urgentSoft)
                .drawBehind {
                    drawRoundRect(
                        color = colors.urgent.copy(alpha = 0.34f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.toast.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                .pointerInput(onDismiss) {
                    if (onDismiss != null) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (abs(dragX) > threshold) {
                                    onDismiss()
                                } else {
                                    dragX = 0f
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount
                            },
                        )
                    }
                }
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                }
                .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.urgent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            BdIconView(BdIcon.Alert, 13.dp, colors.urgent)
        }
        Column {
            Text(title, style = BdType.toastTitle, color = colors.ink)
            Spacer(Modifier.height(2.dp))
            Text(message, style = BdType.toastMeta, color = colors.muted)
        }
    }
}

/**
 * The dark ground and aurora for one screen.
 *
 * Content is inset by the real status-bar height; the aurora itself fills
 * behind the bar.
 *
 * @param aurora the layout's bloom geometry
 * @param modifier applied to the screen root
 * @param content screen content
 */
@Composable
fun BdScreen(
    aurora: BdAurora,
    modifier: Modifier = Modifier,
    blur: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors: BdColors = LocalBdColors.current
    val capability = LocalGlassCapability.current
    val bloomModifier =
        if (blur && capability == GlassCapability.Blurred && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.bloomBlur()
        } else {
            Modifier
        }
    Box(modifier.fillMaxSize().background(colors.ground)) {
        BdBloom(aurora, bloomModifier)
        Box(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars),
            content = content,
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun Modifier.bloomBlur(): Modifier =
    graphicsLayer {
        val radius = 44.dp.toPx()
        renderEffect =
            RenderEffect
                .createBlurEffect(radius, radius, AndroidTileMode.CLAMP)
                .asComposeRenderEffect()
    }

/**
 * A polite success toast in the inline-error grammar.
 *
 * @param title the success headline
 * @param message the detail line
 * @param modifier applied to the strip
 */
@Composable
fun BdToast(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = BdSizes.inlineErrorMin)
                .clip(RoundedCornerShape(BdRadii.toast))
                .background(colors.accent.copy(alpha = 0.14f))
                .drawBehind {
                    drawRoundRect(
                        color = colors.accent.copy(alpha = 0.34f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.toast.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                .semantics { liveRegion = LiveRegionMode.Polite }
                .padding(horizontal = 13.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            BdIconView(BdIcon.Check, 13.dp, colors.accent)
        }
        Column {
            Text(title, style = BdType.toastTitle, color = colors.ink)
            Spacer(Modifier.height(2.dp))
            Text(message, style = BdType.toastMeta, color = colors.muted)
        }
    }
}
