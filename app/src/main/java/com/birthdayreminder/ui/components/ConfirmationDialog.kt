package com.birthdayreminder.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.birthdayreminder.ui.components.birfdae.BdChoiceDialog
import com.birthdayreminder.ui.components.birfdae.BdConfirmDialog
import com.birthdayreminder.ui.theme.BdTheme

/**
 * Shared confirmation dialog for deletions and other irreversible actions.
 *
 * @param title headline
 * @param message body
 * @param confirmButtonText confirm label
 * @param dismissButtonText dismiss label
 * @param onConfirm confirmed
 * @param onDismiss cancelled
 * @param isDestructive uses the urgent action treatment
 */
@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmButtonText: String = "Confirm",
    dismissButtonText: String = "Cancel",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    BdConfirmDialog(
        title = title,
        message = message,
        confirmLabel = confirmButtonText,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        destructive = isDestructive,
        dismissLabel = dismissButtonText,
    )
}

/** Delete confirmation for a person. */
@Composable
fun DeleteBirthdayDialog(
    birthdayName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    ConfirmationDialog(
        title = "Delete Birthday",
        message = "Are you sure you want to delete $birthdayName's birthday? This action cannot be undone.",
        confirmButtonText = "Delete",
        dismissButtonText = "Cancel",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        isDestructive = true,
    )
}

/** Save/discard confirmation for a dirty form. */
@Composable
fun UnsavedChangesDialog(
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onCancel: () -> Unit,
) {
    BdChoiceDialog(
        title = "Unsaved Changes",
        message = "You have unsaved changes. What would you like to do?",
        options =
            listOf(
                "Save" to onSave,
                "Discard" to onDiscard,
            ),
        onDismiss = onCancel,
    )
}

@Preview(showBackground = true)
@Composable
fun confirmationDialogPreview() {
    BdTheme {
        DeleteBirthdayDialog(birthdayName = "John Doe", onConfirm = {}, onDismiss = {})
    }
}
