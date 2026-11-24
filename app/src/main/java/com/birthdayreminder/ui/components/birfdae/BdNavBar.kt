package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.util.Locale

/**
 * The three navigation destinations.
 *
 * @property label sentence-case label, uppercased visually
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

/**
 * The 62 dp three-tab glass navigation bar.
 *
 * Owns the navigation-bar inset and the 24 dp clear band below.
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
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 24.dp),
    ) {
        BdGlassNav(Modifier.fillMaxWidth().height(BdSizes.nav)) {
            Row(
                modifier = Modifier.fillMaxSize().padding(5.dp),
            ) {
                BdTab.entries.forEach { tab ->
                    val active = tab == selected
                    val shape = RoundedCornerShape(BdRadii.navTab)
                    val source = remember { MutableInteractionSource() }
                    val press = bdPressFraction(source)
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(shape)
                                .background(
                                    if (active) {
                                        colors.accent.copy(alpha = 0.14f + 0.03f * press)
                                    } else {
                                        Color.White.copy(alpha = 0.04f * press)
                                    },
                                )
                                .then(
                                    if (active) {
                                        Modifier.border(1.dp, colors.accent.copy(alpha = 0.24f), shape)
                                    } else {
                                        Modifier
                                    },
                                )
                                .selectable(
                                    selected = active,
                                    interactionSource = source,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelect(tab) },
                                )
                                .clearAndSetSemantics {
                                    contentDescription = tab.label
                                    role = Role.Tab
                                    this.selected = active
                                    onClick {
                                        onSelect(tab)
                                        true
                                    }
                                },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        BdIconView(
                            icon = tab.icon,
                            size = 20.dp,
                            tint =
                                if (active) {
                                    colors.accent.copy(alpha = 0.85f)
                                } else {
                                    colors.muted
                                },
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tab.label.uppercase(Locale.US),
                            style = BdType.navLabel,
                            color = if (active) colors.accent else colors.muted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
