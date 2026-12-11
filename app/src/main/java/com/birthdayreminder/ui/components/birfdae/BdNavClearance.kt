package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

/**
 * Bottom clearance for a scrolling screen that runs under the glass nav bar.
 *
 * The value is the bar's real footprint, not a copy of today's height: the
 * air above it, the bar itself and the air below it, plus whatever height the
 * system navigation bar occupies on this device. When the bar grows or gains
 * its lens overhang, every screen follows through [BdSizes.nav] and
 * [BdSizes.navLensOverhang].
 */
@Composable
fun bdNavBarClearance(): Dp {
    val navigationBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return BdSpacing.navTop + BdSizes.nav + BdSizes.navLensOverhang * 2 + BdSpacing.navBottom + navigationBar
}
