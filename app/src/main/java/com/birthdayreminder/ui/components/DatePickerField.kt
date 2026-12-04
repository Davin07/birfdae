package com.birthdayreminder.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.birthdayreminder.ui.components.birfdae.BdDateField
import java.time.LocalDate

/**
 * Backwards-compatible date field that delegates to [BdDateField].
 *
 * @param selectedDate current date
 * @param onDateSelected selected date
 * @param label field label
 * @param isError error state
 * @param errorMessage error copy
 * @param modifier applied to the field
 */
@Composable
fun DatePickerField(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    label: String = "Birthday",
    isError: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
) {
    BdDateField(
        selectedDate = selectedDate,
        onDateSelected = onDateSelected,
        label = label,
        modifier = modifier,
        isError = isError,
        errorMessage = errorMessage,
    )
}
