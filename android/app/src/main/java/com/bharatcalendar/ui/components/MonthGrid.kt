package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Sunday-start seven-column table, ruled like a printed month page.
 *
 * Rows are auto-height, so large text makes the page taller rather than clipping.
 * Three short lines per cell carry the at-a-glance almanac; the full panchang lives
 * on the day page.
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
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale >= 1.25f
    val daysByEpoch = days.associateBy { it.epochDay }
    // One TextMeasurer for the whole grid instead of one per cell.
    val textMeasurer = rememberTextMeasurer()
    val leadingBlanks = month.atDay(1).dayOfWeek.value % 7 // Sunday-first: Sun(7)->0
    val monthLength = month.lengthOfMonth()
    val rowCount = (leadingBlanks + monthLength + 6) / 7

    // A lunar month can begin with a tithi that spans two sunrises, so two
    // consecutive days may both carry traditionalDay == 1. The month-start
    // banner must show the first day of each traditional month only.
    val traditionalMonthStarts = days.filterIndexed { index, day ->
        day.traditionalDay == 1 &&
            (index == 0 || days[index - 1].traditionalMonthIndex != day.traditionalMonthIndex)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(width = 0.8.dp, color = accents.ruleStrong)
    ) {
        if (traditionalMonthStarts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                traditionalMonthStarts.forEach { day ->
                    val date = LocalDate.ofEpochDay(day.epochDay)
                    val start = strings.traditionalDateCopy(day)
                    val monthDay = strings.monthDayCopy(date)
                    if (start != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = accents.rule,
                                thickness = 0.6.dp
                            )
                            Text(
                                text = strings.text(
                                    Copy(
                                        native = "${start.native} · ${monthDay.native}",
                                        english = "${start.english} · ${monthDay.english}"
                                    )
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.2.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = accents.red,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = accents.rule,
                                thickness = 0.6.dp
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(scheme.surfaceContainerLow)
                .padding(vertical = 5.dp)
        ) {
            repeat(7) { index ->
                val weekday = strings.weekdayHeading(index)
                val fullLabel = strings.text(weekday)
                val label = if (largeText) strings.weekdayTiny(index) else fullLabel
                Text(
                    text = label,
                    modifier = Modifier
                        .weight(1f)
                        .semantics { contentDescription = fullLabel },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = if (index == 0) accents.sunday else scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)

        for (row in 0 until rowCount) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                for (column in 0 until 7) {
                    if (column > 0) {
                        Box(
                            modifier = Modifier
                                .width(0.6.dp)
                                .fillMaxHeight()
                                .background(accents.rule)
                        )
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
                            onClick = { onOpenDay(date) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            textMeasurer = textMeasurer
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(scheme.surface)
                        )
                    }
                }
            }
            if (row < rowCount - 1) {
                HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
            }
        }
    }
}

/** Explains the print marks in words; colour is never the only carrier of meaning. */
@Composable
fun CalendarLegend(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LegendRow(
            swatch = { Box(Modifier.size(7.dp).background(accents.red)) },
            text = strings.copy.legendFestival
        )
        LegendRow(
            swatch = { Box(Modifier.size(11.dp).border(1.5.dp, accents.red)) },
            text = strings.copy.legendToday
        )
        LegendRow(
            swatch = { Box(Modifier.size(11.dp).background(accents.holidayWash)) },
            text = strings.copy.publicHoliday
        )
    }
}

private fun String.takeGraphemes(max: Int): String {
    val iterator = java.text.BreakIterator.getCharacterInstance(java.util.Locale.ROOT)
    iterator.setText(this)
    var end = iterator.next()
    var count = 1
    while (end != java.text.BreakIterator.DONE && count < max) {
        end = iterator.next()
        count++
    }
    return if (end == java.text.BreakIterator.DONE) this else substring(0, end)
}

@Composable
private fun LegendRow(
    swatch: @Composable () -> Unit,
    text: Copy
) {
    val strings = LocalAppStrings.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        swatch()
        Spacer(Modifier.width(8.dp))
        CopyText(
            value = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            secondaryStyle = MaterialTheme.typography.labelSmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
