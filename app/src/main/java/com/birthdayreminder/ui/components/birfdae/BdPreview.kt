package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdTheme
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The preview host for every primitive: Aqua by default, dark ground, theme
 * installed.
 *
 * @param accent the accent to preview
 * @param content the primitive being previewed
 */
@Composable
fun BdPreview(
    accent: BdAccent = BdAccent.Aqua,
    content: @Composable () -> Unit,
) {
    BdTheme(accent = accent) {
        Box(
            modifier = Modifier.fillMaxSize().background(LocalBdColors.current.ground),
        ) {
            content()
        }
    }
}
