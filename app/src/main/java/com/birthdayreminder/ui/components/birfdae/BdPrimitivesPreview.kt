package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.card.CardTone
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.LocalDate

/**
 * The primitive gallery.
 *
 * Every component below renders against the real Aqua theme at the design's
 * 393 × 852 dp frame. This file is the porting reference for phase 2; no
 * product screen uses it.
 */
private const val PREVIEW_WIDTH = 393
private const val PREVIEW_HEIGHT = 852

@Preview(name = "Date chips", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun DateChipsPreview() {
    BdPreview {
        Row(Modifier.padding(24.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            BdDateChip("SAT", 14, ChipScale.Row)
            BdDateChip("NOV", 21, ChipScale.Hero)
            BdDateChip("NOV", 21, ChipScale.Person)
        }
    }
}

@Preview(name = "Numeral", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun NumeralPreview() {
    BdPreview {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            BdNumeral(value = 5, contentDescription = "5 days to go")
            BdCountdownValue(days = 5)
        }
    }
}

@Preview(name = "Buttons", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun ButtonsPreview() {
    BdPreview {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BdPrimaryButton(text = "Add a birthday", onClick = {}, leadingIcon = BdIcon.Plus)
            BdSecondaryButton(text = "Remind me 1 day before", onClick = {}, leadingIcon = BdIcon.Bell)
            BdGhostButton(text = "Skip", onClick = {})
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BdIconButton(onClick = {}, icon = BdIcon.Back, contentDescription = "Back")
                BdIconButton(onClick = {}, icon = BdIcon.Plus, contentDescription = "Add birthday", filled = true)
                BdIconButton(
                    onClick = {},
                    icon = BdIcon.Refresh,
                    contentDescription = "Try another line",
                    size = IconButtonScale.Small,
                )
            }
        }
    }
}

@Preview(name = "Person rows", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun PersonRowPreview() {
    BdPreview {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BdGlassStack {
                Column {
                    BdMonthHeader(month = java.time.Month.NOVEMBER, count = 3, isFirst = true)
                    BdPersonRow(
                        name = "Mum",
                        meta = "Family · turns 68",
                        countdown = 12,
                        chipTop = "NOV",
                        chipDay = 21,
                        onClick = {},
                    )
                    RowDivider()
                    BdPersonRow(
                        name = "Aarav",
                        meta = "Nephew · turns 9",
                        countdown = 5,
                        chipTop = "SAT",
                        chipDay = 14,
                        onClick = {},
                        density = RowDensity.List,
                    )
                }
            }
        }
    }
}

@Preview(name = "Reminder timeline", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun TimelinePreview() {
    val today = LocalDate.of(2026, 11, 9)
    BdPreview {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BdGlassCard {
                Column(Modifier.padding(16.dp)) {
                    BdReminderTimeline(
                        today = today,
                        leadDate = today.plusDays(7),
                        birthday = today.plusDays(12),
                    )
                }
            }
        }
    }
}

@Preview(name = "Toggle", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun TogglePreview() {
    BdPreview {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BdToggle(checked = true, onCheckedChange = {}, label = "Reminder")
            BdToggle(checked = false, onCheckedChange = {}, label = "Quiet hours")
        }
    }
}

@Preview(name = "Fields", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun FieldsPreview() {
    var name by remember { mutableStateOf("Nikhil") }
    var query by remember { mutableStateOf("") }
    val colors = LocalBdColors.current
    BdPreview {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            BdTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                hint = "32 characters max",
                placeholder = "Name",
            )
            BdSearchField(query = query, onQueryChange = { query = it })
            BdDateField(
                selectedDate = LocalDate.of(2026, 11, 21),
                onDateSelected = {},
                label = "Birthday",
            )
            BdPortraitPicker(initial = "N", onClick = {}, caption = "Nikhil · add a photo")
            Text("Error", style = BdType.fieldLabel, color = colors.urgent)
        }
    }
}

@Preview(name = "Chips", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun ChipsPreview() {
    BdPreview {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            BdChipRow(
                chips = listOf("All", "Family", "Friend", "Work"),
                selected = "Family",
                labelOf = { it },
                onSelect = {},
                trailingLabel = "Another",
                trailingAction = {},
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BdRelationChip("Family", selected = true, onClick = {})
                BdRelationChip("Friend", selected = false, onClick = {})
                BdRelationChip("Cousin", selected = false, onClick = {}, wide = true)
            }
            BdToneChipRow(selected = CardTone.SINCEREST, onSelect = {}, onReroll = {})
        }
    }
}

@Preview(name = "Section headers", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun SectionPreview() {
    BdPreview {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BdSectionHeader(title = "Coming up", actionLabel = "All birthdays", onAction = {})
            BdSectionLabel(title = "Results", actionLabel = "1 match", onActionClick = {})
            BdCapsLabel("Eyebrow label")
            BdCapsPill("Next birthday")
            BdToolbar(title = "Add a birthday", onBackClick = {})
        }
    }
}

@Preview(name = "Navigation", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun NavBarPreview() {
    BdPreview {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom) {
            BdNavBar(selected = BdTab.Birthdays, onSelect = {})
        }
    }
}

@Preview(name = "Settings rows", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun SettingsPreview() {
    BdPreview {
        Column(Modifier.fillMaxSize().padding(24.dp)) {
            BdGlassCard {
                Column(Modifier.padding(16.dp)) {
                    BdSettingsGroup(title = "Reminders") {
                        BdSettingsRow(
                            title = "Birthday notifications",
                            subtitle = "On the day, and before",
                            icon = BdIcon.Bell,
                            showDivider = false,
                            trailing = {
                                BdToggle(checked = true, onCheckedChange = {}, label = "Birthday notifications")
                            },
                        )
                        BdSettingsRow(
                            title = "Reminder time",
                            subtitle = "When the notification arrives",
                            icon = BdIcon.Clock,
                            onClick = {},
                        )
                        BdSettingsToggleRow(
                            title = "Quiet hours",
                            subtitle = "No alerts overnight",
                            checked = false,
                            onCheckedChange = {},
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Surfaces and error", showBackground = true, widthDp = PREVIEW_WIDTH, heightDp = PREVIEW_HEIGHT)
@Composable
private fun SurfacesPreview() {
    val colors = LocalBdColors.current
    BdPreview {
        BdScreen(BdAurora.Home) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BdGlassCard {
                    Column(Modifier.padding(16.dp)) {
                        Text("Glass card", style = BdType.sectionTitle, color = colors.ink)
                        Text("Smoked glass over the aurora.", style = BdType.body, color = colors.muted)
                    }
                }
                BdInlineError(
                    title = "Couldn't save that date",
                    message = "The year must be 1900 or later.",
                )
            }
        }
    }
}
