package com.birthdayreminder.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * The Birf Dae type scale.
 *
 * Space Grotesk carries numerals, names and titles; Inter Tight carries body,
 * labels and meta. Sizes, weights, tracking and line heights are exactly the
 * design system's table — do not round a style to the nearest Material slot.
 *
 * Every style disables font padding, centres its line box and enables tabular
 * figures, because the prototype sets `font-variant-numeric: tabular-nums` on
 * the whole phone and digits must not shift during a countdown tick.
 *
 * The smallest rendered size is 11 sp. `10.5` px prototype values ship at 11 sp;
 * nothing else rounds.
 */
@OptIn(ExperimentalTextApi::class)
object BdType {
    private val Base =
        TextStyle(
            platformStyle = PlatformTextStyle(includeFontPadding = false),
            lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
            fontFeatureSettings = "tnum",
        )

    // --- Numerals and display ------------------------------------------------

    val numeralHero =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 176.sp,
            fontWeight = FontWeight(450),
            letterSpacing = (-0.045).em,
            lineHeight = 137.28.sp,
        )

    val numeralEmpty =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 190.sp,
            fontWeight = FontWeight(400),
            letterSpacing = (-0.035).em,
            lineHeight = 152.00.sp,
        )

    val numeralTurning =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 78.sp,
            fontWeight = FontWeight(450),
            letterSpacing = (-0.045).em,
            lineHeight = 60.84.sp,
        )

    val personName =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 46.sp,
            fontWeight = FontWeight(400),
            letterSpacing = (-0.025).em,
            lineHeight = 46.00.sp,
        )

    val heroName =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 33.sp,
            fontWeight = FontWeight(600),
            letterSpacing = (-0.030).em,
            lineHeight = 34.65.sp,
        )

    val pageTitle =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 38.sp,
            fontWeight = FontWeight(400),
            letterSpacing = (-0.025).em,
            lineHeight = 38.00.sp,
        )

    val calendarMonth =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 32.sp,
            fontWeight = FontWeight(500),
            letterSpacing = (-0.030).em,
            lineHeight = 32.00.sp,
        )

    val calendarYear =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 15.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.01.em,
            lineHeight = 15.00.sp,
        )

    val appearanceTitle =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 34.sp,
            fontWeight = FontWeight(500),
            letterSpacing = (-0.035).em,
            lineHeight = 34.68.sp,
        )

    val addTitle =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 29.sp,
            fontWeight = FontWeight(500),
            letterSpacing = (-0.035).em,
            lineHeight = 31.32.sp,
        )

    val sectionTitle =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 15.sp,
            fontWeight = FontWeight(500),
            letterSpacing = (-0.015).em,
            lineHeight = 16.50.sp,
        )

    val wordmark =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 23.sp,
            fontWeight = FontWeight(450),
            letterSpacing = (-0.018).em,
            lineHeight = 23.00.sp,
        )

    // --- Rows and body -------------------------------------------------------

    val rowName =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 16.sp,
            fontWeight = FontWeight(700),
            letterSpacing = (-0.015).em,
            lineHeight = 18.40.sp,
        )

    val rowNameList = rowName.copy(fontSize = 14.sp, lineHeight = 16.10.sp)

    val rowMeta =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.em,
            lineHeight = 11.00.sp,
        )

    val rowMetaList = rowMeta

    val body =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 13.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.em,
            lineHeight = 20.15.sp,
        )

    val helperText =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.em,
            lineHeight = 16.50.sp,
        )

    val countValue =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 19.sp,
            fontWeight = FontWeight(600),
            letterSpacing = (-0.020).em,
            lineHeight = 19.00.sp,
        )

    val countValueList = countValue.copy(fontSize = 13.sp, lineHeight = 13.00.sp)

    val countUnit =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.10.em,
            lineHeight = 13.20.sp,
        )

    val countUnitList = countUnit.copy(letterSpacing = 0.08.em)

    // --- Caps labels ---------------------------------------------------------

    val capsLabel =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.20.em,
            lineHeight = 13.20.sp,
        )

    val eyebrow = capsLabel.copy(letterSpacing = 0.18.em)
    val dateLabel = capsLabel.copy(letterSpacing = 0.19.em)
    val linkLabel = capsLabel.copy(letterSpacing = 0.14.em)
    val stepLabel = capsLabel.copy(letterSpacing = 0.18.em)
    val monthHeaderLabel = capsLabel.copy(letterSpacing = 0.20.em)
    val monthHeaderCount = capsLabel.copy(letterSpacing = 0.10.em)
    val monthTileLabel = capsLabel.copy(letterSpacing = 0.10.em)
    val monthTileCount = capsLabel.copy(letterSpacing = 0.06.em, lineHeight = 11.00.sp)
    val fieldLabel = capsLabel.copy(letterSpacing = 0.18.em)
    val noteLabel = capsLabel.copy(letterSpacing = 0.20.em)

    // --- Date chip -----------------------------------------------------------

    val chipMonthRow =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.12.em,
            lineHeight = 11.00.sp,
        )

    val chipMonthHero = chipMonthRow

    val chipMonthPerson =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 19.2.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.16.em,
            lineHeight = 19.20.sp,
        )

    val chipDayRow =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 18.4.sp,
            fontWeight = FontWeight(800),
            letterSpacing = (-0.015).em,
            lineHeight = 18.40.sp,
        )

    val chipDayHero =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 22.4.sp,
            fontWeight = FontWeight(800),
            letterSpacing = (-0.015).em,
            lineHeight = 22.40.sp,
        )

    val chipDayPerson =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 41.6.sp,
            fontWeight = FontWeight(800),
            letterSpacing = (-0.030).em,
            lineHeight = 41.60.sp,
        )

    // --- Buttons and nav -----------------------------------------------------

    val primaryButton =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 13.5.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.01.em,
            lineHeight = 13.50.sp,
        )

    val secondaryButton =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 12.5.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.01.em,
            lineHeight = 12.50.sp,
        )

    val navLabel =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.01.em,
            lineHeight = 13.20.sp,
        )

    /** The active tab inside the lens: [navLabel] at the measured magnification. */
    val navLabelActive =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 13.5.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.01.em,
            lineHeight = 15.sp,
        )

    // --- Settings, fields and errors ----------------------------------------

    val settingsRowTitle =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 13.sp,
            fontWeight = FontWeight(700),
            letterSpacing = (-0.005).em,
            lineHeight = 13.00.sp,
        )

    val settingsRowMeta =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.em,
            lineHeight = 15.95.sp,
        )

    val settingsRowValue =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.5.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.em,
            lineHeight = 13.80.sp,
        )

    val fieldValue =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 16.sp,
            fontWeight = FontWeight(700),
            letterSpacing = (-0.010).em,
            lineHeight = 16.00.sp,
        )

    val fieldPlaceholder =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 14.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.em,
            lineHeight = 14.00.sp,
        )

    val fieldHint =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(500),
            letterSpacing = 0.06.em,
            lineHeight = 13.20.sp,
        )

    val toastTitle =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.5.sp,
            fontWeight = FontWeight(700),
            letterSpacing = (-0.005).em,
            lineHeight = 11.50.sp,
        )

    val toastMeta =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(400),
            letterSpacing = 0.em,
            lineHeight = 14.85.sp,
        )

    // --- Timeline, chips and calendar ---------------------------------------

    val timelineDate =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.02.em,
            lineHeight = 11.00.sp,
        )

    val timelineLabel =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.10.em,
            lineHeight = 11.00.sp,
        )

    val relationshipChip =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.5.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.em,
            lineHeight = 11.50.sp,
        )

    val calendarDay =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 13.sp,
            // Inter Tight ships 400/500/700/800; the scale's 600 resolves to the
            // 700 face. Name that face so nothing rounds silently at runtime.
            fontWeight = FontWeight(700),
            letterSpacing = 0.em,
            lineHeight = 13.00.sp,
        )

    val weekdayLabel =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(800),
            letterSpacing = 0.12.em,
            lineHeight = 13.20.sp,
        )

    // --- Appearance ----------------------------------------------------------

    val accentName =
        Base.copy(
            fontFamily = SpaceGrotesk,
            fontSize = 12.5.sp,
            fontWeight = FontWeight(500),
            letterSpacing = (-0.005).em,
            lineHeight = 15.60.sp,
        )

    val accentDescriptor =
        Base.copy(
            fontFamily = InterTight,
            fontSize = 11.sp,
            fontWeight = FontWeight(700),
            letterSpacing = 0.10.em,
            lineHeight = 11.00.sp,
        )
}

/**
 * Material 3's slots, mapped by descending size so no stock component picks up
 * a numeral. Screens use [BdType]; this only exists so `AlertDialog`, pickers
 * and progress labels do not fall back to Roboto.
 */
val Typography =
    Typography(
        displayLarge = BdType.personName,
        displayMedium = BdType.pageTitle,
        displaySmall = BdType.appearanceTitle,
        headlineLarge = BdType.heroName,
        headlineMedium = BdType.calendarMonth,
        headlineSmall = BdType.addTitle,
        titleLarge = BdType.wordmark,
        titleMedium = BdType.countValue,
        titleSmall = BdType.rowName,
        bodyLarge = BdType.fieldValue,
        bodyMedium = BdType.body,
        bodySmall = BdType.rowMeta,
        labelLarge = BdType.primaryButton,
        labelMedium = BdType.secondaryButton,
        labelSmall = BdType.capsLabel,
    )

// --- Card artifact ---------------------------------------------------------
//
// The card is the one surface the user exports, and it is rendered to a bitmap
// as well as shown on screen. It keeps a fixed typographic identity until it is
// ported, so these styles do not follow the screen scale or the accent.

/** The name on the card: Space Grotesk 38 / 600. */
val CardArtifactName =
    TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.02).em,
    )

/** The message on the card: Space Grotesk 19 / 500 / 1.35. */
val CardArtifactQuote =
    TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 25.65.sp,
        letterSpacing = 0.0.em,
    )

/** The attribution on the card: Inter Tight 11 / 700. */
val CardArtifactSignature =
    TextStyle(
        fontFamily = InterTight,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.03.em,
    )
