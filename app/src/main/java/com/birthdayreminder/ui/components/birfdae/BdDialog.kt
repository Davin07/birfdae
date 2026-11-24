package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * A dark glass dialog host with a title, body slot and actions.
 *
 * @param onDismissRequest called on outside tap or back
 * @param title the dialog title
 * @param confirmLabel the confirm action label
 * @param onConfirm invoked by confirm
 * @param dismissLabel optional dismiss action label
 * @param content the body content
 */
@Composable
fun BdDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    DialogFrame(onDismissRequest = onDismissRequest) {
        Text(
            text = title,
            style = BdType.rowName.copy(fontSize = 17.sp, lineHeight = 20.sp),
            color = LocalBdColors.current.ink,
        )
        Spacer(Modifier.height(10.dp))
        content()
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BdPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                trailingIcon = null,
            )
            if (dismissLabel != null) {
                BdGhostButton(
                    text = dismissLabel,
                    onClick = onDismissRequest,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * A confirm/cancel dialog with a body message.
 *
 * @param title the dialog title
 * @param message the body
 * @param confirmLabel the confirm action label
 * @param onConfirm invoked by confirm
 * @param onDismiss invoked by cancel or outside tap
 * @param destructive renders the confirm action in the urgent treatment
 */
@Composable
fun BdConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = false,
    dismissLabel: String = "Cancel",
) {
    val colors = LocalBdColors.current
    DialogFrame(onDismissRequest = onDismiss) {
        Text(
            text = title,
            style = BdType.rowName.copy(fontSize = 17.sp, lineHeight = 20.sp),
            color = colors.ink,
        )
        Spacer(Modifier.height(10.dp))
        Text(message, style = BdType.body, color = colors.muted)
        Spacer(Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (destructive) {
                DestructiveAction(text = confirmLabel, onClick = onConfirm)
            } else {
                BdPrimaryButton(text = confirmLabel, onClick = onConfirm, trailingIcon = null)
            }
            BdGhostButton(
                text = dismissLabel,
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * A multiple-choice dialog used by the backup conflict strategy.
 *
 * @param title the dialog title
 * @param message the body
 * @param options one label/action pair per row
 * @param onDismiss cancel or outside tap
 */
@Composable
fun BdChoiceDialog(
    title: String,
    message: String,
    options: List<Pair<String, () -> Unit>>,
    onDismiss: () -> Unit,
) {
    val colors = LocalBdColors.current
    DialogFrame(onDismissRequest = onDismiss) {
        Text(
            text = title,
            style = BdType.rowName.copy(fontSize = 17.sp, lineHeight = 20.sp),
            color = colors.ink,
        )
        Spacer(Modifier.height(10.dp))
        Text(message, style = BdType.body, color = colors.muted)
        Spacer(Modifier.height(14.dp))
        Column {
            options.forEachIndexed { index, (label, action) ->
                if (index > 0) GroupDivider()
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable(onClick = action),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(label, style = BdType.settingsRowTitle, color = colors.ink)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        BdGhostButton(
            text = "Cancel",
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * An error dialog with a single acknowledgement.
 *
 * @param title the failure, stated in the past tense
 * @param message the fix
 * @param onDismiss invoked by the button or outside tap
 */
@Composable
fun BdErrorDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
) {
    val colors = LocalBdColors.current
    BdDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmLabel = "OK",
        onConfirm = onDismiss,
    ) {
        Text(message, style = BdType.body, color = colors.muted)
    }
}

@Composable
private fun DialogFrame(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalBdColors.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier =
                    Modifier
                        .widthIn(max = 320.dp)
                        .clip(RoundedCornerShape(BdRadii.card))
                        .background(colors.ground)
                        .drawBehind {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.075f),
                                size = size,
                                cornerRadius = CornerRadius(BdRadii.card.toPx()),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                            drawRoundRect(
                                color = Color.Black.copy(alpha = 0.40f),
                                topLeft = androidx.compose.ui.geometry.Offset(0f, 2.dp.toPx()),
                                size = size,
                                cornerRadius = CornerRadius(BdRadii.card.toPx()),
                            )
                        }
                        .padding(20.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun DestructiveAction(
    text: String,
    onClick: () -> Unit,
) {
    val colors = LocalBdColors.current
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(BdRadii.button))
                .background(colors.urgentSoft)
                .drawBehind {
                    drawRoundRect(
                        color = colors.urgent.copy(alpha = 0.34f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.button.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = BdType.secondaryButton, color = colors.urgent, textAlign = TextAlign.Center)
    }
}
