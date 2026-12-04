package com.birthdayreminder.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.domain.model.OverdueBirthday
import com.birthdayreminder.domain.model.OverdueCalculator
import com.birthdayreminder.domain.util.ZodiacUtils
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdChipRow
import com.birthdayreminder.ui.components.birfdae.BdConfirmDialog
import com.birthdayreminder.ui.components.birfdae.BdDateChip
import com.birthdayreminder.ui.components.birfdae.BdGhostButton
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.components.birfdae.BdInlineError
import com.birthdayreminder.ui.components.birfdae.BdKeyValueRow
import com.birthdayreminder.ui.components.birfdae.BdNoteCard
import com.birthdayreminder.ui.components.birfdae.BdNumeral
import com.birthdayreminder.ui.components.birfdae.BdReminderTimeline
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSecondaryButton
import com.birthdayreminder.ui.components.birfdae.BdToggle
import com.birthdayreminder.ui.components.birfdae.BirthdayFormat
import com.birthdayreminder.ui.components.birfdae.BirthdayPortrait
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.PersonViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime

/**
 * One person: identity, age, reminder editor, note and footer.
 *
 * @param onBack pops the stack
 * @param onEdit opens the edit wizard
 * @param onShareCard opens the birthday card
 * @param onDeleted pops after a successful delete
 * @param viewModel person state
 */
@Composable
fun PersonScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onShareCard: (Long) -> Unit,
    onDeleted: () -> Unit,
    viewModel: PersonViewModel = hiltViewModel(),
) {
    val person by viewModel.person.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()

    BdScreen(aurora = BdAurora.Person) {
        val current = person
        if (current == null) {
            Column(Modifier.fillMaxSize()) {
                PersonBackRow(
                    name = null,
                    pinned = false,
                    onBack = onBack,
                    onEdit = {},
                    onShare = {},
                    onPin = {},
                    onDelete = {},
                )
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (error != null) {
                        Text("Couldn’t load this birthday.", style = BdType.body, color = LocalBdColors.current.muted)
                    } else {
                        CircularProgressIndicator(color = LocalBdColors.current.accent)
                    }
                }
            }
        } else {
            PersonContent(
                person = current,
                error = error,
                saving = saving,
                onBack = onBack,
                onEdit = onEdit,
                onShareCard = onShareCard,
                onPin = viewModel::togglePin,
                onDelete = { viewModel.delete(onDeleted) },
                onDismissError = viewModel::clearError,
                onToggle = viewModel::setNotificationsEnabled,
                onSaveReminder = viewModel::saveReminder,
                onSkip = viewModel::skipThisYear,
            )
        }
    }
}

/**
 * The stateless person screen, used by the route and by the Compose test.
 *
 * @param person the loaded person
 * @param error a reminder-write error, if any
 * @param saving true while a write is in flight
 * @param today the reference date
 * @param onBack pops the stack
 * @param onEdit opens the edit wizard
 * @param onShareCard opens the birthday card
 * @param onPin toggles the pin
 * @param onDelete deletes the person
 * @param onDismissError clears the error
 * @param onToggle turns reminders on or off
 * @param onSaveReminder commits a lead/time draft
 * @param onSkip marks this year as not celebrated
 */
@Composable
fun PersonContent(
    person: BirthdayWithCountdown,
    error: String? = null,
    saving: Boolean = false,
    today: LocalDate = LocalDate.now(),
    onBack: () -> Unit = {},
    onEdit: (Long) -> Unit = {},
    onShareCard: (Long) -> Unit = {},
    onPin: () -> Unit = {},
    onDelete: () -> Unit = {},
    onDismissError: () -> Unit = {},
    onToggle: (Boolean) -> Unit = {},
    onSaveReminder: (Int, LocalTime?) -> Unit = { _, _ -> },
    onSkip: () -> Unit = {},
) {
    Column(Modifier.fillMaxSize()) {
        PersonBackRow(
            name = person.name,
            pinned = person.birthday.isPinned,
            onBack = onBack,
            onEdit = { onEdit(person.id) },
            onShare = { onShareCard(person.id) },
            onPin = onPin,
            onDelete = onDelete,
        )
        PersonBody(
            person = person,
            error = error,
            saving = saving,
            today = today,
            onDismissError = onDismissError,
            onToggle = onToggle,
            onSaveReminder = onSaveReminder,
            onSkip = onSkip,
            onShareCard = { onShareCard(person.id) },
        )
    }
}

@Composable
private fun PersonBackRow(
    name: String?,
    pinned: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BdIconButton(onClick = onBack, icon = BdIcon.Back, contentDescription = "Back")
        Spacer(Modifier.weight(1f))
        BdSecondaryButton(text = "Edit", onClick = onEdit, enabled = name != null)
        Spacer(Modifier.width(8.dp))
        Box {
            BdIconButton(
                onClick = { menu = true },
                icon = BdIcon.More,
                contentDescription = "More actions for ${name ?: "this person"}",
            )
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Share card") },
                    onClick = {
                        menu = false
                        onShare()
                    },
                )
                DropdownMenuItem(
                    text = { Text(if (pinned) "Unpin" else "Pin") },
                    onClick = {
                        menu = false
                        onPin()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    onClick = {
                        menu = false
                        confirmDelete = true
                    },
                )
            }
        }
    }
    if (confirmDelete && name != null) {
        BdConfirmDialog(
            title = "Delete Birthday",
            message = "Are you sure you want to delete $name's birthday?",
            confirmLabel = "Delete",
            onConfirm = {
                confirmDelete = false
                onDelete()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun PersonBody(
    person: BirthdayWithCountdown,
    error: String?,
    saving: Boolean,
    today: LocalDate,
    onDismissError: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onSaveReminder: (Int, LocalTime?) -> Unit,
    onSkip: () -> Unit,
    onShareCard: () -> Unit,
) {
    val colors = LocalBdColors.current
    val overdue = OverdueCalculator.overdueFor(person.birthday, today)
    val birthday = person.birthday
    val storedLead = birthday.advanceNotificationDays
    val storedTime = birthday.notificationTime ?: LocalTime.of(9, 0)
    val storedMinutes = storedTime.hour * 60 + storedTime.minute
    var draftLead by rememberSaveable(person.id) { mutableStateOf<Int?>(null) }
    var draftMinutes by rememberSaveable(person.id) { mutableStateOf<Int?>(null) }
    var showLead by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(person.id) {
        draftLead = null
        draftMinutes = null
    }
    LaunchedEffect(saved) {
        if (saved) {
            delay(2_000)
            saved = false
        }
    }

    val lead = draftLead ?: storedLead
    val time = draftMinutes?.let { LocalTime.of(it / 60, it % 60) } ?: storedTime
    val hasDraft =
        (draftLead != null && draftLead != storedLead) ||
            (draftMinutes != null && draftMinutes != storedMinutes)

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BdDateChip(
                top = BirthdayFormat.chipTop(person.nextOccurrence, ChipScale.Person),
                day = person.nextOccurrence.dayOfMonth,
                size = ChipScale.Person,
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = person.name,
                    style = BdType.personName,
                    color = colors.ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text =
                        relationshipLine(
                            birthday.relationship,
                            birthday.birthDate.month.value,
                            birthday.birthDate.dayOfMonth,
                        ),
                    style = BdType.body,
                    color = colors.muted,
                    maxLines = 1,
                )
            }
            if (birthday.imageUri != null) {
                Spacer(Modifier.width(8.dp))
                BirthdayPortrait(birthday)
            }
        }

        Spacer(Modifier.height(26.dp))
        AgeLabel(
            person = person,
            overdue = overdue,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        Spacer(Modifier.height(8.dp))
        val numeralAge = overdue?.ageTurned ?: person.age
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            BdNumeral(
                value = numeralAge,
                contentDescription = ageAnnouncement(numeralAge, person, overdue),
            )
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.padding(bottom = 22.dp)) {
                if (numeralAge == 0) {
                    Text("born this year", style = BdType.body, color = colors.muted, maxLines = 1)
                } else {
                    Text(
                        text = if (numeralAge == 1) "year" else "years",
                        style = BdType.body.copy(fontSize = 13.sp, fontWeight = FontWeight(700), lineHeight = 13.sp),
                        color = colors.ink,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text("and counting", style = BdType.body, color = colors.muted, maxLines = 1)
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        ReminderCard(
            person = person,
            today = today,
            lead = lead,
            time = time,
            notificationsEnabled = birthday.notificationsEnabled,
            saving = saving,
            showLead = showLead,
            showTime = showTime,
            hasDraft = hasDraft,
            saved = saved,
            onToggle = onToggle,
            onLeadClick = { showLead = !showLead },
            onTimeClick = { showTime = !showTime },
            onLeadSelected = {
                draftLead = it
                showLead = false
            },
            onTimeSelected = {
                draftMinutes = it.hour * 60 + it.minute
                showTime = false
            },
            onSave = {
                onSaveReminder(
                    lead,
                    if (draftMinutes != null || birthday.notificationTime != null) time else null,
                )
                saved = true
                draftLead = null
                draftMinutes = null
                showLead = false
                showTime = false
            },
            onLeadAdjusted = { draftLead = it.coerceIn(0, 14) },
        )

        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Box(Modifier.padding(horizontal = 24.dp)) {
                BdInlineError(title = "Could not save", message = error, onDismiss = onDismissError)
            }
        }

        val notes = birthday.notes
        if (!notes.isNullOrBlank()) {
            Spacer(Modifier.height(18.dp))
            BdNoteCard(
                label = "NOTE",
                body = notes,
                modifier = Modifier.padding(horizontal = 18.dp),
            )
        }

        Spacer(Modifier.height(14.dp))
        ReminderFooter(
            enabled = birthday.notificationsEnabled,
            date = person.nextOccurrence,
            time = time,
            lead = lead,
            modifier = Modifier.padding(horizontal = 24.dp),
        )

        if (overdue != null) {
            Spacer(Modifier.height(16.dp))
            Column(Modifier.padding(horizontal = 24.dp)) {
                BdSecondaryButton(text = "Send a belated wish", onClick = onShareCard)
                Spacer(Modifier.height(8.dp))
                BdGhostButton(text = "Not this year", onClick = onSkip)
            }
        }
    }
}

@Composable
private fun AgeLabel(
    person: BirthdayWithCountdown,
    overdue: OverdueBirthday?,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val today = person.isToday
    val lead =
        when {
            overdue != null -> "TURNED ON ${BirthdayFormat.longDay(overdue.occurredOn)}"
            today -> "TURNS TODAY"
            else -> "TURNS ON ${BirthdayFormat.longDay(person.nextOccurrence)}"
        }
    val suffix =
        when {
            overdue != null ->
                if (overdue.daysOverdue == 1) "1 DAY LATE" else "${overdue.daysOverdue} DAYS LATE"
            today -> "TODAY"
            else -> "IN ${person.daysUntilNext} DAYS"
        }
    val urgent = overdue != null || today || person.daysUntilNext <= 7
    val dotColor = if (urgent) colors.urgent else colors.muted
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (urgent) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text =
                buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.muted)) { append(lead) }
                    withStyle(SpanStyle(color = if (urgent) colors.urgent else colors.muted)) {
                        append(" · $suffix")
                    }
                },
            style = BdType.capsLabel.copy(letterSpacing = 0.605.sp),
            maxLines = 2,
        )
    }
}

@Composable
private fun ReminderCard(
    person: BirthdayWithCountdown,
    today: LocalDate,
    lead: Int,
    time: LocalTime,
    notificationsEnabled: Boolean,
    saving: Boolean,
    showLead: Boolean,
    showTime: Boolean,
    hasDraft: Boolean,
    saved: Boolean,
    onToggle: (Boolean) -> Unit,
    onLeadClick: () -> Unit,
    onTimeClick: () -> Unit,
    onLeadSelected: (Int) -> Unit,
    onTimeSelected: (LocalTime) -> Unit,
    onSave: () -> Unit,
    onLeadAdjusted: (Int) -> Unit,
) {
    val colors = LocalBdColors.current
    val daysUntil = person.daysUntilNext.coerceAtLeast(1)
    val timelineLead = lead.coerceIn(0, daysUntil)
    BdGlassCard(Modifier.padding(horizontal = 18.dp)) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("REMINDER", style = BdType.capsLabel, color = colors.muted)
                Spacer(Modifier.weight(1f))
                BdToggle(
                    checked = notificationsEnabled,
                    onCheckedChange = onToggle,
                    enabled = !saving,
                    label = "Reminder for ${person.name}",
                )
            }
            Spacer(Modifier.height(13.dp))
            BdReminderTimeline(
                today = today,
                leadDate = person.nextOccurrence.minusDays(timelineLead.toLong()),
                birthday = person.nextOccurrence,
                fillFraction = (daysUntil - timelineLead).toFloat() / daysUntil,
                enabled = notificationsEnabled && !saving,
                onLeadAdjust = onLeadAdjusted,
            )
            Spacer(Modifier.height(13.dp))
            Column(
                modifier =
                    Modifier.graphicsLayer {
                        alpha = if (notificationsEnabled) 1f else 0.38f
                    },
            ) {
                BdKeyValueRow(
                    label = "Lead time",
                    value = BirthdayFormat.leadLabel(lead),
                    onClick = if (notificationsEnabled && !saving) onLeadClick else null,
                )
                if (showLead && notificationsEnabled) {
                    Spacer(Modifier.height(4.dp))
                    BdChipRow(
                        chips = LEAD_CHOICES,
                        selected = lead,
                        labelOf = { if (it == 0) "On the day" else "$it days" },
                        onSelect = onLeadSelected,
                    )
                }
                BdKeyValueRow(
                    label = "Reminder time",
                    value = BirthdayFormat.timeLabel(time),
                    showDivider = true,
                    onClick = if (notificationsEnabled && !saving) onTimeClick else null,
                )
                if (showTime && notificationsEnabled) {
                    Spacer(Modifier.height(4.dp))
                    BdChipRow(
                        chips = TIME_CHOICES,
                        selected = time,
                        labelOf = BirthdayFormat::timeLabel,
                        onSelect = onTimeSelected,
                    )
                }
            }
            if (hasDraft) {
                Spacer(Modifier.height(12.dp))
                BdSecondaryButton(
                    text = "Save",
                    onClick = onSave,
                    enabled = !saving,
                )
            }
            if (saved) {
                Spacer(Modifier.height(6.dp))
                Text("Saved", style = BdType.rowMeta, color = colors.accent)
            }
        }
    }
}

@Composable
private fun ReminderFooter(
    enabled: Boolean,
    date: LocalDate,
    time: LocalTime,
    lead: Int,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            BdIconView(BdIcon.Check, 15.dp, colors.accent)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = if (enabled) "Reminder is on" else "Reminder is off",
                style = BdType.body.copy(fontSize = 11.sp, fontWeight = FontWeight(700), lineHeight = 11.sp),
                color = colors.ink,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = BirthdayFormat.reminderFooter(date, time, lead),
                style = BdType.rowMeta,
                color = colors.muted,
            )
        }
    }
}

private fun relationshipLine(
    relationship: String?,
    month: Int,
    day: Int,
): String {
    val zodiac = ZodiacUtils.getZodiacSign(java.time.Month.of(month), day)
    return listOfNotNull(relationship?.takeIf { it.isNotBlank() }, zodiac).joinToString(" · ")
}

private fun ageAnnouncement(
    age: Int,
    person: BirthdayWithCountdown,
    overdue: OverdueBirthday?,
): String {
    val suffix =
        when {
            overdue != null -> "${overdue.daysOverdue} days late"
            person.isToday -> "today"
            else -> "in ${person.daysUntilNext} days"
        }
    return "$age years, $suffix"
}

private val LEAD_CHOICES = listOf(0, 1, 3, 7, 14)
private val TIME_CHOICES = listOf(LocalTime.of(7, 0), LocalTime.of(9, 0), LocalTime.of(12, 0), LocalTime.of(20, 0))
