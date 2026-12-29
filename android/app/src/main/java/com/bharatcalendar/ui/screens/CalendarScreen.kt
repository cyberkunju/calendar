package com.bharatcalendar.ui.screens

import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.components.EventMark
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.model.EventOrder
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.MonthUiState
import com.bharatcalendar.ui.components.CalendarSkeleton
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.HolidayLabel
import com.bharatcalendar.ui.components.MonthGrid
import com.bharatcalendar.ui.components.PrintSectionTitle
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Month page, laid out like the calendar on a kitchen wall: the table, then the
 * month's special days. Each box carries what people check daily; tapping it
 * opens the rest. The month name and arrows live in the masthead above.
 */
@Composable
fun CalendarScreen(
    month: YearMonth,
    monthState: MonthUiState,
    today: LocalDate,
    selectedDate: LocalDate?,
    datasetInfo: DatasetInfo?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onShowMonth: (YearMonth) -> Unit,
    onGoToToday: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    onRetry: () -> Unit,
    favoriteDays: Set<Long> = emptySet(),
    events: List<UserEvent> = emptyList()
) {
    val strings = LocalAppStrings.current

    val days = monthState.days
    val monthEvents = events
        .filter { YearMonth.from(LocalDate.ofEpochDay(it.epochDay)) == month }
        .sortedWith(EventOrder)
    val pageScroll = remember(month) { ScrollState(0) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(pageScroll)) {
        when {
            monthState.loading && days.isEmpty() && monthState.error == null -> CalendarSkeleton()

            monthState.error != null -> ErrorCard(
                title = strings.copy.errorCalendarTitle,
                body = strings.copy.errorCalendarBody,
                onRetry = onRetry,
                modifier = Modifier.padding(16.dp)
            )

            days.isEmpty() -> EmptyStateCard(
                title = strings.copy.noDataForMonth,
                body = null,
                actionLabel = strings.copy.goToToday,
                onAction = onGoToToday,
                modifier = Modifier.padding(16.dp)
            )

            else -> {
                SwipeArea(month, onPreviousMonth, onNextMonth) {
                    MonthGrid(
                        month = month,
                        days = days,
                        festivalsByDay = monthState.festivalsByDay,
                        today = today,
                        selectedDate = selectedDate,
                        onSelectDay = onOpenDay,
                        favoriteDays = favoriteDays,
                        events = monthEvents,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
                MarkLegend(showMoons = days.any { it.tithiIndex != null }, showEvents = monthEvents.isNotEmpty(), modifier = Modifier.padding(horizontal = 16.dp))

                MonthHighlights(
                    festivals = monthState.festivalsByDay.toSortedMap().values.flatten(),
                    events = monthEvents,
                    onOpenDay = onOpenDay,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp)
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SwipeArea(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    content: @Composable () -> Unit
) {
    val threshold = with(LocalDensity.current) { 56.dp.toPx() }
    var dragTotal by remember(month) { mutableFloatStateOf(0f) }
    Box(
        modifier = Modifier.pointerInput(month) {
            detectHorizontalDragGestures(
                onDragStart = { dragTotal = 0f },
                onHorizontalDrag = { change, amount ->
                    dragTotal += amount
                    change.consume()
                },
                onDragEnd = {
                    if (dragTotal <= -threshold && month < CalendarCoverage.maxMonth) onNext()
                    else if (dragTotal >= threshold && month > CalendarCoverage.minMonth) onPrevious()
                    dragTotal = 0f
                },
                onDragCancel = { dragTotal = 0f }
            )
        }
    ) { content() }
}

/** What the marks in the table mean. Wraps when the words are long. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarkLegend(showMoons: Boolean, showEvents: Boolean, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        if (showMoons) {
            LegendItem(strings.text(strings.copy.purnima)) {
                Box(Modifier.size(9.dp).border(1.4.dp, scheme.onSurface, CircleShape))
            }
            LegendItem(strings.text(strings.copy.amavasya)) {
                Box(Modifier.size(9.dp).background(scheme.onSurface, CircleShape))
            }
        }
        if (showEvents) LegendItem(strings.text(strings.copy.myEvent)) { EventMark() }
    }
}

@Composable
private fun LegendItem(label: String, mark: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        mark()
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * The list printed under a wall calendar: every special day of the month, with
 * the user's own events among them in date order.
 */
@Composable
private fun MonthHighlights(
    festivals: List<FestivalEntity>,
    events: List<UserEvent>,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val entries: List<Pair<FestivalEntity?, UserEvent?>> =
        (festivals.map { it to null } + events.map { null to it })
            .sortedBy { (festival, event) -> festival?.epochDay ?: event!!.epochDay }
    Column(modifier = modifier.fillMaxWidth()) {
        PrintSectionTitle(strings.copy.thisMonth)
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        if (entries.isEmpty()) {
            Text(
                text = strings.text(strings.copy.noSpecialDays),
                modifier = Modifier.padding(vertical = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
        }
        entries.forEach { (festival, event) ->
            val date = LocalDate.ofEpochDay(festival?.epochDay ?: event!!.epochDay)
            val isRed = festival?.isPublicHoliday == true || date.dayOfWeek.value == 7
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable(
                        onClickLabel = strings.text(strings.copy.openDayDetails),
                        role = Role.Button,
                        onClick = { onOpenDay(date) }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.width(48.dp * LocalDensity.current.fontScale.coerceAtLeast(1f))
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.displaySmall,
                        color = if (isRed) accents.red else scheme.onSurface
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
                    Text(
                        text = event?.title ?: strings.text(strings.festivalName(festival!!)),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    if (festival?.isPublicHoliday == true) HolidayLabel()
                    if (event != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            EventMark()
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.inOrder(event.minuteOfDay?.let(AppStrings::clockTime))
                                    ?: strings.text(strings.copy.myEvent),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = accents.rule, thickness = 1.dp)
        }
    }
}
