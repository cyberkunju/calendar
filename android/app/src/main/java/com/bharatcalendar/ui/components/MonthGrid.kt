package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Sunday-start seven-column table, ruled like a printed month page.
 *
 * With [fillHeight] the rows share the available height equally, so the whole month
 * fits one screen without scrolling. Without it rows are auto-height (used by
 * previews/tests). Three short lines per cell carry the at-a-glance almanac; the
 * full panchang lives on the day page.
 */
@Composable
fun MonthGrid(
    month: YearMonth,
    days: List<DayEntity>,
    festivalsByDay: Map<Long, List<FestivalEntity>>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    fillHeight: Boolean = false,
    favoriteDays: Set<Long> = emptySet()
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    val largeText = LocalDensity.current.fontScale >= 1.25f
    val daysByEpoch = remember(days) { days.associateBy { it.epochDay } }
    // One TextMeasurer for the whole grid instead of one per cell.
    val textMeasurer = rememberTextMeasurer()
    val leadingBlanks = month.atDay(1).dayOfWeek.value % 7 // Sunday-first: Sun(7)->0
    val monthLength = month.lengthOfMonth()
    val rowCount = (leadingBlanks + monthLength + 6) / 7

    // A lunar month can begin with a tithi that spans two sunrises, so two
    // consecutive days may both carry traditionalDay == 1. The month-start
    // banner must show the first day of each traditional month only.
    val traditionalMonthStarts = remember(days) {
        days.filterIndexed { index, day ->
            day.traditionalDay == 1 &&
                (index == 0 || days[index - 1].traditionalMonthIndex != day.traditionalMonthIndex)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
    ) {
    // Rows share the remaining height when the screen has room. Short screens use
    // fixed, taller rows inside the screen's own scroll (see CalendarScreen).
    val fontScale = LocalDensity.current.fontScale
    val rowHeight: Dp = if (fillHeight) {
        ((maxHeight - 46.dp) / rowCount).coerceAtLeast(48.dp)
    } else {
        96.dp * (0.65f + 0.35f * fontScale.coerceAtLeast(1f))
    }
    // 0.8 dp border each side and six 0.6 dp column rules.
    val cellWidth: Dp = (maxWidth - 5.2.dp) / 7
    Column(
        modifier = Modifier
            .then(if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .border(width = 0.8.dp, color = accents.ruleStrong)
    ) {
        if (traditionalMonthStarts.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.surfaceContainerLow)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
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
                                    letterSpacing = 0.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                ),
                                color = accents.red,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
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
                .padding(vertical = 3.dp)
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
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp,
                        fontSize = 11.5.sp,
                        lineHeight = 14.sp
                    ),
                    color = if (index == 0) accents.sunday else scheme.onSurface,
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
                    .then(
                        if (fillHeight) Modifier.weight(1f) else Modifier.height(rowHeight)
                    )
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
                            textMeasurer = textMeasurer,
                            rowHeight = rowHeight,
                            cellWidth = cellWidth,
                            isFavorite = epochDay in favoriteDays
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
}

/**
 * Compact legend under the table plus the info button that opens the "About this
 * month" sheet. Entries wrap onto a second line rather than being cut off. Colour
 * is never the only carrier of meaning.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthLegendRow(
    onInfo: () -> Unit,
    modifier: Modifier = Modifier,
    showFavourite: Boolean = false
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    // At large text the full legend labels are long; use the short forms (the
    // info sheet still spells out the full wording).
    val compactLegend = LocalDensity.current.fontScale >= 1.25f
    val festivalLabel = if (compactLegend) strings.copy.legendFestivalShort else strings.copy.legendFestival
    val todayLabel = if (compactLegend) strings.copy.legendTodayShort else strings.copy.legendToday
    val holidayLabel = if (compactLegend) strings.copy.legendHolidayShort else strings.copy.publicHoliday
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FlowRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            LegendEntry(strings.text(festivalLabel)) {
                Box(Modifier.size(7.dp).background(accents.red, CircleShape))
            }
            LegendEntry(strings.text(todayLabel)) {
                Box(Modifier.size(10.dp).border(1.5.dp, accents.red))
            }
            LegendEntry(strings.text(holidayLabel)) {
                Box(Modifier.size(10.dp).background(accents.holidayWash).border(0.6.dp, accents.rule))
            }
            if (showFavourite) {
                LegendEntry(strings.text(strings.copy.legendFavourite)) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_star_filled_art),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        IconButton(
            onClick = onInfo,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_info_art),
                contentDescription = strings.text(strings.copy.monthInfoTitle),
                tint = accents.red,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun LegendEntry(label: String, swatch: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        swatch()
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
