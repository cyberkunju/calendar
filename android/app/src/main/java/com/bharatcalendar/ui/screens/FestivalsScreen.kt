package com.bharatcalendar.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.FestivalFilter
import com.bharatcalendar.ui.FestivalsUiState
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.FestivalRow
import com.bharatcalendar.ui.components.ListSkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import java.time.LocalDate
import java.time.YearMonth

/**
 * Festivals screen: native + English search, All/Holidays/Cultural filter chips, results
 * grouped by month, and month headers that jump the calendar to that month.
 */
@Composable
fun FestivalsScreen(
    state: FestivalsUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FestivalFilter) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit,
    onOpenMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val grouped = remember(state.visibleFestivals) {
        state.visibleFestivals
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.epochDay)) }
            .toSortedMap()
    }
    val hasQuery = state.query.isNotBlank()
    val hasFilter = state.filter != FestivalFilter.ALL

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = MaterialTheme.shapes.large,
                placeholder = {
                    Text(
                        text = strings.text(strings.copy.searchFestivals),
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.text(strings.copy.clearSearch),
                                tint = scheme.onSurfaceVariant
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FestivalFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.filter == filter,
                        onClick = { onFilterChange(filter) },
                        label = {
                            Text(
                                text = strings.compact(filterCopy(filter, strings)),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            if (!state.loading && state.error == null) {
                Text(
                    text = strings.format(strings.copy.festivalsCount, state.visibleFestivals.size),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(2.dp))
        }

        when {
            state.loading -> ListSkeleton()
            state.error != null -> ErrorCard(
                title = strings.copy.errorFestivalsTitle,
                body = strings.copy.errorCalendarBody,
                technicalDetail = state.error,
                onRetry = onRetry,
                modifier = Modifier.padding(16.dp)
            )
            grouped.isEmpty() -> EmptyStateCard(
                title = if (hasQuery) strings.copy.noSearchResults else strings.copy.filterNoResults,
                actionLabel = when {
                    hasQuery -> strings.copy.clearSearch
                    hasFilter -> strings.copy.filterAll
                    else -> null
                },
                onAction = when {
                    hasQuery -> ({ onQueryChange("") })
                    hasFilter -> ({ onFilterChange(FestivalFilter.ALL) })
                    else -> null
                },
                modifier = Modifier.padding(16.dp)
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                grouped.forEach { (month, festivals) ->
                    item(key = "month-$month") {
                        MonthGroupHeader(
                            month = month,
                            festivalCount = festivals.size,
                            onOpenMonth = onOpenMonth
                        )
                    }
                    items(festivals, key = { festival -> festival.id }) { festival ->
                        FestivalRow(
                            festival = festival,
                            onClick = { onOpenFestival(festival) }
                        )
                    }
                }
            }
        }
    }
}

private fun filterCopy(filter: FestivalFilter, strings: AppStrings): Copy = when (filter) {
    FestivalFilter.ALL -> strings.copy.filterAll
    FestivalFilter.HOLIDAYS -> strings.copy.filterHolidays
    FestivalFilter.CULTURAL -> strings.copy.filterCultural
}

@Composable
private fun MonthGroupHeader(
    month: YearMonth,
    festivalCount: Int,
    onOpenMonth: (YearMonth) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val monthYear = strings.monthYearCopy(month)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    onClickLabel = strings.format(strings.copy.openMonth, strings.compact(monthYear)),
                    role = Role.Button,
                    onClick = { onOpenMonth(month) }
                )
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CopyText(
                value = monthYear,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onBackground,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant,
                heading = true
            )
            Text(
                text = strings.format(strings.copy.festivalsCount, festivalCount),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.5f))
    }
}
