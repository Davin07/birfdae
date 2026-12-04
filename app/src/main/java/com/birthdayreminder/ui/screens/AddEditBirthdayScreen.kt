package com.birthdayreminder.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.Relationship
import com.birthdayreminder.domain.util.AgeUtils
import com.birthdayreminder.domain.util.ZodiacUtils
import com.birthdayreminder.ui.card.CardTone
import com.birthdayreminder.ui.components.ErrorDialog
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdCalendarCard
import com.birthdayreminder.ui.components.birfdae.BdCapsLabel
import com.birthdayreminder.ui.components.birfdae.BdChipRow
import com.birthdayreminder.ui.components.birfdae.BdDateChip
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.components.birfdae.BdMonthYearPickerDialog
import com.birthdayreminder.ui.components.birfdae.BdPortraitPicker
import com.birthdayreminder.ui.components.birfdae.BdPrimaryButton
import com.birthdayreminder.ui.components.birfdae.BdRelationChip
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSettingsRow
import com.birthdayreminder.ui.components.birfdae.BdSettingsToggleRow
import com.birthdayreminder.ui.components.birfdae.BdStepProgress
import com.birthdayreminder.ui.components.birfdae.BdTextField
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.components.birfdae.chipMonthLabel
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.AddEditBirthdayUiState
import com.birthdayreminder.ui.viewmodel.AddEditBirthdayViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.MonthDay
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The three-step add/edit wizard.
 *
 * @param birthdayId the person to edit, or null for a new birthday
 * @param onNavigateBack leaves the wizard
 * @param viewModel the wizard's ViewModel
 */
@Composable
fun AddEditBirthdayScreen(
    birthdayId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: AddEditBirthdayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    LaunchedEffect(birthdayId) { viewModel.initializeForm(birthdayId) }
    LaunchedEffect(uiState.step) { scrollState.scrollTo(0) }
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            onNavigateBack()
            viewModel.resetSaveSuccess()
        }
    }

    val aurora =
        when (uiState.step) {
            1 -> BdAurora.AddStep1
            2 -> BdAurora.Add
            else -> BdAurora.AddStep3
        }
    val stepLabel =
        when (uiState.step) {
            1 -> "STEP 1 OF 3 · IDENTITY"
            2 -> "STEP 2 OF 3 · DATE"
            else -> "STEP 3 OF 3 · PERSONALIZE"
        }

    BdScreen(aurora = aurora) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BdIconButton(
                    onClick = {
                        if (uiState.step > 1) viewModel.previousStep() else onNavigateBack()
                    },
                    icon = BdIcon.Back,
                    contentDescription = "Back",
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (uiState.isEditMode) "Edit birthday" else "Add birthday",
                        style = BdType.rowName.copy(fontWeight = FontWeight(500)),
                        color = LocalBdColors.current.ink,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(stepLabel, style = BdType.stepLabel, color = LocalBdColors.current.muted)
                }
            }
            Spacer(Modifier.height(10.dp))
            BdStepProgress(step = uiState.step)

            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(bottom = 16.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp),
            ) {
                when (uiState.step) {
                    1 -> Step1Identity(uiState, viewModel)
                    2 -> Step2Date(uiState, viewModel)
                    else -> Step3Personalization(uiState, viewModel)
                }
                Spacer(Modifier.height(24.dp))
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val stepHint =
                    when (uiState.step) {
                        1 -> "Add a name to continue"
                        2 -> "Pick a date to continue"
                        else -> null
                    }
                if (stepHint != null && !canProceed(uiState)) {
                    Text(
                        text = stepHint,
                        style = BdType.toastTitle,
                        color = LocalBdColors.current.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    )
                }
                BdPrimaryButton(
                    text =
                        when {
                            uiState.step < 3 -> if (uiState.step == 1) "Next · Date" else "Continue to personalize"
                            uiState.isSaving -> "Saving…"
                            else -> "Save birthday"
                        },
                    onClick = {
                        if (uiState.step < 3) viewModel.nextStep() else viewModel.saveBirthday()
                    },
                    enabled = canProceed(uiState) && !uiState.isSaving,
                    loading = uiState.isSaving,
                    trailingIcon = if (uiState.step == 3) BdIcon.Check else BdIcon.ChevronRight,
                )
            }
        }
    }

    uiState.errorResult?.let { error ->
        ErrorDialog(error = error, onDismiss = viewModel::clearError)
    }
}

private fun canProceed(uiState: AddEditBirthdayUiState): Boolean =
    when (uiState.step) {
        1 -> uiState.name.isNotBlank()
        2 -> uiState.birthDate != null
        else -> true
    }

@Composable
private fun Step1Identity(
    uiState: AddEditBirthdayUiState,
    viewModel: AddEditBirthdayViewModel,
) {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                } catch (_: Exception) {
                }
                viewModel.updateImageUri(uri.toString())
            }
        }

    StepBlock(step = 1, index = 0) {
        Spacer(Modifier.height(20.dp))
        Text("Who’s the birthday for?", style = BdType.addTitle, color = LocalBdColors.current.ink)
        Spacer(Modifier.height(7.dp))
        Text("A name is enough to begin.", style = BdType.body, color = LocalBdColors.current.muted)
    }
    StepBlock(step = 1, index = 1) {
        Spacer(Modifier.height(22.dp))
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BdPortraitPicker(
                initial = uiState.name.trim().firstOrNull()?.uppercase(Locale.US) ?: "?",
                onClick = {
                    launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                caption = uiState.name.trim().takeIf { it.isNotEmpty() }?.let { "$it · add a photo" },
            )
        }
    }
    StepBlock(step = 1, index = 2) {
        Spacer(Modifier.height(26.dp))
        BdTextField(
            value = uiState.name,
            onValueChange = viewModel::updateName,
            label = "Name",
            placeholder = "Name",
            hint = "32 characters max",
            isError = uiState.nameError != null,
            errorMessage = uiState.nameError,
            maxLength = 32,
        )
    }
    StepBlock(step = 1, index = 3) {
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BdCapsLabel("Relationship")
            Spacer(Modifier.weight(1f))
            Text("Shapes the wording", style = BdType.toastMeta, color = LocalBdColors.current.muted)
        }
        Spacer(Modifier.height(8.dp))
        val selected = Relationship.fromStored(uiState.relationship)
        Relationship.all.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { relationship ->
                    BdRelationChip(
                        text = relationship.label,
                        selected = selected == relationship,
                        onClick = { viewModel.updateRelationship(relationship.stored) },
                        wide = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Text(
            text =
                "We sort birthdays by how close they are, not by relationship. " +
                    "This only changes the line under the name.",
            style = BdType.toastMeta,
            color = LocalBdColors.current.muted,
        )
    }
    StepBlock(step = 1, index = 4) {
        Spacer(Modifier.height(18.dp))
        RuleCard(
            icon = BdIcon.Calendar,
            title = "Up next",
            body = "Their birthday, the turning age and their zodiac.",
        )
    }
}

@Composable
private fun Step2Date(
    uiState: AddEditBirthdayUiState,
    viewModel: AddEditBirthdayViewModel,
) {
    val today = LocalDate.now()
    var visibleMonth by rememberSaveable { mutableStateOf(YearMonth.from(uiState.birthDate ?: today)) }
    var showJump by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(uiState.birthDate) {
        uiState.birthDate?.let { visibleMonth = YearMonth.from(it) }
    }

    StepBlock(step = 2, index = 0) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(LocalBdColors.current.scrim)
                    .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("For ", style = BdType.toastMeta, color = LocalBdColors.current.muted)
            Text(
                text = uiState.name.ifBlank { "this person" },
                style = BdType.toastTitle,
                color = LocalBdColors.current.ink,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "CHANGE",
                style = BdType.capsLabel.copy(letterSpacing = 0.06.sp),
                color = LocalBdColors.current.accent,
                modifier = Modifier.clickable { viewModel.previousStep() }.padding(8.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        Text("When is their birthday?", style = BdType.addTitle, color = LocalBdColors.current.ink)
        Spacer(Modifier.height(7.dp))
        Text(
            "The year only sets the age. We count the rest.",
            style = BdType.body,
            color = LocalBdColors.current.muted,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "Tap the month or year to jump decades.",
            style = BdType.toastMeta,
            color = LocalBdColors.current.accent,
        )
    }
    StepBlock(step = 2, index = 1) {
        Spacer(Modifier.height(12.dp))
        BdCalendarCard(
            month = visibleMonth,
            selectedDate = uiState.birthDate,
            today = today,
            birthdayDays = emptySet(),
            onDateSelected = viewModel::updateBirthDate,
            onPreviousMonth = { visibleMonth = visibleMonth.minusMonths(1) },
            onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) },
            modifier = Modifier.padding(horizontal = 0.dp),
            selectableDates = { !it.isAfter(today) },
            onJumpToMonth = { showJump = true },
        )
        if (showJump) {
            BdMonthYearPickerDialog(
                initialMonth = visibleMonth,
                minYear = 1900,
                maxYear = today.year,
                onDismissRequest = { showJump = false },
                onConfirm = {
                    visibleMonth = it
                    showJump = false
                },
            )
        }
        uiState.birthDateError?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(message, style = BdType.toastMeta, color = LocalBdColors.current.urgent)
        }
    }
    StepBlock(step = 2, index = 2) {
        uiState.birthDate?.let { date ->
            val age = AgeUtils.calculateUpcomingAge(date)
            val zodiac = ZodiacUtils.getZodiacSign(date.month, date.dayOfMonth)
            val next = nextBirthday(date, today)
            val days = ChronoUnit.DAYS.between(today, next)
            Spacer(Modifier.height(12.dp))
            BdGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = age.toString(),
                            style = BdType.numeralTurning,
                            color = LocalBdColors.current.ink,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "TURNING",
                            style = BdType.capsLabel.copy(letterSpacing = 0.16.sp),
                            color = LocalBdColors.current.muted,
                        )
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text("ZODIAC", style = BdType.capsLabel, color = LocalBdColors.current.muted)
                            Text(zodiac, style = BdType.fieldValue, color = LocalBdColors.current.ink)
                        }
                    }
                    val dateLine =
                        "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.FULL, Locale.US)} " +
                            "${date.year} · next in $days days"
                    Text(dateLine, style = BdType.toastMeta, color = LocalBdColors.current.muted)
                }
            }
        }
    }
    StepBlock(step = 2, index = 3) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            BdCapsLabel("Remind me")
            Spacer(Modifier.weight(1f))
            Text(
                text = LeadTimeChipLabel.forDays(uiState.advanceNotificationDays),
                style = BdType.toastMeta,
                color = LocalBdColors.current.muted,
            )
        }
        Spacer(Modifier.height(8.dp))
        BdChipRow(
            chips = LeadTimeChipLabel.options,
            selected = LeadTimeChipLabel.optionForDays(uiState.advanceNotificationDays),
            labelOf = { it.label },
            onSelect = { viewModel.updateAdvanceNotificationDays(it.days) },
        )
    }
}

@Composable
private fun Step3Personalization(
    uiState: AddEditBirthdayUiState,
    viewModel: AddEditBirthdayViewModel,
) {
    val colors = LocalBdColors.current
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    val name = uiState.name.ifBlank { "them" }
    val date = uiState.birthDate
    val leadLabel = LeadTimeChipLabel.forDays(uiState.advanceNotificationDays)
    val clock =
        ReminderClock.format(
            uiState.notificationTime ?: LocalTime.of(uiState.notificationHour, uiState.notificationMinute),
        )
    val timeChoice =
        ReminderTimeChoice.of(
            uiState.notificationTime ?: LocalTime.of(uiState.notificationHour, uiState.notificationMinute),
        )
    val stepSummary =
        buildString {
            append(uiState.name.ifBlank { "This person" })
            date?.let {
                append(" · ${it.dayOfMonth} ${it.month.getDisplayName(TextStyle.FULL, Locale.US)} ${it.year}")
                append(" · turns ${AgeUtils.calculateUpcomingAge(it)}")
            }
        }

    StepBlock(step = 3, index = 0) {
        Spacer(Modifier.height(18.dp))
        Text("Make it personal.", style = BdType.addTitle, color = colors.ink)
        Spacer(Modifier.height(7.dp))
        Text(stepSummary, style = BdType.body, color = colors.muted)
        if (date != null) {
            Spacer(Modifier.height(16.dp))
            BdGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdDateChip(
                        top = chipMonthLabel(date, ChipScale.Hero),
                        day = date.dayOfMonth,
                        size = ChipScale.Row,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(uiState.name.ifBlank { "—" }, style = BdType.rowName, color = colors.ink)
                        Text(
                            text =
                                listOfNotNull(
                                    Relationship.fromStored(uiState.relationship)?.label,
                                    ZodiacUtils.getZodiacSign(date.month, date.dayOfMonth),
                                    "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.SHORT, Locale.US)}",
                                ).joinToString(" · "),
                            style = BdType.toastMeta,
                            color = colors.muted,
                        )
                    }
                }
            }
        }
    }
    StepBlock(step = 3, index = 1) {
        Spacer(Modifier.height(18.dp))
        BdTextField(
            value = uiState.notes,
            onValueChange = viewModel::updateNotes,
            label = "Note",
            hint = "Only you see this",
            placeholder = "Anything worth remembering",
            multiline = true,
            maxLength = 500,
            modifier = Modifier.fillMaxWidth(),
        )
    }
    StepBlock(step = 3, index = 2) {
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BdCapsLabel("Message tone")
            Spacer(Modifier.weight(1f))
            Text(
                "Only changes the wording.",
                style = BdType.toastMeta,
                color = colors.muted,
            )
        }
        Spacer(Modifier.height(8.dp))
        BdChipRow(
            chips = CardTone.entries.toList(),
            selected = uiState.cardTone,
            labelOf = { it.label },
            onSelect = viewModel::updateCardTone,
        )
    }
    StepBlock(step = 3, index = 3) {
        Spacer(Modifier.height(16.dp))
        BdGlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Text(
                    text = "REMINDER FOR ${uiState.name.uppercase(Locale.US).ifBlank { "THIS PERSON" }}",
                    style = BdType.capsLabel,
                    color = colors.muted,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                )
                BdSettingsToggleRow(
                    title = "Remind me",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = viewModel::updateNotificationsEnabled,
                    showDivider = false,
                )
                if (uiState.notificationsEnabled) {
                    BdSettingsRow(
                        title = "Lead time",
                        showDivider = false,
                        onClick = { expanded = if (expanded == "lead") null else "lead" },
                        trailing = { SettingsValue(leadLabel) },
                    )
                    if (expanded == "lead") {
                        BdChipRow(
                            chips = LeadTimeChipLabel.options,
                            selected = LeadTimeChipLabel.optionForDays(uiState.advanceNotificationDays),
                            labelOf = { it.label },
                            onSelect = { viewModel.updateAdvanceNotificationDays(it.days) },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        )
                    }
                    BdSettingsRow(
                        title = "Reminder time",
                        onClick = { expanded = if (expanded == "time") null else "time" },
                        trailing = { SettingsValue(clock) },
                    )
                    if (expanded == "time") {
                        BdChipRow(
                            chips = ReminderTimeChoice.options,
                            selected = timeChoice,
                            labelOf = { it.label },
                            onSelect = { choice ->
                                viewModel.updateNotificationTime(LocalTime.of(choice.hour, choice.minute))
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
    StepBlock(step = 3, index = 4) {
        if (uiState.notificationsEnabled) {
            Spacer(Modifier.height(12.dp))
            RuleCard(
                icon = BdIcon.Bell,
                title = "Just for $name",
                body = "$leadLabel at $clock.",
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text =
                if (uiState.notificationsEnabled) {
                    "We’ll notify you on $clock — $leadLabel before."
                } else {
                    "Reminders are off for $name."
                },
            style = BdType.toastMeta,
            color = colors.muted,
        )
    }
}

@Composable
private fun StepBlock(
    step: Int,
    index: Int,
    content: @Composable ColumnScope.() -> Unit,
) {
    val risePx = with(LocalDensity.current) { 12.dp.roundToPx() }
    val reveal = remember(step) { Animatable(0f) }
    LaunchedEffect(step) {
        reveal.snapTo(0f)
        delay(index * 40L)
        reveal.animateTo(1f, tween(220, easing = LinearEasing))
    }
    Column(
        modifier =
            Modifier.graphicsLayer {
                alpha = reveal.value
                translationY = (1f - reveal.value) * risePx
            },
        content = content,
    )
}

@Composable
private fun SettingsValue(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = BdType.settingsRowValue, color = LocalBdColors.current.muted)
        Spacer(Modifier.width(6.dp))
        BdIconView(BdIcon.ChevronRight, 12.dp, LocalBdColors.current.ink.copy(alpha = 0.55f))
    }
}

@Composable
private fun RuleCard(
    icon: BdIcon,
    title: String,
    body: String,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.scrim)
                .drawBehind {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.08f),
                        size = size,
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                .padding(11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.accent.copy(alpha = 0.12f))
                    .padding(7.dp),
        ) {
            BdIconView(icon, 14.dp, colors.accent)
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = BdType.toastTitle, color = colors.ink)
            Text(body, style = BdType.toastMeta, color = colors.muted)
        }
    }
}

private fun nextBirthday(
    birthDate: LocalDate,
    today: LocalDate,
): LocalDate {
    val monthDay = MonthDay.of(birthDate.monthValue, birthDate.dayOfMonth)
    val thisYear = monthDay.atYear(today.year)
    return if (thisYear.isBefore(today)) thisYear.plusYears(1) else thisYear
}

/** How long before the birthday to remind someone. */
enum class LeadTime(
    val days: Int,
    val label: String,
) {
    ONE_DAY(days = 1, label = "1 day"),
    THREE_DAYS(days = 3, label = "3 days"),
    ONE_WEEK(days = 7, label = "1 week"),
    ;

    companion object {
        val options: List<LeadTime> = entries.toList()

        fun of(days: Int): LeadTime = entries.firstOrNull { it.days == days } ?: ONE_DAY
    }
}

/** The line under the "Remind me" toggle. */
object ReminderSummary {
    fun of(uiState: AddEditBirthdayUiState): String {
        if (!uiState.notificationsEnabled) return "Off"
        val time = uiState.notificationTime
        val clock = if (time == null) DEFAULT_CLOCK else ReminderClock.format(time)
        val lead = LeadTimeChipLabel.forDays(uiState.advanceNotificationDays)
        return "$clock · $lead before"
    }

    const val DEFAULT_CLOCK: String = "9:00 AM"
}

/** Formats a reminder time as 12-hour with a space before the meridiem. */
object ReminderClock {
    fun format(time: LocalTime): String {
        val hour24 = time.hour
        val meridiem = if (hour24 < 12) "AM" else "PM"
        val hour12 = if (hour24 % 12 == 0) 12 else hour24 % 12
        return "%d:%02d %s".format(hour12, time.minute, meridiem)
    }
}
