package com.birthdayreminder.ui.components.birfdae

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import java.time.LocalDate

/**
 * The home top bar: wordmark, today's date and the filled add button.
 *
 * @param today the date shown on the right
 * @param onAddClick opens the add flow
 * @param modifier applied to the bar
 * @param filledAdd false renders the add button unfilled, as in the empty state
 */
@Composable
fun HomeTopBar(
    today: LocalDate,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    filledAdd: Boolean = true,
) {
    val colors = LocalBdColors.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 24.dp, end = 24.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Birf", style = BdType.wordmark, color = colors.ink)
            Text(" Dae", style = BdType.wordmark, color = colors.accent)
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = BirthdayFormat.capsDate(today),
            style = BdType.dateLabel,
            color = colors.muted,
            maxLines = 1,
        )
        Spacer(Modifier.width(12.dp))
        BdIconButton(
            onClick = onAddClick,
            icon = BdIcon.Plus,
            contentDescription = "Add birthday",
            filled = filledAdd,
        )
    }
}
