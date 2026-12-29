package com.bharatcalendar.ui.screens

import com.bharatcalendar.ui.copy.BirthdayMode
import com.bharatcalendar.ui.components.QuietButton
import com.bharatcalendar.ui.components.EventRow
import com.bharatcalendar.model.EventOrder
import com.bharatcalendar.model.UserEvent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.bharatcalendar.R
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.FestivalFilter
import com.bharatcalendar.ui.FestivalsUiState
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.HolidayLabel
import com.bharatcalendar.ui.components.Segmented
import com.bharatcalendar.ui.components.ListSkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Festival index: a search line, one filter control and the year by month.
 */
@Composable
fun FestivalsScreen(
    state: FestivalsUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FestivalFilter) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit,
    onOpenMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit,
    today: LocalDate = LocalDate.now(),
    events: List<UserEvent> = emptyList(),
    onOpenEvent: (UserEvent) -> Unit = {},
    onAddBirthday: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val listState = rememberLazyListState()
    val grouped = remember(state.visibleFestivals) {
        state.visibleFestivals
            .groupBy { YearMonth.from(LocalDate.ofEpochDay(it.epochDay)) }
            .toSortedMap()
    }
    val hasQuery = state.query.isNotBlank()
    val hasFilter = state.filter != FestivalFilter.ALL

    // Open on what is coming up, jump to the top when the list changes, and keep
    // the reader's place when they come back to this tab.
    val listKey = "${state.query}|${state.filter}"
    var shownKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(listKey, state.loading) {
        if (state.loading || listKey == shownKey) return@LaunchedEffect
        val firstOpen = shownKey == null
        val inView = today.year == CalendarCoverage.YEAR
        var index = 0
        if (firstOpen && inView && !hasQuery) {
            for ((_, festivals) in grouped) {
                if (festivals.any { it.epochDay >= today.toEpochDay() }) break
                index += festivals.size + 1
            }
        }
        listState.scrollToItem(index)
        shownKey = listKey
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SearchLine(
            query = state.query,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Segmented(
            options = FestivalFilter.entries,
            selected = state.filter,
            label = { filterCopy(it, strings) },
            onSelect = onFilterChange,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        // A result count only means something while searching.
        if (hasQuery && !state.loading && state.error == null && state.filter != FestivalFilter.MINE) {
            Text(
                text = strings.festivalCountLabel(state.visibleFestivals.size),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }

        when {
            state.filter == FestivalFilter.MINE -> MyEvents(
                events = events,
                query = state.query,
                onOpen = onOpenEvent,
                onAddBirthday = onAddBirthday
            )
            state.loading -> ListSkeleton()
            state.error != null -> ErrorCard(
                title = strings.copy.errorFestivalsTitle,
                body = strings.copy.errorCalendarBody,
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
                    hasQuery -> ({
                        onQueryChange("")
                        if (hasFilter) onFilterChange(FestivalFilter.ALL)
                    })
                    hasFilter -> ({ onFilterChange(FestivalFilter.ALL) })
                    else -> null
                },
                modifier = Modifier
                    .padding(16.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                grouped.forEach { (month, festivals) ->
                    item(key = "month-$month") {
                        MonthSectionHeader(month = month, onOpenMonth = onOpenMonth)
                    }
                    items(festivals, key = { festival -> festival.id }) { festival ->
                        FestivalIndexRow(
                            festival = festival,
                            onClick = { onOpenFestival(festival) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchLine(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_search),
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            val focusManager = LocalFocusManager.current
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = strings.text(strings.copy.searchFestivals) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(scheme.onSurface),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = strings.text(strings.copy.searchFestivals),
                            style = MaterialTheme.typography.bodyLarge,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            )
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = strings.text(strings.copy.clearSearch),
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        HorizontalDivider(
            color = if (query.isNotEmpty()) scheme.onSurface else accents.ruleStrong,
            thickness = 1.dp
        )
    }
}

private fun filterCopy(filter: FestivalFilter, strings: AppStrings): Copy = when (filter) {
    FestivalFilter.ALL -> strings.copy.filterAll
    FestivalFilter.HOLIDAYS -> strings.copy.filterHolidays
    FestivalFilter.CULTURAL -> strings.copy.filterCultural
    FestivalFilter.MINE -> strings.copy.filterMine
}

/** Everything the user has added for the year, in date order. */
@Composable
private fun MyEvents(
    events: List<UserEvent>,
    query: String,
    onOpen: (UserEvent) -> Unit,
    onAddBirthday: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val shown = events
        .filter { query.isBlank() || it.title.contains(query.trim(), ignoreCase = true) }
        .sortedWith(EventOrder)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp)
    ) {
        item(key = "birthday") {
            if (strings.copy.birthday != BirthdayMode.NONE) {
                QuietButton(
                    text = strings.text(strings.copy.moonBirthday),
                    onClick = onAddBirthday,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }
        }
        if (shown.isEmpty()) {
            item(key = "none") {
                Text(
                    text = strings.text(strings.copy.noEventsYet),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
        items(shown, key = { it.id }) { event ->
            val date = LocalDate.ofEpochDay(event.epochDay)
            Column(Modifier.padding(top = 8.dp)) {
                Text(
                    text = strings.text(strings.gregorianDateCopy(date)),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                EventRow(event, onClick = { onOpen(event) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthSectionHeader(
    month: YearMonth,
    onOpenMonth: (YearMonth) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val monthYear = strings.monthYearCopy(month)
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.monthName(month.monthValue),
                modifier = Modifier.padding(end = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                color = scheme.onSurface
            )
            // Named in words, so the way into the month table is not hidden.
            Text(
                text = strings.text(strings.copy.viewMonth),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(
                        onClickLabel = strings.format(strings.copy.openMonth, strings.compact(monthYear)),
                        role = Role.Button,
                        onClick = { onOpenMonth(month) }
                    )
                    .wrapContentHeight()
                    .padding(start = 8.dp),
                style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.Underline),
                color = scheme.onSurface
            )
        }
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
    }
}

@Composable
private fun FestivalIndexRow(
    festival: FestivalEntity,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val date = LocalDate.ofEpochDay(festival.epochDay)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.width(48.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = if (festival.isPublicHoliday || date.dayOfWeek.value == 7) {
                        accents.red
                    } else {
                        scheme.onSurface
                    },
                    maxLines = 1
                )
                Text(
                    text = strings.weekdayShort(date.dayOfWeek.value),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                CopyText(
                    value = strings.festivalName(festival),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
                if (festival.isPublicHoliday) HolidayLabel()
            }
        }
        HorizontalDivider(color = accents.rule, thickness = 1.dp)
    }
}
