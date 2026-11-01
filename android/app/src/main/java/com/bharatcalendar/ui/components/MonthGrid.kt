package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Sunday-start 7-column month grid.
 *
 * Rows are auto-height: every cell keeps only three short lines, so all cells in a row
 * are equal height naturally and extra-large text simply makes the page taller (the
 * calendar screen scrolls) instead of clipping.
 */
@Composable
fun MonthGrid(
    month: YearMonth,
    days: List<DayEntity>,
    festivalsByDay: Map<Long, List<FestivalEntity>>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val daysByEpoch = days.associateBy { it.epochDay }
    val leadingBlanks = month.atDay(1).dayOfWeek.value % 7 // Sunday-first: Sun(7)->0, Mon(1)->1
    val monthLength = month.lengthOfMonth()
    val rowCount = (leadingBlanks + monthLength + 6) / 7

    val traditionalMonthStarts = days.filter { it.traditionalDay == 1 }

    Column(modifier = modifier.fillMaxWidth()) {
        if (traditionalMonthStarts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                traditionalMonthStarts.forEach { day ->
                    val date = LocalDate.ofEpochDay(day.epochDay)
                    val start = strings.traditionalDateCopy(day)
                    val monthDay = strings.monthDayCopy(date)
                    if (start != null) {
                        Text(
                            text = strings.text(
                                Copy(
                                    native = "${start.native} · ${monthDay.native}",
                                    english = "${start.english} · ${monthDay.english}"
                                )
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
            repeat(7) { index ->
                val weekday = strings.weekdayHeading(index)
                Text(
                    text = strings.text(weekday),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == 0) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        for (row in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (column in 0 until 7) {
                    val dayNumber = row * 7 + column - leadingBlanks + 1
                    if (dayNumber in 1..monthLength) {
                        val date = month.atDay(dayNumber)
                        val epochDay = date.toEpochDay()
                        val day = daysByEpoch[epochDay]
                        val festivals = festivalsByDay[epochDay].orEmpty()
                        DayCell(
                            date = date,
                            day = day,
                            festivals = festivals,
                            isToday = date == today,
                            isSelected = date == selectedDate,
                            onClick = { onOpenDay(date) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}

/** Explains the dot and the today ring in words, so the grid never relies on colour alone. */
@Composable
fun CalendarLegend(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accents.festivalDot)
            )
            Spacer(Modifier.size(8.dp))
            CopyText(
                value = strings.copy.legendFestival,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
            Spacer(Modifier.size(8.dp))
            CopyText(
                value = strings.copy.legendToday,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
