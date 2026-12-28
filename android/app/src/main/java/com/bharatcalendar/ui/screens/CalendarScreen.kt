package com.bharatcalendar.ui.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.MonthUiState
import com.bharatcalendar.ui.components.CalendarSkeleton
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.MonthGrid
import com.bharatcalendar.ui.components.MonthHeader
import com.bharatcalendar.ui.components.MonthInfoSheet
import com.bharatcalendar.ui.components.MonthLegendRow
import com.bharatcalendar.ui.components.MonthYearPickerDialog
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * Month page — a single, non-scrolling calendar sheet on normal phones (with a
 * vertical scroll fallback on very short / split-screen viewports).
 *
 * Everything needed at a glance fits the viewport: month masthead, era and counts,
 * key-date chips (every observance in the month), the ruled month table and a
 * compact legend. Swipe left/right on the table to change month; tap the month
 * title to jump.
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
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var showInfo by rememberSaveable { mutableStateOf(false) }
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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    // Landscape, split screen, small phones and very large text: the whole page
    // scrolls with full-height rows instead of squeezing the month into slivers.
    val fontScale = LocalDensity.current.fontScale
    val scrolls = maxHeight < 500.dp * (fontScale * 0.85f).coerceAtLeast(1f)
    val pageScroll = remember(month) { ScrollState(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (scrolls) Modifier.verticalScroll(pageScroll) else Modifier)
    ) {
        if (showSkeleton) {
            CalendarSkeleton(modifier = Modifier.padding(top = 4.dp))
        } else {
            MonthHeader(
                month = month,
                canGoPrevious = canGoPrevious,
                canGoNext = canGoNext,
                showToday = month != todayMonth,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onOpenPicker = { showMonthPicker = true },
                onGoToToday = onGoToToday,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            if (monthState.days.isNotEmpty()) {
                MonthMetaLine(
                    monthState = monthState,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 3.dp)
                )
                KeyDateChips(
                    month = monthState.month,
                    monthState = monthState,
                    onOpenDay = onOpenDay,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                )
            }

            when {
                monthState.error != null -> ErrorCard(
                    title = strings.copy.errorCalendarTitle,
                    body = strings.copy.errorCalendarBody,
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
                    SwipeableMonthTable(
                        month = month,
                        monthState = monthState,
                        today = today,
                        selectedDate = selectedDate,
                        canGoPrevious = canGoPrevious,
                        canGoNext = canGoNext,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onOpenDay = onOpenDay,
                        favoriteDays = favoriteDays,
                        fillHeight = !scrolls,
                        modifier = Modifier
                            .then(if (scrolls) Modifier else Modifier.weight(1f))
                            .padding(horizontal = 6.dp)
                    )
                }
            }

            MonthLegendRow(
                onInfo = { showInfo = true },
                modifier = Modifier.padding(horizontal = 10.dp),
                showFavourite = monthState.days.any { it.epochDay in favoriteDays }
            )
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

    if (showInfo) {
        MonthInfoSheet(
            month = month,
            monthState = monthState,
            datasetInfo = datasetInfo,
            onDismiss = { showInfo = false }
        )
    }
}

/**
 * The month table fills the remaining height and accepts horizontal swipes.
 * A swipe is only a month change when it passes a small threshold; taps on a day
 * cell are untouched.
 */
@Composable
private fun SwipeableMonthTable(
    month: YearMonth,
    monthState: MonthUiState,
    today: LocalDate,
    selectedDate: LocalDate?,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
    favoriteDays: Set<Long>,
    fillHeight: Boolean,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val threshold = with(density) { 56.dp.toPx() }
    var dragTotal by remember(month) { mutableFloatStateOf(0f) }
    Box(
        modifier = modifier.pointerInput(month, canGoPrevious, canGoNext) {
            detectHorizontalDragGestures(
                onDragStart = { dragTotal = 0f },
                onHorizontalDrag = { change, dragAmount ->
                    dragTotal += dragAmount
                    change.consume()
                },
                onDragEnd = {
                    if (dragTotal <= -threshold && canGoNext) onNextMonth()
                    else if (dragTotal >= threshold && canGoPrevious) onPreviousMonth()
                    dragTotal = 0f
                },
                onDragCancel = { dragTotal = 0f }
            )
        }
    ) {
        MonthGrid(
            month = month,
            days = monthState.days,
            festivalsByDay = monthState.festivalsByDay,
            today = today,
            selectedDate = selectedDate,
            onOpenDay = onOpenDay,
            fillHeight = fillHeight,
            favoriteDays = favoriteDays,
            modifier = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
        )
    }
}

/**
 * One compact line: era on the left, festival/holiday counts on the right.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthMetaLine(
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
            "$first – ${last.substringAfterLast(' ')}"
        }
    }
    // Keep the English era readable: a bare "2083" does not say which calendar.
    val eraMark = if (strings.copy.regionId == "gujarati") "VS" else "ME"
    val era = Copy(
        native = buildString {
            append(nativeYearLabel)
            append(" · ")
            append(monthsNative.joinToString(" – "))
        },
        english = buildString {
            append(eraMark)
            append(' ')
            append(yearsEnglish.joinToString("–"))
            append(" · ")
            append(monthsEnglish.joinToString(" – "))
        }
    )
    val festivals = monthState.festivalsByDay.values.sumOf { it.size }
    val holidays = days.count { it.isHoliday }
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
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = strings.text(era),
            modifier = Modifier.padding(end = 8.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.sp
            ),
            color = scheme.onSurfaceVariant
        )
        Text(
            text = strings.text(counts),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.sp
            ),
            color = accents.red
        )
    }
}

/**
 * Every observance of the month as horizontally scrollable tappable chips.
 * Tapping a chip opens that day.
 */
@Composable
private fun KeyDateChips(
    month: YearMonth,
    monthState: MonthUiState,
    onOpenDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    val highlights = remember(monthState.festivalsByDay) {
        monthState.festivalsByDay.toSortedMap().values.flatten()
    }
    if (highlights.isEmpty()) {
        Text(
            text = strings.text(strings.copy.noSpecialDays),
            modifier = modifier.fillMaxWidth().padding(vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1
        )
        return
    }
    val chipScroll = remember(month) { ScrollState(0) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(chipScroll),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        highlights.forEach { festival ->
            val date = LocalDate.ofEpochDay(festival.epochDay)
            val name = strings.text(strings.festivalName(festival))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accents.holidayWash)
                    .clickable(
                        onClickLabel = strings.text(strings.copy.openDayDetails),
                        role = Role.Button,
                        onClick = { onOpenDay(date) }
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${date.dayOfMonth} $name"
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accents.red,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = accents.red,
                    maxLines = 1
                )
            }
        }
    }
}
