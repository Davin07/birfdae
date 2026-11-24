package com.birthdayreminder.ui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.birthdayreminder.domain.util.ZodiacUtils
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconView
import com.birthdayreminder.ui.theme.CardArtifactName
import com.birthdayreminder.ui.theme.CardArtifactQuote
import com.birthdayreminder.ui.theme.CardArtifactSignature
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The shareable birthday card artifact.
 *
 * Fixed colours and fixed type: it is exported to other apps and must not
 * follow the sender's accent, motion or system theme. The only personal input
 * is the birth date, which selects the two colour washes.
 *
 * @param name recipient
 * @param ageTurning the age being turned
 * @param birthDate drives the washes and zodiac
 * @param occasionDate the next occurrence printed on the card
 * @param senderName attribution
 * @param message the chosen line
 * @param createdAtYear provenance year, or null to omit
 * @param modifier applied to the card
 */
@Composable
fun BirthdayCardArtifact(
    name: String,
    ageTurning: Int,
    birthDate: LocalDate,
    occasionDate: LocalDate,
    senderName: String,
    message: CardMessage,
    createdAtYear: Int?,
    modifier: Modifier = Modifier,
) {
    val stops = remember(birthDate) { CardGradient.forBirthDate(birthDate) }
    val washA = stops.first()
    val washB = stops.last()
    val ink = CardInk
    val muted = CardMutedInk

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(0.78f)
                .clip(RoundedCornerShape(16.dp))
                .background(CardGround)
                .drawBehind {
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(washA.copy(alpha = 0.22f), Color.Transparent),
                            ),
                        radius = size.maxDimension * 0.68f,
                        center = Offset(size.width * 0.10f, size.height * 0.04f),
                    )
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(washB.copy(alpha = 0.12f), Color.Transparent),
                            ),
                        radius = size.maxDimension * 0.60f,
                        center = Offset(size.width * 0.94f, size.height * 0.92f),
                    )
                },
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(CardScrim)
                    .drawBehind {
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.075f),
                            size = size,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.40f),
                            topLeft = Offset(0f, 2.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(16.dp.toPx()),
                        )
                    },
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "HAPPY BIRTHDAY",
                    style = CardArtifactSignature.copy(letterSpacing = 0.20.em),
                    color = muted,
                )
                Spacer(Modifier.height(8.dp))
                CardDateChip(birthDate, stops.first(), CardChipInk)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = name,
                    style = CardArtifactName,
                    color = ink,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "turning $ageTurning",
                    style = CardArtifactQuote.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = muted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = occasionDate.format(CARD_DATE_FORMAT),
                    style = CardArtifactSignature,
                    color = muted,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdIconView(BdIcon.Birthday, 14.dp, ink)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = ZodiacUtils.getZodiacSign(birthDate.month, birthDate.dayOfMonth),
                        style = CardArtifactSignature,
                        color = ink,
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "\u201C${message.text}\u201D",
                    style = CardArtifactQuote,
                    color = ink,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                if (createdAtYear != null) {
                    Text(
                        text = "on your list since $createdAtYear",
                        style = CardArtifactSignature,
                        color = muted,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier =
                            Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = senderName.take(1).uppercase(Locale.US),
                            style = CardArtifactSignature.copy(fontSize = 9.sp),
                            color = ink,
                        )
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = attributionLine(senderName),
                        style = CardArtifactSignature,
                        color = muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun CardDateChip(
    date: LocalDate,
    chipFill: Color,
    ink: Color,
) {
    Box(
        modifier =
            Modifier
                .size(104.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(lerp(chipFill, Color.White, 0.10f), chipFill)))
                .drawBehind {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.22f),
                        topLeft = Offset(0f, 2.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(24.dp.toPx()),
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.month.name.take(3),
                style = CardArtifactSignature.copy(fontSize = 11.sp, letterSpacing = 0.16.em),
                color = ink.copy(alpha = 0.82f),
            )
            Text(
                text = date.dayOfMonth.toString(),
                style = CardArtifactName.copy(fontSize = 41.6.sp, lineHeight = 41.6.sp),
                color = ink,
            )
        }
    }
}

/**
 * The card's ink. Fixed, because the export must not depend on the sender's
 * theme.
 */
internal val CardInk: Color = Color(0xFFEAF2F3)

private val CardMutedInk = Color(0xFF9FADB2)
private val CardChipInk = Color(0xFF1A1A17)
private val CardGround = Color(0xFF0E1216)
private val CardScrim = Color(0x990E1216)

/**
 * The attribution line shared by the composable and the PNG renderer.
 *
 * @param senderName the sender, as known to the app
 */
internal fun attributionLine(senderName: String): String =
    if (senderName.equals("Birf Dae", ignoreCase = true)) {
        "Made with Birf Dae"
    } else {
        "from $senderName  ·  Birf Dae"
    }

/** e.g. 27 September 2026. */
internal val CARD_DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy")
