package com.birthdayreminder.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.birthdayreminder.data.local.entity.Birthday
import com.birthdayreminder.ui.card.BirthdayCardArtifact
import com.birthdayreminder.ui.card.CardImageRenderer
import com.birthdayreminder.ui.card.CardMessage
import com.birthdayreminder.ui.card.CardMessagePicker
import com.birthdayreminder.ui.card.CardSharer
import com.birthdayreminder.ui.card.CardTone
import com.birthdayreminder.ui.card.zodiacFor
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdInlineError
import com.birthdayreminder.ui.components.birfdae.BdPrimaryButton
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSecondaryButton
import com.birthdayreminder.ui.components.birfdae.BdToast
import com.birthdayreminder.ui.components.birfdae.BdToneChipRow
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Hosts the shareable card and its actions.
 *
 * @param birthday the person, or null after deletion
 * @param nextOccurrence the occasion on the card
 * @param ageTurning the age being turned
 * @param senderName attribution
 * @param onNavigateBack leaves the screen
 * @param onShared records a completed share attempt
 */
@Composable
fun BirthdayCardScreen(
    birthday: Birthday?,
    nextOccurrence: java.time.LocalDate?,
    ageTurning: Int,
    senderName: String,
    onNavigateBack: () -> Unit,
    onShared: (birthdayId: Long, year: Int) -> Unit = { _, _ -> },
) {
    val colors = LocalBdColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var isSharing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var rerollSeed by remember { mutableStateOf(0) }
    var hasEditedLine by remember { mutableStateOf(false) }
    var tone by remember { mutableStateOf(CardTone.DEFAULT) }
    var toast by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toast, error) {
        if (toast != null || error != null) {
            delay(3000)
            toast = null
            error = null
        }
    }

    if (birthday == null) {
        BdScreen(aurora = BdAurora.Person) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BdIconButton(
                        onClick = onNavigateBack,
                        icon = BdIcon.Back,
                        contentDescription = "Back",
                    )
                    Text(
                        text = "CARD",
                        style = BdType.capsLabel,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(48.dp))
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "That birthday is no longer on your list.",
                    style = BdType.body,
                    color = colors.muted,
                )
            }
        }
        return
    }

    val message: CardMessage =
        remember(birthday.id, tone, rerollSeed, hasEditedLine) {
            val zodiac = zodiacFor(birthday.birthDate)
            if (rerollSeed == 0) {
                CardMessagePicker.initial(
                    name = birthday.name,
                    ageTurning = ageTurning,
                    zodiac = zodiac,
                    personalNote = if (hasEditedLine) null else birthday.notes,
                    tone = tone,
                )
            } else {
                val previous =
                    CardMessagePicker.initial(
                        name = birthday.name,
                        ageTurning = ageTurning,
                        zodiac = zodiac,
                        personalNote = null,
                        tone = tone,
                        seed = rerollSeed - 1,
                    )
                CardMessagePicker.reroll(previous, birthday.name, ageTurning, zodiac, rerollSeed)
            }
        }

    BdScreen(aurora = BdAurora.Person) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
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
                    text = "CARD",
                    style = BdType.capsLabel,
                    color = colors.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(48.dp))
            }
            Text(
                text = "Share the card",
                style = BdType.pageTitle,
                color = colors.ink,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Personalised from the birthday you saved.",
                style = BdType.body,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(24.dp))
            BirthdayCardArtifact(
                name = birthday.name,
                ageTurning = ageTurning,
                birthDate = birthday.birthDate,
                occasionDate = nextOccurrence ?: birthday.birthDate,
                senderName = senderName,
                message = message,
                createdAtYear = birthday.createdAt.year,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(24.dp))
            BdPrimaryButton(
                text = if (isSharing) "Preparing…" else "Share on WhatsApp",
                onClick = {
                    if (isSharing) return@BdPrimaryButton
                    scope.launch {
                        isSharing = true
                        val uri =
                            CardImageRenderer.renderAndWrite(
                                context = context,
                                name = birthday.name,
                                ageTurning = ageTurning,
                                birthDate = birthday.birthDate,
                                occasionDate = nextOccurrence ?: birthday.birthDate,
                                senderName = senderName,
                                message = message,
                                createdAtYear = birthday.createdAt.year,
                                fileName = "card_${birthday.id}",
                            )
                        val shareText = CardSharer.shareMessage(birthday.name, ageTurning, message.text)
                        val whatsapp = uri?.let { CardSharer.whatsappIntent(it, shareText) }
                        val chosen =
                            if (whatsapp != null && CardSharer.canResolve(context, whatsapp)) {
                                whatsapp
                            } else {
                                uri?.let { CardSharer.genericShareIntent(it, shareText) }
                                    ?: Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                            }
                        val started =
                            runCatching { context.startActivity(Intent.createChooser(chosen, "Share card")) }
                                .isSuccess
                        isSharing = false
                        if (started) {
                            onShared(birthday.id, (nextOccurrence ?: birthday.birthDate).year)
                        } else {
                            clipboard.setText(AnnotatedString(shareText))
                            error = "WhatsApp is not available, so the message was copied instead."
                        }
                    }
                },
                enabled = !isSharing,
                loading = isSharing,
                trailingIcon = null,
                modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BdSecondaryButton(
                    text = "Copy text",
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        toast = "Message copied."
                    },
                    modifier = Modifier.weight(1f),
                )
                BdSecondaryButton(
                    text = if (isSaving) "Saving…" else "Save image",
                    onClick = {
                        if (isSaving) return@BdSecondaryButton
                        scope.launch {
                            isSaving = true
                            val uri =
                                CardImageRenderer.saveToGallery(
                                    context = context,
                                    name = birthday.name,
                                    ageTurning = ageTurning,
                                    birthDate = birthday.birthDate,
                                    occasionDate = nextOccurrence ?: birthday.birthDate,
                                    senderName = senderName,
                                    message = message,
                                    createdAtYear = birthday.createdAt.year,
                                )
                            isSaving = false
                            if (uri != null) {
                                toast = "Saved to Pictures/Birf Dae."
                            } else {
                                error = "Couldn't save the card."
                            }
                        }
                    },
                    enabled = !isSaving,
                    loading = isSaving,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(24.dp))
            Text(
                text = "TRY ANOTHER LINE",
                style = BdType.capsLabel,
                color = colors.ink,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                text = "Re-rolls the words, never the colours.",
                style = BdType.toastMeta,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(12.dp))
            BdToneChipRow(
                selected = tone,
                onSelect = {
                    tone = it
                    hasEditedLine = true
                    rerollSeed = 0
                },
                onReroll = {
                    hasEditedLine = true
                    rerollSeed++
                },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            if (toast != null || error != null) {
                Spacer(Modifier.height(16.dp))
                if (error != null) {
                    BdInlineError(
                        title = "Couldn’t prepare the card",
                        message = error.orEmpty(),
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                } else {
                    BdToast(
                        title = toast.orEmpty(),
                        message = "",
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
        }
    }
}

/**
 * Clears share images that are no longer needed.
 *
 * @param context used to reach the cache
 */
internal fun cleanupSharedCards(context: Context) {
    CardSharer.clearSharedCards(context)
}
