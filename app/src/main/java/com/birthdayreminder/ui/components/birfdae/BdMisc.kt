package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.birthdayreminder.data.local.entity.Birthday
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.format.DateTimeFormatter

/**
 * The 26 dp eyebrow pill: scrim, 1 dp rim, optional live dot.
 *
 * @param text the caps label
 * @param modifier applied to the pill
 * @param showDot shows the live dot
 * @param urgent uses the urgent dot size/colour
 */
@Composable
fun EyebrowChip(
    text: String,
    modifier: Modifier = Modifier,
    showDot: Boolean = false,
    urgent: Boolean = false,
) {
    val colors = LocalBdColors.current
    val shape = RoundedCornerShape(BdRadii.eyebrow)
    Row(
        modifier =
            modifier
                .height(26.dp)
                .clip(shape)
                .background(colors.scrim)
                .drawBehind {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.10f),
                        size = size,
                        cornerRadius = CornerRadius(BdRadii.eyebrow.toPx()),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (urgent) 7.dp else 8.dp),
    ) {
        if (showDot) {
            val dot = if (urgent) 5.dp else 6.dp
            Box(
                modifier =
                    Modifier
                        .size(dot)
                        .drawBehind {
                            drawCircle(
                                brush =
                                    Brush.radialGradient(
                                        listOf(colors.urgent.copy(alpha = 0.70f), Color.Transparent),
                                        radius = if (urgent) 8.dp.toPx() else 9.dp.toPx(),
                                    ),
                                radius = if (urgent) 8.dp.toPx() else 9.dp.toPx(),
                            )
                            drawCircle(colors.urgent)
                        },
            )
        }
        Text(
            text = text.uppercase(),
            style = BdType.eyebrow,
            color = colors.ink,
            maxLines = 1,
        )
    }
}

/**
 * The first-run block: glyph well, 190 sp zero, title, body and one action.
 *
 * @param count always 0 in the empty state; kept for the numeral contract
 * @param title the empty title
 * @param body the empty body
 * @param actionLabel the primary action
 * @param onAction invoked by the action
 * @param modifier applied to the centred column
 */
@Composable
fun BdEmptyState(
    count: Int,
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 34.dp)
                .padding(bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.scrim)
                    .drawBehind {
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.30f),
                            radius = size.minDimension / 2f,
                            center = Offset(size.width / 2f, size.height / 2f + 2.dp.toPx()),
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.minDimension / 2f - 0.5.dp.toPx(),
                            style = Stroke(width = 1.dp.toPx()),
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            BdIconView(BdIcon.Birthday, 24.dp, colors.accent)
        }
        BdNumeral(
            value = count,
            contentDescription = title,
            scale = NumeralScale.Empty,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = BdType.addTitle,
            color = colors.ink,
            maxLines = 2,
        )
        Spacer(Modifier.height(7.dp))
        Text(
            text = body,
            style = BdType.body.copy(fontSize = 12.sp, lineHeight = 19.2.sp),
            color = colors.muted,
            modifier = Modifier.width(250.dp),
            maxLines = 4,
        )
        Spacer(Modifier.height(22.dp))
        BdPrimaryButton(
            text = actionLabel,
            onClick = onAction,
            modifier = Modifier.width(230.dp),
            fillWidth = false,
            leadingIcon = BdIcon.Plus,
            trailingIcon = null,
        )
    }
}

/**
 * A 54 dp person-detail row: muted label, ink value, chevron.
 *
 * @param label the left label
 * @param value the right value
 * @param modifier applied to the row
 * @param subtitle optional second line
 * @param onClick makes the row clickable
 * @param showDivider draws a 1 dp hairline above
 */
@Composable
fun BdKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = false,
) {
    val colors = LocalBdColors.current
    Column(modifier.fillMaxWidth()) {
        if (showDivider) {
            GroupDivider()
        }
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                    .padding(horizontal = 0.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = BdType.body.copy(fontSize = 12.5.sp, fontWeight = FontWeight(500)),
                    color = colors.muted,
                    maxLines = 1,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = BdType.rowMeta,
                        color = colors.muted,
                        maxLines = 1,
                    )
                }
            }
            Text(
                text = value,
                style = BdType.body.copy(fontSize = 13.sp, fontWeight = FontWeight(700), lineHeight = 13.sp),
                color = colors.ink,
                maxLines = 1,
            )
            if (onClick != null) {
                Spacer(Modifier.width(6.dp))
                BdIconView(BdIcon.ChevronRight, 13.dp, colors.ink.copy(alpha = 0.55f))
            }
        }
    }
}

/**
 * The read-only note card.
 *
 * @param label the caps label
 * @param body the note, at most three lines
 * @param modifier applied to the card
 */
@Composable
fun BdNoteCard(
    label: String,
    body: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    BdGlassCard(modifier) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 17.dp, bottom = 18.dp)) {
            BdCapsLabel(label, accent = true)
            Spacer(Modifier.height(7.dp))
            Text(
                text = body,
                style = BdType.body,
                color = colors.ink,
                modifier = Modifier.width(300.dp),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The two portrait sizes that survive the refresh. */
enum class PortraitScale(
    val diameter: Dp,
) {
    Medium(56.dp),
    Large(104.dp),
}

/**
 * A person's photo. Nothing is drawn when there is no photo.
 *
 * @param photo the Coil model (path, URI or file)
 * @param modifier applied to the circle
 * @param size 56 in the header, 104 in the add flow
 */
@Composable
fun Portrait(
    photo: Any,
    modifier: Modifier = Modifier,
    size: PortraitScale = PortraitScale.Medium,
) {
    Box(
        modifier =
            modifier
                .size(size.diameter)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                .drawBehind {
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.30f),
                        radius = size.diameter.toPx() / 2f - 0.5.dp.toPx(),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                },
    ) {
        AsyncImage(
            model = photo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size.diameter),
        )
    }
}

/**
 * The person header's optional photo slot.
 *
 * @param birthday the person
 * @param modifier applied to the portrait
 */
@Composable
fun BirthdayPortrait(
    birthday: Birthday,
    modifier: Modifier = Modifier,
) {
    val uri = birthday.imageUri ?: return
    Box(
        modifier =
            modifier.semantics {
                contentDescription = "Photo of ${birthday.name}"
            },
        contentAlignment = Alignment.Center,
    ) {
        Portrait(photo = uri, modifier = Modifier.size(56.dp), size = PortraitScale.Medium)
    }
}

/** Date formatter shared by the person rows. */
private val personDateFormatter = DateTimeFormatter.ofPattern("d MMMM", java.util.Locale.US)

/**
 * The date under a person's name on the detail screen.
 *
 * @param birthday the person
 */
fun personDateLabel(birthday: Birthday): String = birthday.birthDate.format(personDateFormatter)
