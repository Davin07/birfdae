package com.birthdayreminder.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.ui.components.birfdae.BdAccentCard
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdDateChip
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdPrimaryButton
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.AppearanceViewModel
import java.util.Locale

/**
 * The appearance picker: three accents, a live preview, and where the choice
 * lands.
 *
 * The picker writes immediately; there is no Save. Only colour layers
 * crossfade on a change (320 ms in `BdTheme`), so the cards never move.
 *
 * @param onNavigateBack returns to Settings
 * @param viewModel the selected accent
 */
@Composable
fun AppearanceScreen(
    onNavigateBack: () -> Unit,
    viewModel: AppearanceViewModel = hiltViewModel(),
) {
    val accent by viewModel.accent.collectAsStateWithLifecycle()
    val colors = LocalBdColors.current

    BdScreen(aurora = BdAurora.Settings) {
        Column(Modifier.fillMaxSize().navigationBarsPadding()) {
            Spacer(Modifier.height(6.dp))
            AppearanceAppBar(onNavigateBack)
            Box(Modifier.fillMaxWidth().weight(1f).clipToBounds()) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp),
                ) {
                    Text(
                        text = "Appearance",
                        style = BdType.appearanceTitle,
                        color = colors.ink,
                        modifier =
                            Modifier
                                .padding(start = 24.dp, end = 24.dp, top = 16.dp)
                                .semantics { heading() },
                    )
                    Text(
                        text = "One accent sets the date chips, the action colour and the low glow behind everything.",
                        style = BdType.body.copy(fontSize = 13.sp, lineHeight = 19.5.sp),
                        color = colors.muted,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp).widthIn(max = 300.dp),
                    )

                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text("ACCENT", style = BdType.capsLabel, color = colors.muted)
                        Text(
                            text = "Changes instantly",
                            style = BdType.accentDescriptor.copy(letterSpacing = 0.06.em),
                            color = colors.muted,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BdAccent.entries.forEach { choice ->
                            BdAccentCard(
                                accent = choice,
                                selected = choice == accent,
                                onClick = { viewModel.select(choice) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    LivePreview()
                    WhereItLands()
                    AuroraNote(accent = accent)
                }
            }
        }
    }
}

@Composable
private fun AppearanceAppBar(onNavigateBack: () -> Unit) {
    val colors = LocalBdColors.current
    Box(
        Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 20.dp),
    ) {
        BdIconButton(
            onClick = onNavigateBack,
            icon = BdIcon.Back,
            contentDescription = "Back",
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Text(
            text = "SETTINGS",
            style = BdType.capsLabel.copy(letterSpacing = 0.20.em),
            color = colors.muted,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun LivePreview() {
    val colors = LocalBdColors.current
    BdGlassCard(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth()) {
        Column(Modifier.padding(start = 15.dp, end = 15.dp, top = 13.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("LIVE PREVIEW", style = BdType.capsLabel, color = colors.muted)
                Text(
                    text = "IN 5 DAYS",
                    style = BdType.capsLabel.copy(letterSpacing = 0.10.em),
                    color = colors.accent,
                )
            }
            Spacer(Modifier.height(9.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(56.dp).clearAndSetSemantics {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BdDateChip(top = "NOV", day = 14, size = ChipScale.Hero)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Aarav", style = BdType.rowName, color = colors.ink, maxLines = 1)
                    Spacer(Modifier.height(3.dp))
                    Text("Nephew · turns 9", style = BdType.rowMeta, color = colors.muted, maxLines = 1)
                }
                Spacer(Modifier.size(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("5", style = BdType.countValue, color = colors.urgent, maxLines = 1)
                    Text("days", style = BdType.countUnit, color = colors.urgent, maxLines = 1)
                }
            }
            Spacer(Modifier.height(11.dp))
            BdPrimaryButton(
                text = "Add a birthday",
                onClick = {},
                modifier = Modifier.clearAndSetSemantics {},
                trailingIcon = null,
            )
        }
    }
}

@Composable
private fun WhereItLands() {
    val colors = LocalBdColors.current
    BdGlassCard(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp).fillMaxWidth()) {
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 14.dp)) {
            Text("WHERE IT LANDS", style = BdType.capsLabel, color = colors.muted)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WhereTile(label = "Date chips") {
                    Box(
                        modifier =
                            Modifier
                                .size(26.dp)
                                .drawBehind {
                                    drawRoundRect(
                                        color = colors.chipLo,
                                        topLeft = Offset(0f, 2.dp.toPx()),
                                        size = size,
                                        cornerRadius = CornerRadius(8.dp.toPx()),
                                    )
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(colors.chipHi, colors.chip))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "14",
                            style = BdType.accentName.copy(fontSize = 12.sp, fontWeight = FontWeight(600)),
                            color = colors.chipInk,
                            maxLines = 1,
                        )
                    }
                }
                WhereTile(label = "Actions") {
                    Box(
                        modifier =
                            Modifier
                                .height(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.verticalGradient(listOf(colors.accentFillTop, colors.accent)))
                                .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Add",
                            style = BdType.accentDescriptor.copy(fontSize = 10.5.sp, letterSpacing = 0.06.em),
                            color = colors.chipInk,
                            maxLines = 1,
                        )
                    }
                }
                WhereTile(label = "Aurora") {
                    Row(
                        modifier = Modifier.height(26.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BloomDot(colors.bloom1)
                        BloomDot(colors.bloom2)
                        BloomDot(colors.bloom3)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.WhereTile(
    label: String,
    content: @Composable () -> Unit,
) {
    val colors = LocalBdColors.current
    Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(Modifier.height(26.dp), contentAlignment = Alignment.CenterStart) { content() }
        Text(
            text = label,
            style = BdType.accentDescriptor.copy(fontSize = 10.5.sp, letterSpacing = 0.03.em),
            color = colors.muted,
            maxLines = 1,
        )
    }
}

@Composable
private fun BloomDot(color: Color) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(color))
}

@Composable
private fun AuroraNote(accent: BdAccent) {
    val colors = LocalBdColors.current
    val line =
        when (accent) {
            BdAccent.Aqua -> "AQUA · TEAL / VIOLET / BLUE"
            BdAccent.Rose -> "ROSE · PINK / LILAC / INDIGO"
            BdAccent.Jade -> "JADE · GREEN / TEAL / BLUE"
        }
    BdGlassCard(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp).fillMaxWidth()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 15.dp, bottom = 16.dp)) {
            Text("THE AURORA FOLLOWS", style = BdType.capsLabel, color = colors.accent)
            Spacer(Modifier.height(6.dp))
            Text(
                text =
                    "Same glass, same ink. Only the accent, the date chip, " +
                        "the urgent count and the three low blooms change.",
                style = BdType.body.copy(fontSize = 11.5.sp, lineHeight = 17.825.sp),
                color = colors.ink,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BloomDot(colors.bloom1)
                    BloomDot(colors.bloom2)
                    BloomDot(colors.bloom3)
                }
                Spacer(Modifier.size(3.dp))
                Text(
                    text = line.uppercase(Locale.US),
                    style = BdType.accentDescriptor.copy(letterSpacing = 0.06.em),
                    color = colors.muted,
                    maxLines = 1,
                )
            }
        }
    }
}
