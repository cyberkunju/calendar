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
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.CalendarViewModel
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
import java.time.LocalDate
import java.time.YearMonth

/**
 * Month calendar: compact today strip, month header with previous/next and a month/year
 * picker, the Sunday-start grid, and calm loading / error / out-of-range states.
 *
 * The whole page scrolls vertically so extra-large text can never clip an important
 * line; the grid itself never truncates the Gregorian numeral.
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
    val coverageBody: Copy? = remember(strings, datasetInfo) {
        strings.coverageCopy(datasetInfo)?.let { range ->
            Copy(
                native = "${strings.copy.coverageLabel.native}: ${range.native}",
                english = "${strings.copy.coverageLabel.english}: ${range.english}"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
    ) {
        if (showSkeleton) {
            CalendarSkeleton(modifier = Modifier.padding(top = 4.dp))
        } else {
            TodayStrip(
                todayState = todayState,
                onClick = onOpenToday,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
            MonthHeader(
                month = month,
                canGoPrevious = canGoPrevious,
                canGoNext = canGoNext,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onOpenPicker = { showMonthPicker = true },
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            if (month != todayMonth) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onGoToToday,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Today,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(strings.text(strings.copy.goToToday))
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            when {
                monthState.error != null -> ErrorCard(
                    title = strings.copy.errorCalendarTitle,
                    body = strings.copy.errorCalendarBody,
                    technicalDetail = monthState.error,
                    onRetry = onRetry,
                    modifier = Modifier.padding(16.dp)
                )
                showEmpty -> EmptyStateCard(
                    title = strings.copy.noDataForMonth,
                    body = coverageBody,
                    actionLabel = strings.copy.goToToday,
                    onAction = onGoToToday,
                    modifier = Modifier.padding(16.dp)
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
                    Spacer(Modifier.height(12.dp))
                    CalendarLegend(modifier = Modifier.padding(horizontal = 16.dp))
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
