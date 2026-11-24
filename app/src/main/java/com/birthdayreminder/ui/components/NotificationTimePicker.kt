package com.birthdayreminder.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.components.birfdae.BdDialog
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The 12-hour reminder clock as a modal BdDialog.
 *
 * A modal, not an inline panel: the picker is taller than the Settings
 * viewport on short phones, and its Set/Cancel actions must stay above the
 * bottom navigation.
 *
 * @param hour selected hour, 0..23
 * @param minute selected minute, 0..59
 * @param onTimeChange invoked when Set is confirmed
 * @param modifier applied to the picker
 * @param onDismiss invoked by Cancel or outside tap
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationTimePicker(
    hour: Int,
    minute: Int,
    onTimeChange: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier,
    onDismiss: () -> Unit = {},
) {
    val colors = LocalBdColors.current
    val state =
        rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = false,
        )

    BdDialog(
        onDismissRequest = onDismiss,
        title = "Reminder time",
        confirmLabel = "Set",
        onConfirm = {
            onTimeChange(state.hour, state.minute)
            onDismiss()
        },
        dismissLabel = "Cancel",
    ) {
        Column {
            TimePicker(
                state = state,
                modifier = modifier,
                colors =
                    TimePickerDefaults.colors(
                        clockDialColor = colors.scrim,
                        clockDialSelectedContentColor = colors.chipInk,
                        clockDialUnselectedContentColor = colors.ink,
                        selectorColor = colors.accent,
                        containerColor = Color.Transparent,
                        timeSelectorSelectedContainerColor = colors.accent.copy(alpha = 0.20f),
                        timeSelectorUnselectedContainerColor = colors.scrim,
                        timeSelectorSelectedContentColor = colors.accent,
                        timeSelectorUnselectedContentColor = colors.ink,
                    ),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
