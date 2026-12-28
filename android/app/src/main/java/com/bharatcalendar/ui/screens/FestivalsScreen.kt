package com.bharatcalendar.ui.screens

import com.bharatcalendar.model.AppLanguageMode
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.FestivalFilter
import com.bharatcalendar.ui.FestivalsUiState
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.FitText
import com.bharatcalendar.ui.components.ListSkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Festival index: a printed index page with a ruled search line, category filters,
 * a 2026–2028 / All year switcher and month sections.
 */
@Composable
fun FestivalsScreen(
    state: FestivalsUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FestivalFilter) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit,
    onOpenMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit,
    onYearChange: (Int?) -> Unit = {},
    today: LocalDate = LocalDate.now()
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
    val yearLabel = state.selectedYear?.toString() ?: strings.text(strings.copy.allYears)

    // Open on what is coming up, jump to the top when the list changes, and keep
    // the reader's place when they come back to this tab.
    val listKey = "${state.query}|${state.filter}|${state.selectedYear}"
    var shownKey by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(listKey, state.loading) {
        if (state.loading || listKey == shownKey) return@LaunchedEffect
        val firstOpen = shownKey == null
        val inView = state.selectedYear == null || state.selectedYear == today.year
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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
        FilterTabs(
            selected = state.filter,
            onFilterChange = onFilterChange,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        YearSelectorRow(
            selectedYear = state.selectedYear,
            onYearChange = onYearChange,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!state.loading && state.error == null) {
                Text(
                    text = strings.festivalCountLabel(state.visibleFestivals.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = accents.red
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = yearLabel,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
        }
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 14.dp),
            color = accents.ruleStrong,
            thickness = 1.dp
        )

        when {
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
                    state.selectedYear != null -> strings.copy.allYears
                    else -> null
                },
                onAction = when {
                    hasQuery -> ({
                        onQueryChange("")
                        if (hasFilter) onFilterChange(FestivalFilter.ALL)
                    })
                    hasFilter -> ({ onFilterChange(FestivalFilter.ALL) })
                    state.selectedYear != null -> ({ onYearChange(null) })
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
                        MonthSectionHeader(
                            month = month,
                            festivalCount = festivals.size,
                            onOpenMonth = onOpenMonth
                        )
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
private fun YearSelectorRow(
    selectedYear: Int?,
    onYearChange: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val options: List<Int?> = remember { CalendarCoverage.years + listOf<Int?>(null) }
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEach { year ->
            val selected = year == selectedYear
            val label = year?.toString() ?: strings.text(strings.copy.allYears)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) accents.masthead else scheme.surfaceContainerLow)
                    .border(
                        width = 1.dp,
                        color = if (selected) accents.masthead else accents.rule,
                        shape = RoundedCornerShape(4.dp)
                    )
                    .selectable(
                        selected = selected,
                        role = Role.Tab,
                        onClick = { onYearChange(year) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                FitText(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) accents.onMasthead else scheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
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
                painter = painterResource(id = R.drawable.ic_search_art),
                contentDescription = null,
                tint = accents.red,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            val focusManager = LocalFocusManager.current
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = strings.text(strings.copy.searchFestivals) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                cursorBrush = SolidColor(accents.red),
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
            color = if (query.isNotEmpty()) accents.red else accents.ruleStrong,
            thickness = 1.dp
        )
    }
}

@Composable
private fun FilterTabs(
    selected: FestivalFilter,
    onFilterChange: (FestivalFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        FestivalFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onFilterChange(filter) }
                    )
                    .padding(top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val label = filterCopy(filter, strings)
                // A fixed line height keeps the three underlines level when the
                // labels shrink by different amounts.
                val labelHeight = with(LocalDensity.current) { 20.sp.toDp() }
                FitText(
                    text = strings.text(label),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        letterSpacing = 0.sp
                    ),
                    color = if (isSelected) accents.red else scheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(labelHeight).padding(horizontal = 2.dp)
                )
                strings.secondary(label)?.let { english ->
                    FitText(
                        text = english,
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(labelHeight).padding(horizontal = 2.dp)
                    )
                }
                Spacer(Modifier.height(5.dp))
                HorizontalDivider(
                    color = if (isSelected) accents.red else accents.rule,
                    thickness = if (isSelected) 2.dp else 0.6.dp
                )
            }
        }
    }
}

private fun filterCopy(filter: FestivalFilter, strings: AppStrings): Copy = when (filter) {
    FestivalFilter.ALL -> strings.copy.filterAll
    FestivalFilter.HOLIDAYS -> strings.copy.filterHolidays
    FestivalFilter.CULTURAL -> strings.copy.filterCultural
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthSectionHeader(
    month: YearMonth,
    festivalCount: Int,
    onOpenMonth: (YearMonth) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val monthYear = strings.monthYearCopy(month)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.format(strings.copy.openMonth, strings.compact(monthYear)),
                role = Role.Button,
                onClick = { onOpenMonth(month) }
            )
            .padding(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 4.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.padding(end = 8.dp)) {
                Text(
                    text = strings.text(monthYear),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = strings.headingFont
                    ),
                    color = scheme.onSurface
                )
                if (strings.mode != AppLanguageMode.ENGLISH) {
                    Text(
                        text = strings.englishMonth(month.monthValue).uppercase() + " " + month.year,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = accents.red,
                        maxLines = 1
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = strings.festivalCountLabel(festivalCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = accents.red
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right_art),
                    contentDescription = null,
                    tint = accents.red,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = accents.red, thickness = 1.4.dp)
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
    val description = strings.festivalDescription(festival)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.width(50.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = if (date.dayOfWeek.value == 7) accents.sunday else scheme.onSurface,
                maxLines = 1
            )
            Text(
                text = strings.weekdayShort(date.dayOfWeek.value),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = accents.red,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            CopyText(
                value = strings.festivalName(festival),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    fontWeight = FontWeight.Bold
                ),
                color = accents.red,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            if (description != null) {
                Text(
                    text = strings.text(description),
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (festival.isPublicHoliday) {
                Text(
                    text = strings.text(strings.copy.publicHoliday).uppercase(),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = accents.red
                )
            }
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_right_art),
            contentDescription = null,
            tint = accents.ruleStrong,
            modifier = Modifier.size(16.dp).padding(top = 2.dp)
        )
    }
    HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
}
