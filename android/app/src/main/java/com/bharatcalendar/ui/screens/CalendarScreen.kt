package com.bharatcalendar.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.MonthUiState
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.CalendarLegend
import com.bharatcalendar.ui.components.CalendarSkeleton
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.MonthGrid
import com.bharatcalendar.ui.components.MonthHeader
import com.bharatcalendar.ui.components.MonthYearPickerDialog
import com.bharatcalendar.ui.components.TodayStrip
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Month page. Reads top-to-bottom like a printed sheet: today line, month masthead,
 * era/statistics line, ruled date table, legend and calculation note. No floating
 * cards and no decorative hero.
 */
@Composable
fun CalendarScreen(
    month: YearMonth,
    monthState: MonthUiState,
    today: LocalDate,
    todayState: TodayUiState,
    selectedDate: LocalDate?,
    datasetInfo: DatasetInfo?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onShowMonth: (YearMonth) -> Unit,
    onGoToToday: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    onOpenToday: () -> Unit,
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    val todayMonth = remember(today) { YearMonth.from(today) }
    val coverageStart = remember(datasetInfo) {
        datasetInfo?.coverageStart?.let(AppStrings::parseIsoDate)
    }
    val coverageEnd = remember(datasetInfo) {
        datasetInfo?.coverageEnd?.let(AppStrings::parseIsoDate)
    }
    val minMonth = coverageStart?.let { YearMonth.from(it) }
    val maxMonth = coverageEnd?.let { YearMonth.from(it) }
    val canGoPrevious = minMonth == null || month > minMonth
    val canGoNext = maxMonth == null || month < maxMonth
    val yearRange = if (coverageStart != null && coverageEnd != null) {
        coverageStart.year..coverageEnd.year
    } else {
        (month.year - 2)..(month.year + 2)
    }

    val showSkeleton = monthState.loading && monthState.days.isEmpty() && monthState.error == null
    val showEmpty = !monthState.loading && monthState.error == null && monthState.days.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        if (showSkeleton) {
            CalendarSkeleton(modifier = Modifier.padding(top = 4.dp))
        } else {
            TodayStrip(
                todayState = todayState,
                onClick = onOpenToday
            )
            MonthHeader(
                month = month,
                canGoPrevious = canGoPrevious,
                canGoNext = canGoNext,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onOpenPicker = { showMonthPicker = true },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            if (monthState.days.isNotEmpty()) {
                MonthEraAndStats(
                    monthState = monthState,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            if (month != todayMonth) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onGoToToday,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = accents.red
                        )
                        Spacer(Modifier.size(5.dp))
                        Text(
                            text = strings.text(strings.copy.goToToday),
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.red
                        )
                    }
                }
            }

            when {
                monthState.error != null -> ErrorCard(
                    title = strings.copy.errorCalendarTitle,
                    body = strings.copy.errorCalendarBody,
                    technicalDetail = monthState.error,
                    onRetry = onRetry,
                    modifier = Modifier.padding(14.dp)
                )
                showEmpty -> EmptyStateCard(
                    title = strings.copy.noDataForMonth,
                    body = null,
                    actionLabel = strings.copy.goToToday,
                    onAction = onGoToToday,
                    modifier = Modifier.padding(14.dp)
                )
                else -> {
                    MonthGrid(
                        month = month,
                        days = monthState.days,
                        festivalsByDay = monthState.festivalsByDay,
                        today = today,
                        selectedDate = selectedDate,
                        onOpenDay = onOpenDay,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    CalendarLegend(modifier = Modifier.padding(horizontal = 14.dp))
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = accents.rule,
                        thickness = 0.7.dp
                    )
                    val location = datasetInfo?.referenceLocationName
                    if (location != null) {
                        Text(
                            text = strings.format(strings.copy.sunriseSunsetReference, location),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth = month,
            yearRange = yearRange,
            onSelect = { target ->
                showMonthPicker = false
                onShowMonth(target)
            },
            onDismiss = { showMonthPicker = false }
        )
    }
}

@Composable
private fun MonthEraAndStats(
    monthState: MonthUiState,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    val days = monthState.days
    if (days.isEmpty()) return
    val yearsNative = days.map { it.traditionalYearLabelNative }.distinct()
    val monthsNative = days.map { it.traditionalMonthNative }.distinct()
    val yearsEnglish = days.map { it.traditionalYear }.distinct()
    val monthsEnglish = days.map { it.traditionalMonthEnglish }.distinct()
    val nativeYearLabel = when {
        yearsNative.isEmpty() -> ""
        yearsNative.size == 1 -> yearsNative.first()
        else -> {
            val first = yearsNative.first()
            val last = yearsNative.last()
            val lastNumber = last.substringAfterLast(' ')
            "$first – $lastNumber"
        }
    }
    val era = Copy(
        native = buildString {
            append(nativeYearLabel)
            append(" · ")
            append(monthsNative.joinToString(" – "))
        },
        english = buildString {
            append(yearsEnglish.joinToString("–"))
            append(" · ")
            append(monthsEnglish.joinToString(" – "))
        }
    )
    val festivals = monthState.festivalsByDay.values.sumOf { it.size }
    val holidays = days.count { it.isHoliday }
    val highlights = monthState.festivalsByDay.toSortedMap()
        .values
        .flatten()
        .take(4)
        .joinToString("  ·  ") { festival ->
            val date = LocalDate.ofEpochDay(festival.epochDay)
            "${date.dayOfMonth} ${strings.text(strings.festivalName(festival))}"
        }
    val counts = Copy(
        native = listOf(
            strings.festivalCountLabel(festivals),
            strings.holidayCountLabel(holidays)
        ).joinToString("  ·  "),
        english = listOf(
            strings.festivalCountLabel(festivals, english = true),
            strings.holidayCountLabel(holidays, english = true)
        ).joinToString("  ·  ")
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = strings.text(era),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.1.sp
            ),
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = strings.text(counts),
            style = MaterialTheme.typography.labelSmall,
            color = accents.red,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (highlights.isNotEmpty()) {
            Text(
                text = "${strings.text(strings.copy.monthHighlights)}  $highlights",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
