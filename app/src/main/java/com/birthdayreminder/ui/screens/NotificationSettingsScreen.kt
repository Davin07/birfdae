package com.birthdayreminder.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.ui.components.NotificationTimePicker
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdCapsLabel
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSettingsGroup
import com.birthdayreminder.ui.components.birfdae.BdSettingsRow
import com.birthdayreminder.ui.components.birfdae.BdSettingsToggleRow
import com.birthdayreminder.ui.components.birfdae.GroupDivider
import com.birthdayreminder.ui.theme.BdAccent
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.NotificationSettingsViewModel
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Settings: reminders, data and appearance in one glass card.
 *
 * @param onNavigateBack unused; Settings is a tab
 * @param onNavigateToPerPerson opens the per-person overrides
 * @param onNavigateToLeadTime opens the same overrides; there is no global
 *   lead default in the data model
 * @param onNavigateToBackup opens backup & restore
 * @param onNavigateToAppearance opens the accent picker
 * @param viewModel screen ViewModel
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun NotificationSettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToPerPerson: () -> Unit,
    onNavigateToLeadTime: () -> Unit,
    onNavigateToBackup: () -> Unit,
    onNavigateToAppearance: () -> Unit,
    viewModel: NotificationSettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalBdColors.current
    val context = LocalContext.current
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    val time = LocalTime.of(uiState.defaultHour, uiState.defaultMinute)

    BdScreen(aurora = BdAurora.Settings) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 102.dp),
        ) {
            Text(
                text = "Settings",
                style = BdType.pageTitle,
                color = colors.ink,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 10.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = subtitle(uiState.totalPeople, uiState.customReminders),
                style = BdType.body,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(14.dp))
            BdGlassCard(modifier = Modifier.padding(horizontal = 18.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    BdSettingsGroup(title = "Reminders") {
                        BdSettingsToggleRow(
                            title = "Birthday notifications",
                            subtitle = "On the day, and before",
                            checked = uiState.areNotificationsEnabled,
                            onCheckedChange = { openNotificationSettings(context) },
                            showDivider = false,
                        )
                        BdSettingsRow(
                            title = "Reminder time",
                            subtitle = "When the notification arrives",
                            icon = BdIcon.Clock,
                            onClick = { showTimePicker = !showTimePicker },
                            trailing = { TrailingValue(TimeFormat.format(time)) },
                        )
                        if (showTimePicker) {
                            NotificationTimePicker(
                                hour = uiState.defaultHour,
                                minute = uiState.defaultMinute,
                                onTimeChange = viewModel::updateDefaultTime,
                                onDismiss = { showTimePicker = false },
                            )
                        }
                        BdSettingsRow(
                            title = "Lead time",
                            subtitle = "On the day, or 1 to 14 days before",
                            icon = BdIcon.Calendar,
                            onClick = onNavigateToLeadTime,
                            trailing = { TrailingValue("Per person") },
                        )
                    }
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        GroupDivider()
                    }
                    BdSettingsGroup(title = "Your data") {
                        BdSettingsRow(
                            title = "Per-person reminders",
                            subtitle = "Time and lead time, per person",
                            icon = BdIcon.Person,
                            onClick = onNavigateToPerPerson,
                            trailing = {
                                TrailingValue(
                                    when (uiState.customReminders) {
                                        0 -> "None"
                                        1 -> "1 custom"
                                        else -> "${uiState.customReminders} custom"
                                    },
                                )
                            },
                            showDivider = false,
                        )
                        BdSettingsRow(
                            title = "Backup & restore",
                            subtitle = "Export or import a JSON file",
                            icon = BdIcon.Shield,
                            onClick = onNavigateToBackup,
                            trailing = { TrailingValue("Open") },
                        )
                    }
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        GroupDivider()
                    }
                    BdSettingsGroup(title = "Appearance") {
                        BdSettingsRow(
                            title = "Appearance",
                            subtitle = "Accent, and the aurora that follows it",
                            icon = BdIcon.Droplet,
                            onClick = onNavigateToAppearance,
                            showDivider = false,
                            trailing = { AccentTrailing(uiState.accent) },
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "BIRF DAE · VERSION 1.0",
                style = BdType.capsLabel.copy(letterSpacing = 0.14.em),
                color = colors.muted,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(18.dp))
            BdCapsLabel("How reminders work", modifier = Modifier.padding(horizontal = 24.dp))
            Spacer(Modifier.height(8.dp))
            listOf(
                "Reminders arrive as a normal notification at the time set for each person.",
                "The default time is 9:00 AM if a person has none.",
                "A person can override the time, and lead time, for themselves.",
                "Nothing opens on its own. Tapping a reminder takes you to that person.",
            ).forEach { point ->
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 3.dp),
                ) {
                    Text("•", style = BdType.body, color = colors.accent)
                    Spacer(Modifier.width(8.dp))
                    Text(point, style = BdType.body, color = colors.muted)
                }
            }
        }
    }
}

@Composable
private fun TrailingValue(text: String) {
    val colors = LocalBdColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = BdType.settingsRowValue, color = colors.muted)
        Spacer(Modifier.width(6.dp))
        BdIconView(BdIcon.ChevronRight, 12.dp, colors.ink.copy(alpha = 0.55f))
    }
}

@Composable
private fun AccentTrailing(accent: BdAccent) {
    val colors = LocalBdColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent.colors.accent),
        )
        Spacer(Modifier.width(6.dp))
        Text(accent.name, style = BdType.settingsRowValue, color = colors.muted)
        Spacer(Modifier.width(6.dp))
        BdIconView(BdIcon.ChevronRight, 12.dp, colors.ink.copy(alpha = 0.55f))
    }
}

private object TimeFormat {
    private val formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

    fun format(time: LocalTime): String = formatter.format(time)
}

private fun subtitle(
    total: Int,
    custom: Int,
): String {
    if (total == 0) return "No people yet."
    val people = if (total == 1) "1 person" else "$total people"
    return if (custom == 0) "$people, no custom reminders." else "$people, $custom with a custom reminder."
}

private fun openNotificationSettings(context: Context) {
    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
    context.startActivity(intent)
}
