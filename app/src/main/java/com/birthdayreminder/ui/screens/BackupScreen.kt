package com.birthdayreminder.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.data.backup.ConflictStrategy
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdChoiceDialog
import com.birthdayreminder.ui.components.birfdae.BdGlassCard
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.components.birfdae.BdInlineError
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSecondaryButton
import com.birthdayreminder.ui.components.birfdae.BdToast
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.BackupError
import com.birthdayreminder.ui.viewmodel.BackupViewModel

/**
 * Backup & restore: export and import as two outlined cards.
 *
 * @param viewModel screen ViewModel
 * @param onNavigateBack returns to Settings
 */
@Composable
fun BackupScreen(
    viewModel: BackupViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var showConflictDialog by remember { mutableStateOf(false) }

    val runImport: (ConflictStrategy) -> Unit = { strategy ->
        pendingImportUri?.let { viewModel.importBirthdays(it, strategy) }
        showConflictDialog = false
        pendingImportUri = null
    }

    val exportLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.CreateDocument("application/json"),
            onResult = { uri: Uri? -> uri?.let { viewModel.exportBirthdays(it) } },
        )

    val importLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
            onResult = { uri: Uri? ->
                uri?.let {
                    pendingImportUri = it
                    viewModel.validateBackupFile(it)
                }
            },
        )

    LaunchedEffect(uiState.export.exportedCount) {
        if (uiState.export.exportedCount != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearExportSuccess()
        }
    }
    LaunchedEffect(uiState.import.summary) {
        if (uiState.import.summary != null) {
            kotlinx.coroutines.delay(3000)
            viewModel.clearImportSuccess()
        }
    }
    LaunchedEffect(uiState.validation.fileInfo, pendingImportUri) {
        if (uiState.validation.fileInfo != null && pendingImportUri != null) {
            showConflictDialog = true
        }
    }
    LaunchedEffect(uiState.validation.invalidReason) {
        if (uiState.validation.invalidReason != null) pendingImportUri = null
    }

    BdScreen(aurora = BdAurora.Settings) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
        ) {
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
                    color = LocalBdColors.current.muted,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(Modifier.width(48.dp))
            }
            Text(
                text = "Backup & restore",
                style = BdType.pageTitle,
                color = LocalBdColors.current.ink,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            )
            Text(
                text = "Export a copy, or restore one.",
                style = BdType.body,
                color = LocalBdColors.current.muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(16.dp))
            BackupCard(
                icon = BdIcon.Download,
                title = "Export birthdays",
                body =
                    "Create a backup of all your birthdays to a JSON file. " +
                        "You can save this file to your device or cloud storage.",
                buttonLabel = if (uiState.export.inProgress) "Exporting…" else "Export to file",
                loading = uiState.export.inProgress,
                enabled = !uiState.isBusy,
                onClick = { exportLauncher.launch(viewModel.generateDefaultBackupFileName()) },
            )
            Spacer(Modifier.height(16.dp))
            BackupCard(
                icon = BdIcon.Refresh,
                title = "Restore birthdays",
                body =
                    "Restore your birthdays from a previously created backup file. " +
                        "Select a JSON backup file to import.",
                buttonLabel = if (uiState.import.inProgress) "Importing…" else "Import from file",
                loading = uiState.import.inProgress,
                enabled = !uiState.isBusy,
                onClick = { importLauncher.launch(arrayOf("application/json")) },
            )

            uiState.export.exportedCount?.let { count ->
                Spacer(Modifier.height(16.dp))
                BdToast(
                    title = "Backup created.",
                    message = if (count == 1) "1 birthday exported." else "$count birthdays exported.",
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
            uiState.import.summary?.let { summary ->
                Spacer(Modifier.height(16.dp))
                val skipped = if (summary.skippedCount > 0) ", ${summary.skippedCount} skipped." else "."
                BdToast(
                    title = "Backup restored.",
                    message = "${summary.importedCount} birthdays imported$skipped",
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
            if (uiState.validation.invalidReason != null) {
                Spacer(Modifier.height(16.dp))
                BdInlineError(
                    title = "Invalid file",
                    message = "The selected file is not a valid backup file.",
                    modifier = Modifier.padding(horizontal = 24.dp),
                    onDismiss = { viewModel.clearValidationResult() },
                )
            }
            val error =
                uiState.export.error ?: uiState.import.error ?: uiState.validation.error
            if (error != null) {
                Spacer(Modifier.height(16.dp))
                BdInlineError(
                    title = "Backup failed",
                    message = backupErrorMessage(error),
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
            }
        }
    }

    if (showConflictDialog && pendingImportUri != null) {
        BdChoiceDialog(
            title = "Import conflicts",
            message = "Some birthdays in the backup file already exist. How would you like to handle these conflicts?",
            options =
                listOf(
                    "Skip existing birthdays" to { runImport(ConflictStrategy.SKIP) },
                    "Overwrite existing birthdays" to { runImport(ConflictStrategy.OVERWRITE) },
                    "Merge with existing birthdays" to { runImport(ConflictStrategy.MERGE) },
                ),
            onDismiss = {
                showConflictDialog = false
                pendingImportUri = null
            },
        )
    }
}

@Composable
private fun BackupCard(
    icon: BdIcon,
    title: String,
    body: String,
    buttonLabel: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalBdColors.current
    BdGlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BdIconView(icon, 24.dp, colors.accent)
                Spacer(Modifier.width(8.dp))
                Text(title, style = BdType.sectionTitle, color = colors.ink)
            }
            Spacer(Modifier.height(8.dp))
            Text(body, style = BdType.body, color = colors.muted)
            Spacer(Modifier.height(16.dp))
            BdSecondaryButton(
                text = buttonLabel,
                onClick = onClick,
                enabled = enabled,
                loading = loading,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun backupErrorMessage(error: BackupError): String =
    when (error) {
        is BackupError.Storage ->
            "Could not access the selected file." + (error.detail?.let { " ($it)" } ?: "")
        is BackupError.Database ->
            "The restore failed and your data was not changed. Please try again."
        is BackupError.InvalidFile -> "The selected file is not a valid backup file."
        is BackupError.UnsupportedVersion ->
            "This backup was created by a newer app version (format v${error.version}) " +
                "and cannot be imported. Please update the app first."
    }
