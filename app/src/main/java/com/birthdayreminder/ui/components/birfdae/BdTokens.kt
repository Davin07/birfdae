package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/** Every spacing value in the design system. */
object BdSpacing {
    val s4 = 4.dp
    val s6 = 6.dp
    val s8 = 8.dp
    val s10 = 10.dp
    val s12 = 12.dp
    val s14 = 14.dp
    val s16 = 16.dp
    val s18 = 18.dp
    val s20 = 20.dp
    val s24 = 24.dp
    val s26 = 26.dp

    /** Page content inset (headings, hero, identity). */
    val gutter = 24.dp

    /** Search, fields, bottom action, back row. */
    val gutterNarrow = 20.dp

    /** Every glass card's horizontal margin. */
    val cardGutter = 18.dp

    /** Before a section heading. */
    val sectionGap = 20.dp

    /** Between stacked blocks inside a screen. */
    val blockGap = 14.dp

    val rowPaddingPanel = 16.dp
    val rowPaddingList = 14.dp
    val statusBar = 44.dp
    val safeBottom = 24.dp
    val navMargin = 16.dp

    /** Air above the glass bar. */
    val navTop = 20.dp

    /** Air below the glass bar, above the system navigation inset. */
    val navBottom = 24.dp
}

/** Every corner radius in the design system. */
object BdRadii {
    val card = 16.dp
    val listStack = 14.dp
    val nav = 18.dp
    val navTab = 13.dp
    val navPill = 28.dp
    val navTabPill = 22.dp
    val chipHero = 20.dp
    val chipPerson = 24.dp
    val chipRow = 10.dp
    val field = 12.dp
    val button = 12.dp
    val toast = 12.dp
    val tile = 12.dp
    val progressSegment = 2.dp

    // Component-specific
    val eyebrow = 13.dp

    /** 38 / 2. */
    val relationshipChip = 19.dp

    /** The 34 dp settings icon well. */
    val well = 11.dp

    /** CircleShape, expressed as a percentage for the caller. */
    val accentTick = 50

    /** CircleShape, expressed as a percentage for the caller. */
    val portrait = 50
}

/** Every control size in the design system. */
object BdSizes {
    val chipRow = 46.dp
    val chipHero = 56.dp
    val chipPerson = 104.dp
    val rowPanel = 78.dp
    val rowList = 52.dp
    val button = 48.dp
    val iconButton = 48.dp
    val iconButtonSmall = 40.dp
    val nav = 66.dp
    val navWidth = 304.dp

    /** The bar spans this share of the screen, capped for wide tablets. */
    val navWidthFraction = 0.62f
    val navMaxWidth = 320.dp

    /** How far the active lens rises above and falls below the bar. */
    val navLensOverhang = 4.dp
    val field = 54.dp
    val search = 46.dp
    val noteFieldMin = 108.dp
    val toggleWidth = 42.dp
    val toggleHeight = 24.dp
    val toggleKnob = 18.dp
    val toggleInset = 3.dp
    val timeline = 72.dp
    val timelineCompact = 56.dp
    val inlineErrorMin = 46.dp
    val monthTile = 56.dp
    val relationshipChip = 38.dp
    val relationshipChipWide = 42.dp
    val calendarCell = 44.dp
    val monthHeader = 34.dp
    val monthHeaderRest = 30.dp
    val stepSegment = 3.dp
    val portrait = 104.dp
    val accentDisc = 46.dp
    val touchTarget = 48.dp
}

/**
 * Durations in milliseconds and the three shared easing curves.
 *
 * Call sites construct the animation: `tween(BdMotion.pressDown, easing = BdMotion.easeOut)`.
 */
object BdMotion {
    val pressDown = 90
    val pressUp = 180
    val stateChange = 140
    val theme = 320
    val chipShared = 340
    val numeralTick = 260
    val stepAdvance = 220
    val reminder = 220
    val navTabIn = 240
    val navTabOut = 200
    val navDetailIn = 300
    val navDetailOut = 240

    /** CSS ease-out. */
    val easeOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)

    /** `cubic-bezier(.2,0,0,1)`. */
    val snap = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** `cubic-bezier(.2,.7,.2,1)`. */
    val tick = CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f)
}

/**
 * Platform reduced-motion flag, provided once by `BdTheme` from
 * `Settings.Global.ANIMATOR_DURATION_SCALE == 0f`. When true every transition
 * collapses to a 0 ms colour or visibility change.
 */
val LocalReduceMotion = staticCompositionLocalOf { false }
