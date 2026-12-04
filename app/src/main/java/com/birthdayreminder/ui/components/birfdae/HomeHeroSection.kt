package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.birthdayreminder.domain.model.HomeHero
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors

/**
 * The home hero: eyebrow, 56 dp chip, name, age/relationship, streak,
 * 176 sp numeral and the quiet reminder action.
 *
 * The identity block is one semantics node that opens the person; the reminder
 * button stays a separate action.
 *
 * @param hero the words and date facts
 * @param onChipClick opens the primary person
 * @param onRemind runs the reminder action
 * @param modifier applied to the section
 */
@Composable
fun HomeHeroSection(
    hero: HomeHero,
    onChipClick: () -> Unit,
    onRemind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalBdColors.current
    val date = hero.occasion.nextOccurrence
    val identitySource = remember { MutableInteractionSource() }
    val announcement =
        listOfNotNull(
            hero.headline,
            hero.subLine,
            hero.supportingLine.takeIf { it.isNotEmpty() },
            BirthdayFormat.countdownAnnouncement(if (hero.isToday) 0 else hero.numeralValue),
            BirthdayFormat.heroDate(date),
        ).joinToString(", ")

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = identitySource,
                        indication = null,
                        onClick = onChipClick,
                    )
                    .clearAndSetSemantics {
                        contentDescription = announcement
                        role = Role.Button
                        onClick {
                            onChipClick()
                            true
                        }
                    },
        ) {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EyebrowChip(
                    text = hero.eyebrow,
                    showDot = true,
                    urgent = hero.isToday,
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        colors.ink.copy(alpha = 0.06f),
                                        colors.accent.copy(alpha = 0.34f),
                                    ),
                                ),
                            ),
                )
                Spacer(Modifier.width(12.dp))
                BdDateChip(
                    top = BirthdayFormat.chipTop(date, ChipScale.Hero),
                    day = date.dayOfMonth,
                    size = ChipScale.Hero,
                    interactionSource = identitySource,
                )
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = hero.headline,
                style = BdType.heroName,
                color = colors.ink,
                maxLines = 2,
            )
            Spacer(Modifier.height(7.dp))
            HeroSubLine(hero.subLine)
            if (hero.supportingLine.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = hero.supportingLine,
                    style = BdType.body.copy(fontSize = 11.5.sp, lineHeight = 18.sp),
                    color = colors.muted,
                    maxLines = 2,
                )
            }

            Spacer(Modifier.height(13.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                BdNumeral(
                    value = hero.numeralValue,
                    contentDescription =
                        if (hero.isToday) {
                            "Today, ${hero.numeralValue} years"
                        } else {
                            BirthdayFormat.countdownAnnouncement(hero.numeralValue)
                        },
                )
                Spacer(Modifier.width(18.dp))
                Column(modifier = Modifier.padding(bottom = 22.dp)) {
                    Text(
                        text = hero.unitLabel.uppercase(),
                        style =
                            BdType.body.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight(700),
                                lineHeight = 13.sp,
                            ),
                        color = colors.ink,
                        maxLines = 1,
                    )
                    if (!hero.isToday) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "to go",
                            style = BdType.body.copy(fontSize = 12.5.sp, lineHeight = 16.sp),
                            color = colors.muted,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BdSecondaryButton(
                text = hero.remindLabel,
                onClick = onRemind,
                leadingIcon = if (hero.isToday) null else BdIcon.Bell,
            )
            Text(
                text = BirthdayFormat.heroDate(date),
                style =
                    BdType.dateLabel.copy(
                        fontWeight = FontWeight(700),
                        letterSpacing = 0.11.em,
                    ),
                color = colors.muted,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HeroSubLine(subLine: String) {
    val colors = LocalBdColors.current
    val parts = subLine.split(" · ", limit = 2)
    val text =
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight(700))) {
                append(parts[0])
            }
            if (parts.size == 2) {
                withStyle(SpanStyle(color = colors.muted, fontWeight = FontWeight(400))) {
                    append(" · ${parts[1]}")
                }
            }
        }
    Text(
        text = text,
        style = BdType.body,
        maxLines = 1,
    )
}
