package com.bharatcalendar.ui.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.DayEntity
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
import com.bharatcalendar.ui.components.PrintValueRow
import com.bharatcalendar.ui.components.QuietButton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Month page, laid out like the calendar on a kitchen wall: the table, the chosen
 * day read out underneath, then the month's special days. The month name and
 * arrows live in the masthead above.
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
    favoriteDays: Set<Long> = emptySet()
) {
    val strings = LocalAppStrings.current

    // Today is picked on its own month; every other month starts on the 1st.
    var picked by rememberSaveable(month.toString()) { mutableStateOf<Long?>(null) }
    val chosen = picked?.let(LocalDate::ofEpochDay)
        ?: selectedDate?.takeIf { YearMonth.from(it) == month }
        ?: today.takeIf { YearMonth.from(it) == month }
        ?: month.atDay(1)

    val days = monthState.days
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
                        selectedDate = chosen,
                        onSelectDay = { date ->
                            // A second tap on the chosen day opens its full page.
                            if (date == chosen) onOpenDay(date) else picked = date.toEpochDay()
                        },
                        favoriteDays = favoriteDays,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
                MoonLegend(Modifier.padding(horizontal = 16.dp))

                ChosenDay(
                    date = chosen,
                    day = days.firstOrNull { it.epochDay == chosen.toEpochDay() },
                    festivals = monthState.festivalsByDay[chosen.toEpochDay()].orEmpty(),
                    isToday = chosen == today,
                    onOpen = { onOpenDay(chosen) },
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 12.dp)
                )

                MonthHighlights(
                    festivals = monthState.festivalsByDay.toSortedMap().values.flatten(),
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

/** What the two corner marks in the table mean. */
@Composable
private fun MoonLegend(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        val style = MaterialTheme.typography.labelMedium
        Box(Modifier.size(9.dp).border(1.4.dp, scheme.onSurface, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(strings.text(strings.copy.purnima), style = style, color = scheme.onSurfaceVariant)
        Spacer(Modifier.width(16.dp))
        Box(Modifier.size(9.dp).background(scheme.onSurface, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(strings.text(strings.copy.amavasya), style = style, color = scheme.onSurfaceVariant)
    }
}

/** The chosen day read out under the table, with the facts people look up most. */
@Composable
private fun ChosenDay(
    date: LocalDate,
    day: DayEntity?,
    festivals: List<FestivalEntity>,
    isToday: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    // Beside the date there is no room for the button at large text sizes.
    val stacked = LocalDensity.current.fontScale >= 1.15f
    val isRed = day?.isHoliday == true || date.dayOfWeek.value == 7
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onOpen
            )
    ) {
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayMedium,
                color = if (isRed) accents.red else scheme.onSurface
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                val weekday = strings.text(strings.weekdayCopy(date))
                Text(
                    text = if (isToday) "${strings.text(strings.copy.navToday)}, $weekday" else weekday,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
                strings.traditionalDateCopy(day)?.let {
                    Text(
                        text = strings.text(it),
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                        color = scheme.onSurface
                    )
                }
            }
            if (!stacked) QuietButton(strings.text(strings.copy.fullDetails), onOpen, chevron = true)
        }
        festivals.forEach { festival ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.text(strings.festivalName(festival)),
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    style = MaterialTheme.typography.titleMedium,
                    color = accents.red
                )
                if (festival.isPublicHoliday) HolidayLabel()
            }
        }
        if (day != null) {
            HorizontalDivider(color = accents.rule, thickness = 1.dp)
            PrintValueRow(strings.copy.nakshatra, strings.nakshatraCopy(day)?.let(strings::text))
            PrintValueRow(strings.copy.tithi, strings.panchangCopy(day)?.tithi?.let(strings::text))
            PrintValueRow(strings.copy.sunrise, AppStrings.sunTime(day.sunrise))
            PrintValueRow(strings.copy.sunset, AppStrings.sunTime(day.sunset))
        }
        if (stacked) {
            QuietButton(
                text = strings.text(strings.copy.fullDetails),
                onClick = onOpen,
                chevron = true,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
            )
        }
    }
}

/** The list printed under a wall calendar: every special day of the month. */
@Composable
private fun MonthHighlights(
    festivals: List<FestivalEntity>,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        PrintSectionTitle(strings.copy.thisMonth)
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        if (festivals.isEmpty()) {
            Text(
                text = strings.text(strings.copy.noSpecialDays),
                modifier = Modifier.padding(vertical = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
        }
        festivals.forEach { festival ->
            val date = LocalDate.ofEpochDay(festival.epochDay)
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
                        color = if (festival.isPublicHoliday || date.dayOfWeek.value == 7) {
                            accents.red
                        } else {
                            scheme.onSurface
                        }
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
                        text = strings.text(strings.festivalName(festival)),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    if (festival.isPublicHoliday) HolidayLabel()
                }
            }
            HorizontalDivider(color = accents.rule, thickness = 1.dp)
        }
    }
}
