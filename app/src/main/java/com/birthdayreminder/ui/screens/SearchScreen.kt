package com.birthdayreminder.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.domain.model.SearchFilter
import com.birthdayreminder.ui.components.birfdae.BdAurora
import com.birthdayreminder.ui.components.birfdae.BdCapsLabel
import com.birthdayreminder.ui.components.birfdae.BdGlassStack
import com.birthdayreminder.ui.components.birfdae.BdIcon
import com.birthdayreminder.ui.components.birfdae.BdIconButton
import com.birthdayreminder.ui.components.birfdae.BdMonthTile
import com.birthdayreminder.ui.components.birfdae.BdPersonRow
import com.birthdayreminder.ui.components.birfdae.BdRelationChip
import com.birthdayreminder.ui.components.birfdae.BdScreen
import com.birthdayreminder.ui.components.birfdae.BdSearchField
import com.birthdayreminder.ui.components.birfdae.ChipScale
import com.birthdayreminder.ui.components.birfdae.RowDensity
import com.birthdayreminder.ui.components.birfdae.bdNavBarClearance
import com.birthdayreminder.ui.components.birfdae.chipMonthLabel
import com.birthdayreminder.ui.theme.BdType
import com.birthdayreminder.ui.theme.LocalBdColors
import com.birthdayreminder.ui.viewmodel.SearchViewModel
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

/**
 * People search: query field, relationship filters, results, recents and the
 * month browser. Search is reached from All birthdays and keeps the nav.
 *
 * @param onNavigateBack returns to All birthdays
 * @param onOpenPerson opens a person
 * @param viewModel screen ViewModel
 */
@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onOpenPerson: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalBdColors.current
    val filtered = uiState.query.isNotBlank() || uiState.filter != SearchFilter.ALL
    val queryMonth =
        remember(uiState.query) {
            Month.entries.firstOrNull {
                it.getDisplayName(TextStyle.FULL, Locale.US).equals(uiState.query.trim(), ignoreCase = true) ||
                    it.getDisplayName(TextStyle.SHORT, Locale.US).equals(uiState.query.trim(), ignoreCase = true)
            }
        }

    BdScreen(aurora = BdAurora.Search) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = bdNavBarClearance()),
        ) {
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdIconButton(
                        onClick = onNavigateBack,
                        icon = BdIcon.Back,
                        contentDescription = "Back",
                    )
                    Text(
                        text = "SEARCH",
                        style = BdType.capsLabel,
                        color = colors.muted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(48.dp))
                }
            }
            item {
                BdSearchField(
                    query = uiState.query,
                    onQueryChange = viewModel::onQueryChanged,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
            item {
                Row(
                    modifier =
                        Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SearchFilter.entries.forEach { filter ->
                        BdRelationChip(
                            text = filter.label,
                            selected = uiState.filter == filter,
                            onClick = { viewModel.onFilterChanged(filter) },
                        )
                    }
                }
            }
            item {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdCapsLabel("Results")
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${uiState.results.size} ${if (uiState.results.size == 1) "match" else "matches"}",
                        style = BdType.monthHeaderCount,
                        color = colors.accent,
                    )
                }
            }
            if (uiState.results.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = if (filtered) "No matches" else "No birthdays yet",
                            style = BdType.addTitle,
                            color = colors.ink,
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(
                            text =
                                if (filtered) {
                                    "Try a different name or clear the filter."
                                } else {
                                    "People you add will show up here."
                                },
                            style = BdType.body,
                            color = colors.muted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                item {
                    BdGlassStack(modifier = Modifier.padding(horizontal = 18.dp)) {
                        Column {
                            uiState.results.forEach { birthday ->
                                BdPersonRow(
                                    name = birthday.name,
                                    meta = searchMeta(birthday),
                                    countdown = birthday.daysUntilNext,
                                    chipTop = chipMonthLabel(birthday.nextOccurrence, ChipScale.Row),
                                    chipDay = birthday.nextOccurrence.dayOfMonth,
                                    onClick = { onOpenPerson(birthday.id) },
                                    density = RowDensity.List,
                                )
                            }
                        }
                    }
                }
            }
            if (uiState.recentNames.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BdCapsLabel("Recent")
                        Spacer(Modifier.weight(1f))
                        Text("Last 30 days", style = BdType.capsLabel, color = colors.muted)
                    }
                }
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        uiState.recentNames.forEach { name ->
                            BdRelationChip(
                                text = name,
                                selected = false,
                                onClick = { viewModel.onQueryChanged(name) },
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BdCapsLabel("Browse by month")
                    Spacer(Modifier.weight(1f))
                    Text("12 months", style = BdType.capsLabel, color = colors.muted)
                }
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Month.entries.chunked(4).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { month ->
                                BdMonthTile(
                                    month = month,
                                    count = uiState.monthCounts[month] ?: 0,
                                    onClick = {
                                        if (queryMonth == month) {
                                            viewModel.onQueryChanged("")
                                        } else {
                                            viewModel.onQueryChanged(
                                                month.getDisplayName(TextStyle.FULL, Locale.US),
                                            )
                                        }
                                    },
                                    selected = queryMonth == month,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
    }
}

private fun searchMeta(birthday: BirthdayWithCountdown): String {
    val relationship = birthday.birthday.relationship?.takeIf { it.isNotBlank() }
    val turns = "turns ${birthday.age}"
    return if (relationship == null) turns else "$relationship · $turns"
}
