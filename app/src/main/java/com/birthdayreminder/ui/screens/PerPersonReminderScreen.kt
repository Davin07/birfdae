package com.birthdayreminder.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdGlassStack
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.GroupDivider
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.PerPersonReminderRow
import com.birthdayreminder.ui.viewmodel.PerPersonReminderViewModel

/**
 * The list of people whose reminders can be overridden.
 *
 * @param onNavigateBack returns to Settings
 * @param onOpenPerson opens one person's reminder settings on their Person screen
 * @param viewModel screen ViewModel
 */
@Composable
fun PerPersonReminderScreen(
    onNavigateBack: () -> Unit,
    onOpenPerson: (Long) -> Unit,
    viewModel: PerPersonReminderViewModel = hiltViewModel(),
) {
    val people by viewModel.people.collectAsStateWithLifecycle()
    val errors by viewModel.errors.collectAsStateWithLifecycle()
    val colors = LocalBdColors.current

    BdScreen(aurora = BdAurora.Settings) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BdIconButton(
                    onClick = onNavigateBack,
                    icon = BdIcon.Back,
                    contentDescription = "Back",
                )
                Text(
                    text = "SETTINGS",
                    style = BdType.capsLabel,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(48.dp))
            }
            Text(
                text = "Per-person reminders",
                style = BdType.appearanceTitle,
                color = colors.ink,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "One row per person. Tap to change their time or lead time.",
                style = BdType.body,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(16.dp))
            if (people.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(64.dp))
                    Text("Nobody to remind yet", style = BdType.rowName, color = colors.ink)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        text = "Add someone and their reminder settings will show up here.",
                        style = BdType.body,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                BdGlassStack(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Column {
                        people.forEachIndexed { index, person ->
                            if (index > 0) GroupDivider()
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clickable { onOpenPerson(person.id) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = person.name,
                                        style = BdType.settingsRowTitle,
                                        color = colors.ink,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = PerPersonSummary.of(person),
                                        style = BdType.settingsRowMeta,
                                        color = colors.muted,
                                        maxLines = 1,
                                    )
                                    errors[person.id]?.let { message ->
                                        Text(
                                            text = message,
                                            style = BdType.toastMeta,
                                            color = colors.urgent,
                                            maxLines = 2,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                }
                                BdIconView(
                                    BdIcon.ChevronRight,
                                    12.dp,
                                    colors.ink.copy(alpha = 0.55f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * What the list line under a person name says.
 */
object PerPersonSummary {
    fun of(person: PerPersonReminderRow): String {
        if (!person.notificationsEnabled) return "No reminder"
        val time = person.reminderTime?.let(ReminderClock::format) ?: "your default time"
        val lead = LeadTimeChipLabel.forDays(person.leadTimeDays)
        return if (lead == LeadTimeChipLabel.ON_THE_DAY.label) time else "$time · $lead before"
    }
}

/**
 * The lead-time labels, including the "On the day" option the wizard omits.
 */
enum class LeadTimeChipLabel(
    val days: Int,
    val label: String,
) {
    ON_THE_DAY(days = 0, label = "On the day"),
    ONE_DAY(days = 1, label = "1 day"),
    THREE_DAYS(days = 3, label = "3 days"),
    ONE_WEEK(days = 7, label = "7 days"),
    TWO_WEEKS(days = 14, label = "14 days"),
    ;

    companion object {
        val options: List<LeadTimeChipLabel> = entries.toList()

        fun forDays(days: Int): String = entries.firstOrNull { it.days == days }?.label ?: "$days days"

        fun optionForDays(days: Int): LeadTimeChipLabel? = entries.firstOrNull { it.days == days }
    }
}

/**
 * The times offered for a reminder.
 */
enum class ReminderTimeChoice(
    val hour: Int,
    val minute: Int,
    val label: String,
) {
    EARLY(7, 0, "7:00 AM"),
    MORNING(9, 0, "9:00 AM"),
    NOON(12, 0, "12:00 PM"),
    EVENING(20, 0, "8:00 PM"),
    ;

    companion object {
        val options: List<ReminderTimeChoice> = entries.toList()

        fun of(time: java.time.LocalTime?): ReminderTimeChoice? =
            time?.let { t -> entries.firstOrNull { it.hour == t.hour && it.minute == t.minute } }
    }
}
