package com.birthdayreminder.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.birthdayreminder.R

/**
 * The two static font families the design system bundles.
 *
 * Compose variable-font weight selection is API 26+, and the app's minSdk is
 * 21, so every weight is a separate static instance. Weight resolution is then
 * deterministic: 400, 450, 500 and 600 for Space Grotesk; 400, 500, 700 and 800
 * for Inter Tight. [BdType] names only these weights, and `BdTypeTest` fails if
 * a style asks for one the family does not carry — otherwise the platform
 * silently rounds to the nearest face.
 *
 * `R.font.*` are compile-time constants, so a missing resource fails the build
 * rather than falling back at runtime.
 */
val SpaceGrotesk: FontFamily =
    FontFamily(
        Font(R.font.space_grotesk_400, FontWeight(400)),
        Font(R.font.space_grotesk_450, FontWeight(450)),
        Font(R.font.space_grotesk_500, FontWeight(500)),
        Font(R.font.space_grotesk_600, FontWeight(600)),
    )

val InterTight: FontFamily =
    FontFamily(
        Font(R.font.inter_tight_400, FontWeight(400)),
        Font(R.font.inter_tight_500, FontWeight(500)),
        Font(R.font.inter_tight_700, FontWeight(700)),
        Font(R.font.inter_tight_800, FontWeight(800)),
    )
