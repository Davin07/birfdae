package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.birthdayreminder.ui.theme.BdColors
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.theme.SpaceGrotesk
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The 54 dp text field, and the 108 dp note field when [multiline].
 *
 * Label above, field chrome, placeholder/value, optional clear, error below.
 *
 * @param value the current text
 * @param onValueChange invoked with the next text, already truncated
 * @param label the uppercase label above the field
 * @param modifier applied to the field column
 * @param placeholder resting placeholder
 * @param hint trailing hint on the label row
 * @param enabled false renders at 38%
 * @param isError true draws the urgent border and ring
 * @param multiline note field form
 * @param maxLength truncates input at this length
 * @param keyboardType keyboard type
 * @param imeAction IME action
 * @param onDone invoked for the done action
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BdTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    hint: String? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    multiline: Boolean = false,
    maxLength: Int? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: (() -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val bringIntoView = remember { BringIntoViewRequester() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var fieldSize by remember { mutableStateOf(IntSize.Zero) }
    LaunchedEffect(focused, fieldSize) {
        if (focused && fieldSize.height > 0) {
            scope.launch {
                bringIntoView.bringIntoView(
                    Rect(
                        0f,
                        0f,
                        fieldSize.width.toFloat(),
                        fieldSize.height + with(density) { 56.dp.toPx() },
                    ),
                )
            }
        }
    }
    val valueStyle =
        if (multiline) {
            BdType.fieldValue.copy(lineHeight = 22.4.sp)
        } else {
            BdType.fieldValue
        }

    Column(
        modifier =
            modifier
                .onSizeChanged { fieldSize = it }
                .bringIntoViewRequester(bringIntoView),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, top = 20.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = label.uppercase(Locale.US),
                style = BdType.fieldLabel,
                color = colors.muted,
                maxLines = 1,
            )
            if (hint != null) {
                Spacer(Modifier.weight(1f))
                Text(
                    text = hint,
                    style = BdType.fieldHint,
                    color = colors.muted,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (multiline) BdSizes.noteFieldMin else BdSizes.field)
                    .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
                    .bdFieldChrome(colors, focused, isError)
                    .padding(horizontal = 15.dp, vertical = if (multiline) 13.dp else 0.dp),
            contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = BdType.fieldPlaceholder,
                    color = colors.muted.copy(alpha = if (enabled) 1f else 0.50f),
                    maxLines = 1,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val truncated = if (maxLength != null) next.take(maxLength) else next
                    onValueChange(truncated)
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(end = if (!multiline && value.isNotEmpty()) 28.dp else 0.dp),
                enabled = enabled,
                textStyle = valueStyle.copy(color = colors.ink),
                singleLine = !multiline,
                minLines = if (multiline) 3 else 1,
                cursorBrush = SolidColor(colors.accent),
                interactionSource = source,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
                keyboardActions = KeyboardActions(onDone = { onDone?.invoke() }),
            )
            if (!multiline && value.isNotEmpty() && enabled) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.CenterEnd)
                            .minimumInteractiveComponentSize()
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { onValueChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    BdIconView(BdIcon.Close, 11.dp, colors.ink)
                }
            }
        }
        if (isError && errorMessage != null) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, style = BdType.helperText, color = colors.urgent)
        }
    }
}

/**
 * The multiline note field.
 *
 * @param value the current text
 * @param onValueChange invoked with the next text
 * @param label label above the field
 * @param modifier applied to the field
 * @param placeholder resting placeholder
 */
@Composable
fun BdTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
) {
    BdTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        modifier = modifier,
        placeholder = placeholder,
        multiline = true,
    )
}

/**
 * The 46 dp search field.
 *
 * @param query current text
 * @param onQueryChange invoked with the next text
 * @param modifier applied to the field
 * @param placeholder resting placeholder
 * @param onFocusChange reports focus changes
 */
@Composable
fun BdSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search names, months",
    onFocusChange: (Boolean) -> Unit = {},
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    LaunchedEffect(focused) { onFocusChange(focused) }

    Box(
        modifier =
            modifier
                .padding(start = 20.dp, end = 20.dp, top = 16.dp)
                .minimumInteractiveComponentSize()
                .then(
                    if (readOnly && onClick != null) {
                        Modifier.clickable(onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(BdSizes.search)
                    .bdFieldChrome(colors, focused, isError = false)
                    .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BdIconView(BdIcon.Search, 17.dp, colors.muted)
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(placeholder, style = BdType.body, color = colors.muted, maxLines = 1)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !readOnly,
                    textStyle = BdType.body.copy(color = colors.ink, fontWeight = FontWeight(700)),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.accent),
                    interactionSource = source,
                )
            }
            if (!readOnly && query.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier =
                        Modifier
                            .minimumInteractiveComponentSize()
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable { onQueryChange("") },
                    contentAlignment = Alignment.Center,
                ) {
                    BdIconView(BdIcon.Close, 11.dp, colors.ink)
                }
            }
        }
    }
}

/**
 * A read-only date field that opens the themed Material date picker.
 *
 * @param selectedDate the current date, or null
 * @param onDateSelected invoked with the picked date
 * @param label the uppercase label above the field
 * @param modifier applied to the column
 * @param isError true draws the urgent border
 * @param errorMessage shown below when [isError]
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BdDateField(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
) {
    val colors = LocalBdColors.current
    var showPicker by remember { mutableStateOf(false) }
    val state =
        rememberDatePickerState(
            initialSelectedDateMillis = selectedDate?.toUtcMillis(),
        )
    LaunchedEffect(selectedDate) {
        state.selectedDateMillis = selectedDate?.toUtcMillis()
    }
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)

    Column(modifier) {
        Text(
            text = label.uppercase(Locale.US),
            style = BdType.fieldLabel,
            color = colors.muted,
            modifier = Modifier.padding(start = 2.dp, end = 2.dp, top = 20.dp),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(BdSizes.field)
                    .bdFieldChrome(colors, focused = false, isError = isError)
                    .clickable { showPicker = true }
                    .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedDate?.format(formatter) ?: "Select a date",
                style = if (selectedDate != null) BdType.fieldValue else BdType.fieldPlaceholder,
                color = if (selectedDate != null) colors.ink else colors.muted,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            BdIconView(BdIcon.Calendar, 17.dp, colors.accent)
        }
        if (isError && errorMessage != null) {
            Spacer(Modifier.height(12.dp))
            Text(errorMessage, style = BdType.helperText, color = colors.urgent)
        }
    }

    if (showPicker) {
        val pickerColors =
            DatePickerDefaults.colors(
                containerColor = colors.ground,
                titleContentColor = colors.ink,
                headlineContentColor = colors.ink,
                weekdayContentColor = colors.muted,
                subheadContentColor = colors.muted,
                navigationContentColor = colors.ink,
                yearContentColor = colors.ink,
                dayContentColor = colors.ink,
                selectedDayContainerColor = colors.accent,
                selectedDayContentColor = colors.accentInk,
                todayContentColor = colors.accent,
                todayDateBorderColor = colors.accent,
            )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { onDateSelected(it.toLocalDate()) }
                        showPicker = false
                    },
                ) {
                    Text("OK", color = colors.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel", color = colors.muted)
                }
            },
            colors = pickerColors,
        ) {
            DatePicker(state = state, colors = pickerColors)
        }
    }
}

/**
 * The 104 dp photo affordance: dashed accent ring, initials, camera badge.
 *
 * With no photo this is the control that acquires one; it is the only place
 * initials are drawn at 104 dp.
 *
 * @param initial one or two initials
 * @param onClick opens the picker
 * @param modifier applied to the column
 * @param caption optional caption below the circle
 */
@Composable
fun BdPortraitPicker(
    initial: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    caption: String? = null,
) {
    val colors = LocalBdColors.current
    val source = remember { MutableInteractionSource() }
    val press = bdPressFraction(source)
    val initialStyle =
        TextStyle(
            fontFamily = SpaceGrotesk,
            fontSize = 48.sp,
            fontWeight = FontWeight(400),
            lineHeight = 48.sp,
        )

    Column(
        modifier =
            modifier.semantics {
                contentDescription = caption ?: "Add a photo"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(BdSizes.portrait)
                    .graphicsLayer {
                        scaleX = 1f - 0.03f * press
                        scaleY = 1f - 0.03f * press
                    }
                    .clickable(
                        interactionSource = source,
                        indication = null,
                        onClick = onClick,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    colors.bloom1.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.03f),
                                ),
                            ),
                        )
                        .drawBehind {
                            drawCircle(
                                color = colors.accent.copy(alpha = 0.55f),
                                radius = size.minDimension / 2f - 0.75.dp.toPx(),
                                style =
                                    Stroke(
                                        width = 1.5.dp.toPx(),
                                        pathEffect =
                                            PathEffect.dashPathEffect(
                                                floatArrayOf(6.dp.toPx(), 5.dp.toPx()),
                                            ),
                                    ),
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.07f),
                                radius = size.minDimension / 2f - 9.dp.toPx(),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        },
            )
            Text(
                text = initial,
                style = initialStyle,
                color = colors.ink,
                modifier = Modifier.offset(y = (-3).dp),
                textAlign = TextAlign.Center,
            )
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-1).dp, y = (-5).dp)
                        .size(30.dp)
                        .drawBehind {
                            drawCircle(
                                color = colors.chipLo,
                                radius = size.minDimension / 2f,
                                center =
                                    Offset(
                                        size.width / 2f,
                                        size.height / 2f + 2.dp.toPx(),
                                    ),
                            )
                            drawCircle(
                                color = colors.ground,
                                radius = size.minDimension / 2f,
                                style = Stroke(width = 2.dp.toPx()),
                            )
                        }
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(colors.chipHi, colors.chip))),
                contentAlignment = Alignment.Center,
            ) {
                BdIconView(BdIcon.Camera, 14.dp, colors.chipInk)
            }
        }
        if (caption != null) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = caption,
                style = BdType.fieldLabel.copy(letterSpacing = 0.16.sp),
                color = colors.accent,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun Modifier.bdFieldChrome(
    colors: BdColors,
    focused: Boolean,
    isError: Boolean,
): Modifier {
    val shape = RoundedCornerShape(BdRadii.field)
    val borderColor =
        when {
            isError -> colors.urgent.copy(alpha = 0.55f)
            focused -> colors.accent.copy(alpha = 0.55f)
            else -> Color.White.copy(alpha = 0.09f)
        }
    val ringColor =
        when {
            isError -> colors.urgent.copy(alpha = 0.12f)
            focused -> colors.accent.copy(alpha = 0.12f)
            else -> Color.Transparent
        }
    return this
        .drawBehind {
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.30f),
                topLeft = Offset(0f, 2.dp.toPx()),
                size = size,
                cornerRadius = CornerRadius(BdRadii.field.toPx()),
            )
        }
        .clip(shape)
        .background(colors.scrim)
        .drawBehind {
            drawRoundRect(
                color = borderColor,
                size = size,
                cornerRadius = CornerRadius(BdRadii.field.toPx()),
                style = Stroke(width = 1.dp.toPx()),
            )
            drawRoundRect(
                brush =
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.07f), Color.Transparent),
                        endY = 1.dp.toPx(),
                    ),
                topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                size = Size(size.width - 2.dp.toPx(), 1.dp.toPx()),
                cornerRadius = CornerRadius(BdRadii.field.toPx() - 1.dp.toPx()),
            )
            if (ringColor != Color.Transparent) {
                drawRoundRect(
                    color = ringColor,
                    topLeft = Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                    size = Size(size.width - 3.dp.toPx(), size.height - 3.dp.toPx()),
                    cornerRadius = CornerRadius(BdRadii.field.toPx() - 1.5.dp.toPx()),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }
        }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
