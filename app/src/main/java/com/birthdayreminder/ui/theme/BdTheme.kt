package com.birthdayreminder.ui.theme

import android.app.Activity
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.birthdayreminder.ui.components.birfdae.LocalReduceMotion

/**
 * The app theme: dark-only, one selected accent.
 *
 * There is no `darkTheme` flag, no light scheme and no dynamic colour. The
 * palette is three measured sets ([AquaBdColors], [RoseBdColors],
 * [JadeBdColors]); switching accent crossfades the colour slots for 320 ms and
 * moves nothing else. Reduced motion snaps instead.
 *
 * @param accent the selected accent, defaulting to Aqua
 * @param content the themed screen tree
 */
@Composable
fun BdTheme(
    accent: BdAccent = BdAccent.Aqua,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var reduceMotion by remember(context) { mutableStateOf(isReduceMotionEnabled(context)) }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer =
            object : ContentObserver(Handler(Looper.getMainLooper())) {
                override fun onChange(selfChange: Boolean) {
                    reduceMotion = isReduceMotionEnabled(context)
                }
            }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect

            // The ground is always dark, so the bars are transparent and the
            // glyphs stay light on every API level.
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()

            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    CompositionLocalProvider(
        LocalReduceMotion provides reduceMotion,
        LocalBdAccent provides accent,
    ) {
        val colors = animateThemeColors(accent.colors)
        CompositionLocalProvider(LocalBdColors provides colors) {
            MaterialTheme(
                colorScheme = colors.toColorScheme(),
                typography = Typography,
                content = content,
            )
        }
    }
}

/** Reads the platform animator scale; 0 means snap every app transition. */
private fun isReduceMotionEnabled(context: Context): Boolean =
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    ) == 0f

/**
 * Crossfades the previous palette into [target].
 *
 * Only colour slots animate; size, offset, radius, type and position never do.
 * Under reduced motion the target is returned unchanged.
 *
 * @param target the accent's palette
 * @return the palette for this frame, with every colour at its animated value
 */
@Composable
private fun animateThemeColors(target: BdColors): BdColors {
    if (LocalReduceMotion.current) return target

    val spec = tween<Color>(durationMillis = 320, easing = LinearEasing)

    @Composable
    fun colorOf(b: Color): Color = animateColorAsState(b, spec, label = "theme").value

    val a1 by animateFloatAsState(
        target.bloom1Alpha,
        tween(320, easing = LinearEasing),
        label = "bloom1Alpha",
    )
    val a2 by animateFloatAsState(
        target.bloom2Alpha,
        tween(320, easing = LinearEasing),
        label = "bloom2Alpha",
    )
    val a3 by animateFloatAsState(
        target.bloom3Alpha,
        tween(320, easing = LinearEasing),
        label = "bloom3Alpha",
    )

    return target.copy(
        ground = colorOf(target.ground),
        scrim = colorOf(target.scrim),
        ink = colorOf(target.ink),
        muted = colorOf(target.muted),
        accent = colorOf(target.accent),
        accentInk = colorOf(target.accentInk),
        urgent = colorOf(target.urgent),
        chip = colorOf(target.chip),
        chipHi = colorOf(target.chipHi),
        chipLo = colorOf(target.chipLo),
        chipInk = colorOf(target.chipInk),
        bloom1 = colorOf(target.bloom1),
        bloom2 = colorOf(target.bloom2),
        bloom3 = colorOf(target.bloom3),
        bloom1Alpha = a1,
        bloom2Alpha = a2,
        bloom3Alpha = a3,
    )
}

/**
 * Material 3's semantic slots, mapped once from the app palette.
 *
 * Screens read [LocalBdColors]; this mapping exists so stock Material
 * components inherit the right dark palette. `surfaceVariant` stays the
 * translucent scrim by design; the `surfaceContainer*` steps are opaque
 * because dialogs and pickers need a solid fill.
 *
 * @return the Material 3 dark scheme for these colours
 */
fun BdColors.toColorScheme(): ColorScheme =
    darkColorScheme(
        primary = accent,
        onPrimary = accentInk,
        primaryContainer = lerp(ground, accent, 0.14f),
        onPrimaryContainer = accent,
        secondary = muted,
        onSecondary = ground,
        secondaryContainer = lerp(ground, Color.White, 0.06f),
        onSecondaryContainer = ink,
        tertiary = bloom2,
        onTertiary = accentInk,
        tertiaryContainer = lerp(ground, bloom2, 0.12f),
        onTertiaryContainer = ink,
        error = urgent,
        onError = ground,
        errorContainer = lerp(ground, urgent, 0.14f),
        onErrorContainer = urgent,
        background = ground,
        onBackground = ink,
        surface = ground,
        onSurface = ink,
        surfaceVariant = scrim,
        onSurfaceVariant = muted,
        surfaceTint = accent,
        surfaceBright = lerp(ground, Color.White, 0.06f),
        surfaceDim = ground,
        surfaceContainerLowest = ground,
        surfaceContainerLow = lerp(ground, Color.White, 0.02f),
        surfaceContainer = lerp(ground, Color.White, 0.03f),
        surfaceContainerHigh = lerp(ground, Color.White, 0.045f),
        surfaceContainerHighest = lerp(ground, Color.White, 0.06f),
        outline = lerp(ground, Color.White, 0.18f),
        outlineVariant = lerp(ground, Color.White, 0.08f),
        inverseSurface = ink,
        inverseOnSurface = ground,
        inversePrimary = chip,
        scrim = Color.Black.copy(alpha = 0.60f),
    )
