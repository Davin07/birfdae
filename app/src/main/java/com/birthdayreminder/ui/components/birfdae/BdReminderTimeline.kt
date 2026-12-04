package com.birthdayreminder.ui.components.birfdae

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Three nodes on one line: today, the lead day, the birthday.
 *
 * The diamond can be dragged when [onLeadAdjust] is supplied; the fill and the
 * lead date follow the finger, and the release settles in 220 ms. Without a
 * callback it is a static display driven by [fillFraction].
 *
 * @param today the reference day
 * @param leadDate the day the reminder fires
 * @param birthday the birthday
 * @param modifier applied to the timeline
 * @param fillFraction 0..1 of the today→birthday track when static
 * @param compact 56 dp form
 * @param enabled false renders at 40% and blocks dragging
 * @param onLeadAdjust invoked with the new lead time in days on release
 */
@Composable
fun BdReminderTimeline(
    today: LocalDate,
    leadDate: LocalDate,
    birthday: LocalDate,
    modifier: Modifier = Modifier,
    fillFraction: Float = 0.5f,
    compact: Boolean = false,
    enabled: Boolean = true,
    onLeadAdjust: ((Int) -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    val height = if (compact) BdSizes.timelineCompact else BdSizes.timeline
    val formatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)
    val totalDays = ChronoUnit.DAYS.between(today, birthday).toInt().coerceAtLeast(1)
    val leadDays = ChronoUnit.DAYS.between(today, leadDate).toInt().coerceIn(0, totalDays)
    var dragDays by remember { mutableStateOf<Int?>(null) }
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val displayDays = dragDays ?: leadDays
    val displayLeadDate = today.plusDays(displayDays.toLong())
    val displayDaysBeforeBirthday =
        ChronoUnit.DAYS.between(displayLeadDate, birthday).toInt().coerceIn(0, totalDays)
    val displayLeadLabel = reminderLeadLabel(displayDaysBeforeBirthday, compact)
    val birthdayIsToday = !birthday.isAfter(today)
    val twoNodeTrack = !birthdayIsToday && !leadDate.isAfter(today)
    val oneNodeTrack = birthdayIsToday
    val baseFraction =
        if (onLeadAdjust != null) {
            (displayDays.toFloat() / totalDays).coerceIn(0f, 1f)
        } else {
            fillFraction.coerceIn(0f, 1f)
        }
    val reduceMotion = LocalReduceMotion.current
    val animatedFraction by animateFloatAsState(
        targetValue = baseFraction,
        animationSpec =
            tween(
                durationMillis = if (dragDays != null || reduceMotion) 0 else 220,
                easing = BdMotion.snap,
            ),
        label = "leadFraction",
    )
    val description =
        when {
            oneNodeTrack -> "Reminder: birthday today, ${formatter.format(birthday)}"
            twoNodeTrack ->
                "Reminder: today ${formatter.format(today)}, " +
                    "birthday ${formatter.format(birthday)}"
            else ->
                "Reminder: today ${formatter.format(today)}, " +
                    "${displayLeadLabel.lowercase(Locale.US)} ${formatter.format(displayLeadDate)}, " +
                    "birthday ${formatter.format(birthday)}"
        }

    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
                .height(height)
                .graphicsLayer { alpha = if (enabled) 1f else 0.40f }
                .focusable(interactionSource = source)
                .pointerInput(onLeadAdjust, enabled, totalDays, oneNodeTrack, twoNodeTrack) {
                    if (onLeadAdjust != null && enabled && !oneNodeTrack && !twoNodeTrack) {
                        val width = size.width.toFloat()

                        fun dayAt(x: Float): Int {
                            val trackStart = width / 6f
                            val trackEnd = width * 5f / 6f
                            val fraction = ((x - trackStart) / (trackEnd - trackStart)).coerceIn(0f, 1f)
                            return (fraction * totalDays).roundToInt().coerceIn(0, totalDays)
                        }
                        detectHorizontalDragGestures(
                            onDragStart = { offset -> dragDays = dayAt(offset.x) },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragDays = dayAt(change.position.x)
                            },
                            onDragEnd = {
                                dragDays?.let(onLeadAdjust)
                                dragDays = null
                            },
                            onDragCancel = { dragDays = null },
                        )
                    }
                }
                .semantics {
                    contentDescription = description
                    if (onLeadAdjust != null && !oneNodeTrack && !twoNodeTrack) {
                        progressBarRangeInfo =
                            ProgressBarRangeInfo(
                                current = displayDaysBeforeBirthday.toFloat(),
                                range = 0f..totalDays.toFloat(),
                            )
                        stateDescription = "$displayDaysBeforeBirthday days before"
                        setProgress { value ->
                            onLeadAdjust(value.roundToInt().coerceIn(0, totalDays))
                            true
                        }
                    }
                },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val nodeY = 15.dp.toPx()
            val birthdayRadius = 6.dp.toPx()
            val todayRadius = 4.5.dp.toPx()
            val diamondScale = if (dragDays != null) 1.12f else 1f
            val leadRadius = 6.5.dp.toPx() * diamondScale

            fun track(
                start: Float,
                end: Float,
            ) {
                drawLine(
                    brush =
                        Brush.horizontalGradient(
                            0f to Color.White.copy(alpha = 0.14f),
                            0.5f to Color.White.copy(alpha = 0.30f),
                            1f to colors.accent.copy(alpha = 0.60f),
                            startX = start,
                            endX = end,
                        ),
                    start = Offset(start, nodeY),
                    end = Offset(end, nodeY),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            fun fill(
                start: Float,
                end: Float,
            ) {
                drawLine(
                    brush =
                        Brush.horizontalGradient(
                            listOf(Color.White.copy(alpha = 0.10f * 0.55f), colors.accent.copy(alpha = 0.55f)),
                            startX = start,
                            endX = end,
                        ),
                    start = Offset(start, nodeY),
                    end = Offset(end, nodeY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            fun glow(
                x: Float,
                alpha: Float,
                radius: Float,
            ) {
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            listOf(colors.accent.copy(alpha = alpha), Color.Transparent),
                            center = Offset(x, nodeY),
                            radius = radius,
                        ),
                    radius = radius,
                    center = Offset(x, nodeY),
                )
            }

            fun ring(
                x: Float,
                radius: Float,
            ) {
                drawCircle(colors.ground, cellRing(radius), Offset(x, nodeY))
            }

            fun diamond(x: Float) {
                rotate(45f, pivot = Offset(x, nodeY)) {
                    drawRoundRect(
                        color = colors.accent,
                        topLeft = Offset(x - leadRadius, nodeY - leadRadius),
                        size = Size(leadRadius * 2f, leadRadius * 2f),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                }
            }

            when {
                oneNodeTrack -> {
                    val centerX = size.width / 2f
                    glow(centerX, 0.45f, 14.dp.toPx())
                    ring(centerX, birthdayRadius)
                    drawCircle(colors.accent, birthdayRadius, Offset(centerX, nodeY))
                    if (focused) {
                        drawCircle(
                            color = colors.accent.copy(alpha = 0.55f),
                            radius = birthdayRadius + 2.dp.toPx(),
                            center = Offset(centerX, nodeY),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }

                twoNodeTrack -> {
                    val startX = size.width / 4f
                    val endX = size.width * 3f / 4f
                    val leadIsToday = leadDate == today
                    track(startX, endX)
                    if (leadIsToday) fill(startX, endX)
                    glow(endX, 0.45f, 14.dp.toPx())
                    ring(startX, if (leadIsToday) todayRadius else leadRadius)
                    ring(endX, birthdayRadius)
                    if (leadIsToday) {
                        drawCircle(Color.White.copy(alpha = 0.28f), todayRadius, Offset(startX, nodeY))
                    } else {
                        glow(startX, 0.55f, 18.dp.toPx())
                        diamond(startX)
                    }
                    drawCircle(colors.accent, birthdayRadius, Offset(endX, nodeY))
                    if (focused) {
                        drawCircle(
                            color = colors.accent.copy(alpha = 0.55f),
                            radius = (if (leadIsToday) todayRadius else leadRadius) + 2.dp.toPx(),
                            center = Offset(startX, nodeY),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }

                else -> {
                    val startX = size.width / 6f
                    val endX = size.width * 5f / 6f
                    val midX = startX + (endX - startX) * animatedFraction
                    track(startX, endX)
                    fill(startX, midX)
                    glow(midX, 0.55f, 18.dp.toPx())
                    glow(endX, 0.45f, 14.dp.toPx())
                    ring(startX, todayRadius)
                    ring(midX, leadRadius)
                    ring(endX, birthdayRadius)
                    drawCircle(Color.White.copy(alpha = 0.28f), todayRadius, Offset(startX, nodeY))
                    diamond(midX)
                    if (focused) {
                        drawCircle(
                            color = colors.accent.copy(alpha = 0.55f),
                            radius = leadRadius + 2.dp.toPx(),
                            center = Offset(midX, nodeY),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                    drawCircle(colors.accent, birthdayRadius, Offset(endX, nodeY))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 25.dp),
        ) {
            when {
                oneNodeTrack -> {
                    TimelineCell(
                        date = formatter.format(birthday),
                        label = "TODAY · BIRTHDAY",
                        dateColor = colors.accent,
                        labelColor = colors.accent,
                    )
                }

                twoNodeTrack -> {
                    TimelineCell(
                        date = formatter.format(today),
                        label = "TODAY",
                        dateColor = colors.ink,
                        labelColor = colors.muted,
                    )
                    TimelineCell(
                        date = formatter.format(birthday),
                        label = "BIRTHDAY",
                        dateColor = colors.ink,
                        labelColor = colors.muted,
                    )
                }

                else -> {
                    TimelineCell(
                        date = formatter.format(today),
                        label = "TODAY",
                        dateColor = colors.ink,
                        labelColor = colors.muted,
                    )
                    TimelineCell(
                        date = formatter.format(displayLeadDate),
                        label = displayLeadLabel,
                        dateColor = colors.accent,
                        labelColor = colors.accent,
                    )
                    TimelineCell(
                        date = formatter.format(birthday),
                        label = "BIRTHDAY",
                        dateColor = colors.ink,
                        labelColor = colors.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.TimelineCell(
    date: String,
    label: String,
    dateColor: Color,
    labelColor: Color,
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = date,
            style = BdType.timelineDate,
            color = dateColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = BdType.timelineLabel,
            color = labelColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.cellRing(radius: Float): Float = radius + 3.dp.toPx()

/**
 * The lead node's label.
 *
 * @param days days between today and the lead day
 * @param compact true renders `7D BEFORE` instead of `7 DAYS BEFORE`
 * @return an uppercase label
 */
fun reminderLeadLabel(
    days: Int,
    compact: Boolean = false,
): String =
    when {
        compact -> "${days}D BEFORE"
        days == 1 -> "1 DAY BEFORE"
        else -> "$days DAYS BEFORE"
    }
