package com.birthdayreminder.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The measured dark palette for one accent.
 *
 * Nothing derived is a constructor parameter: two instances that differ only in
 * ground must not compare equal because a fill was pre-computed, and
 * [Immutable] cannot prove a `List` field is stable — so the aurora is three
 * fields, not `List<Color>`.
 *
 * @property ground the near-black page fill
 * @property scrim the ground at 60% alpha, with the alpha pre-multiplied in
 * @property ink primary text
 * @property muted secondary text and meta
 * @property accent the theme's one accent, used for flow actions
 * @property accentInk text on [accent]; identical to [chipInk]
 * @property urgent the single urgency hue
 * @property chip date-chip body
 * @property chipHi date-chip gradient top
 * @property chipLo date-chip lip
 * @property chipInk text on the date chip
 * @property bloom1 first aurora colour
 * @property bloom2 second aurora colour
 * @property bloom3 third aurora colour
 * @property bloom1Alpha alpha of [bloom1]
 * @property bloom2Alpha alpha of [bloom2]
 * @property bloom3Alpha alpha of [bloom3]
 */
@Immutable
data class BdColors(
    // ground and glass
    val ground: Color,
    val scrim: Color,
    // text
    val ink: Color,
    val muted: Color,
    // accent family
    val accent: Color,
    val accentInk: Color,
    val urgent: Color,
    // date chip
    val chip: Color,
    val chipHi: Color,
    val chipLo: Color,
    val chipInk: Color,
    // aurora
    val bloom1: Color,
    val bloom2: Color,
    val bloom3: Color,
    val bloom1Alpha: Float,
    val bloom2Alpha: Float,
    val bloom3Alpha: Float,
) {
    /** Top stop of the filled-accent gradient. accent mixed with 14% white. */
    val accentFillTop: Color get() = lerp(accent, Color.White, 0.14f)

    /** 1 dp border of the filled button. accent mixed with 28% black. */
    val accentFillBorder: Color get() = lerp(accent, Color.Black, 0.28f)

    /** The 2 dp hard lip under the filled button. accent mixed with 50% black. */
    val accentLip: Color get() = lerp(accent, Color.Black, 0.50f)

    /** Inline-error fill. */
    val urgentSoft: Color get() = urgent.copy(alpha = 0.14f)

    /** Chip body gradient, three stops, shared by every chip size. */
    val chipStops: List<Color> get() = listOf(chipHi, chip, chip)
}

val AquaBdColors =
    BdColors(
        ground = Color(0xFF0E1216),
        scrim = Color(0x990E1216),
        ink = Color(0xFFEAF2F3),
        muted = Color(0xFF9FADB2),
        accent = Color(0xFF7FE3DA),
        accentInk = Color(0xFF062825),
        urgent = Color(0xFFFF7A9C),
        chip = Color(0xFF9CEBE3),
        chipHi = Color(0xFFB5F2EC),
        chipLo = Color(0xFF5EC6BF),
        chipInk = Color(0xFF062825),
        bloom1 = Color(0xFF3FC9C0),
        bloom2 = Color(0xFF7C6BF0),
        bloom3 = Color(0xFF4C8DFF),
        bloom1Alpha = 0.16f,
        bloom2Alpha = 0.12f,
        bloom3Alpha = 0.10f,
    )

val RoseBdColors =
    BdColors(
        ground = Color(0xFF141014),
        scrim = Color(0x99141014),
        ink = Color(0xFFF3EAEF),
        muted = Color(0xFFB3A3AB),
        accent = Color(0xFFF2A0C0),
        accentInk = Color(0xFF3A1020),
        urgent = Color(0xFFFF6B7A),
        chip = Color(0xFFF7B9D0),
        chipHi = Color(0xFFFFD0E1),
        chipLo = Color(0xFFC97F9F),
        chipInk = Color(0xFF3A1020),
        bloom1 = Color(0xFFE879A6),
        bloom2 = Color(0xFFA78BFA),
        bloom3 = Color(0xFF5B5BD6),
        bloom1Alpha = 0.16f,
        bloom2Alpha = 0.12f,
        bloom3Alpha = 0.10f,
    )

val JadeBdColors =
    BdColors(
        ground = Color(0xFF0F1311),
        scrim = Color(0x990F1311),
        ink = Color(0xFFEAF3EC),
        muted = Color(0xFFA0AFA4),
        accent = Color(0xFF7CE3A1),
        accentInk = Color(0xFF062416),
        urgent = Color(0xFFFF6B81),
        chip = Color(0xFFA8EDBC),
        chipHi = Color(0xFFC4F5D2),
        chipLo = Color(0xFF68C489),
        chipInk = Color(0xFF062416),
        bloom1 = Color(0xFF34D399),
        bloom2 = Color(0xFF2DD4BF),
        bloom3 = Color(0xFF3B82F6),
        bloom1Alpha = 0.14f,
        bloom2Alpha = 0.12f,
        bloom3Alpha = 0.08f,
    )

/**
 * The three selectable accents.
 *
 * @property colors the measured palette for this accent
 */
enum class BdAccent(val colors: BdColors) {
    Aqua(AquaBdColors),
    Rose(RoseBdColors),
    Jade(JadeBdColors),

    ;

    companion object {
        /**
         * Unknown or null storage values fall back to Aqua; never throws.
         *
         * Older writes and hand-edited preferences may use uppercase names, so
         * the lookup is case-insensitive. The stored form remains [name].
         */
        fun fromStorage(raw: String?): BdAccent {
            val value = raw?.trim() ?: return Aqua
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: Aqua
        }
    }
}

val LocalBdColors = staticCompositionLocalOf { AquaBdColors }

/** The target accent for the current theme, before the 320 ms crossfade. */
val LocalBdAccent = staticCompositionLocalOf { BdAccent.Aqua }
