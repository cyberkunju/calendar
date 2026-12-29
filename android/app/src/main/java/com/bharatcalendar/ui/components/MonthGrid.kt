package com.bharatcalendar.ui.components

import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.model.EventOrder
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/** Sunday-start seven-column table, ruled like a printed wall calendar. */
@Composable
fun MonthGrid(
    month: YearMonth,
    days: List<DayEntity>,
    festivalsByDay: Map<Long, List<FestivalEntity>>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onSelectDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    favoriteDays: Set<Long> = emptySet(),
    events: List<UserEvent> = emptyList()
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val daysByEpoch = remember(days) { days.associateBy { it.epochDay } }
    val eventsByDay = remember(events) { events.sortedWith(EventOrder).groupBy { it.epochDay } }
    val textMeasurer = rememberTextMeasurer()
    val leadingBlanks = month.atDay(1).dayOfWeek.value % 7 // Sunday-first: Sun(7)->0
    val monthLength = month.lengthOfMonth()
    val rowCount = (leadingBlanks + monthLength + 6) / 7

    // A lunar month can begin with a tithi that spans two sunrises; only the
    // first of those days announces the month.
    val monthStarts = remember(days) {
        days.filterIndexed { index, day ->
            // Purnimanta months begin in the dark half, so their first number is not 1.
            if (index == 0) {
                day.traditionalDay == 1
            } else {
                days[index - 1].traditionalMonthIndex != day.traditionalMonthIndex
            }
        }.mapTo(HashSet()) { it.epochDay }
    }

    // Rows grow with the text size; the page scrolls when they no longer fit.
    val baseHeight = if (strings.cellsShowNakshatra) 100.dp else 78.dp
    val rowHeight = baseHeight * (0.5f + 0.5f * fontScale.coerceAtLeast(1f))

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cellWidth = (maxWidth - 6.dp) / 7
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = accents.ruleStrong)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(accents.subtle)
                    .padding(vertical = 3.dp)
            ) {
                repeat(7) { index ->
                    val weekday = strings.weekdayHeading(index)
                    val fullLabel = strings.text(weekday)
                    FitText(
                        text = if (fontScale >= 1.25f) strings.weekdayTiny(index) else fullLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (index == 0) accents.red else scheme.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { contentDescription = fullLabel },
                        minFontSize = 10.sp
                    )
                }
            }
            HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)

            for (row in 0 until rowCount) {
                Row(modifier = Modifier.fillMaxWidth().height(rowHeight)) {
                    for (column in 0 until 7) {
                        if (column > 0) {
                            Box(Modifier.width(1.dp).fillMaxHeight().background(accents.rule))
                        }
                        val dayNumber = row * 7 + column - leadingBlanks + 1
                        if (dayNumber in 1..monthLength) {
                            val date = month.atDay(dayNumber)
                            val epochDay = date.toEpochDay()
                            DayCell(
                                date = date,
                                day = daysByEpoch[epochDay],
                                festivals = festivalsByDay[epochDay].orEmpty(),
                                isToday = date == today,
                                isSelected = date == selectedDate,
                                onClick = { onSelectDay(date) },
                                textMeasurer = textMeasurer,
                                cellWidth = cellWidth,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                isFavorite = epochDay in favoriteDays,
                                startsTraditionalMonth = epochDay in monthStarts,
                                eventTitles = eventsByDay[epochDay].orEmpty().map { it.title }
                            )
                        } else {
                            Box(Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
                if (row < rowCount - 1) {
                    HorizontalDivider(color = accents.rule, thickness = 1.dp)
                }
            }
        }
    }
}
