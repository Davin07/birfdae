package com.birthdayreminder.ui.components

import androidx.compose.runtime.Composable
import com.birthdayreminder.domain.error.ErrorResult
import com.birthdayreminder.ui.components.birfdae.BdConfirmDialog
import com.birthdayreminder.ui.components.birfdae.BdErrorDialog

/**
 * Central error dialog.
 *
 * @param error the failure
 * @param onRetry retry action, when the error is recoverable
 * @param onDismiss dismiss action
 */
@Composable
fun ErrorDialog(
    error: ErrorResult,
    onRetry: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    if (error.canRetry && onRetry != null) {
        BdConfirmDialog(
            title = "Error",
            message = error.message,
            confirmLabel = "Retry",
            onConfirm = onRetry,
            onDismiss = onDismiss,
        )
    } else {
        BdErrorDialog(
            title = "Error",
            message = error.message,
            onDismiss = onDismiss,
        )
    }
}

/** A simple error with one acknowledgement. */
@Composable
fun SimpleErrorDialog(
    message: String,
    onDismiss: () -> Unit,
) {
    BdErrorDialog(title = "Error", message = message, onDismiss = onDismiss)
}
