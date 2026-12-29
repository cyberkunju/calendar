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
import com.bharatcalendar.ui.components.HolidayBadge
import com.bharatcalendar.ui.components.ListSkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Festival index: a search line, three large filter buttons and month sections.
 */
@Composable
fun FestivalsScreen(
    state: FestivalsUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FestivalFilter) -> Unit,
    onOpenFestival: (FestivalEntity) -> Unit,
    onOpenMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit,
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
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
        FilterTabs(
            selected = state.filter,
            onFilterChange = onFilterChange,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        if (!state.loading && state.error == null) {
            Text(
                text = strings.festivalCountLabel(state.visibleFestivals.size),
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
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
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FestivalFilter.entries.forEach { filter ->
            val isSelected = filter == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) accents.masthead else scheme.surfaceContainerHigh)
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onFilterChange(filter) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                FitText(
                    text = strings.text(filterCopy(filter, strings)),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.sp
                    ),
                    color = if (isSelected) accents.onMasthead else scheme.onSurface,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                    minFontSize = 10.sp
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
    val title = strings.monthName(month.monthValue)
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
            Text(
                text = title,
                modifier = Modifier.padding(end = 8.dp),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = strings.headingFont,
                    fontWeight = FontWeight.Bold
                ),
                color = scheme.onSurface
            )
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.width(56.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = accents.red,
                maxLines = 1
            )
            Text(
                text = strings.weekdayShort(date.dayOfWeek.value),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = scheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            CopyText(
                value = strings.festivalName(festival),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                ),
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodyMedium,
                secondaryColor = scheme.onSurfaceVariant
            )
            if (festival.isPublicHoliday) {
                Spacer(Modifier.height(4.dp))
                HolidayBadge()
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
