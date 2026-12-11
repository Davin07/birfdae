package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * A caps-labelled settings group inside one glass card.
 *
 * @param title the group label
 * @param modifier applied to the group
 * @param content the rows
 */
@Composable
fun BdSettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth()) {
        BdCapsLabel(title, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp))
        Spacer(Modifier.height(4.dp))
        Column(content = content)
    }
}

/**
 * A 56 dp settings row with an optional 34 dp icon well.
 *
 * @param title the row title
 * @param subtitle optional second line
 * @param modifier applied to the row
 * @param enabled false renders at 38%
 * @param showDivider draws the 1 dp group separator above
 * @param onClick makes the row clickable and adds a chevron when no trailing
 *   content is supplied
 * @param trailing optional trailing content
 * @param icon optional icon in the 34 dp well
 */
@Composable
fun BdSettingsRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    icon: BdIcon? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val press = bdPressFraction(source, enabled)
    Column(modifier.fillMaxWidth()) {
        if (showDivider) {
            GroupDivider()
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White.copy(alpha = 0.045f * press))
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = source,
                                indication = null,
                                enabled = enabled,
                                onClick = onClick,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                SettingsWell(icon)
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = BdType.settingsRowTitle,
                    color = colors.ink,
                    maxLines = 1,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = BdType.settingsRowMeta,
                        color = colors.muted,
                        maxLines = 1,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                BdIconView(BdIcon.ChevronRight, 12.dp, colors.ink.copy(alpha = 0.55f))
            }
        }
    }
}

/**
 * A 56 dp settings row with a trailing toggle.
 *
 * @param title the row title
 * @param checked current value
 * @param onCheckedChange invoked with the new value
 * @param subtitle optional second line
 * @param modifier applied to the row
 * @param showDivider draws the separator above
 */
@Composable
fun BdSettingsToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val colors = LocalBdColors.current
    Column(modifier.fillMaxWidth()) {
        if (showDivider) {
            GroupDivider()
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = BdType.settingsRowTitle, color = colors.ink, maxLines = 1)
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, style = BdType.settingsRowMeta, color = colors.muted, maxLines = 1)
                }
            }
            BdToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                label = title,
            )
        }
    }
}

@Composable
private fun SettingsWell(icon: BdIcon) {
    val colors = LocalBdColors.current
    Box(
        modifier =
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(BdRadii.well))
                .background(Color.White.copy(alpha = 0.06f))
                .drawBehind {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.06f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.well.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        BdIconView(icon, 17.dp, colors.accent)
    }
}
