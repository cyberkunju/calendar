package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * The top of the wall calendar: the month in large type on the red band, with
 * arrows on both sides. Tapping the month shows all twelve.
 */
@Composable
fun MonthMasthead(
    month: YearMonth,
    days: List<DayEntity>,
    today: LocalDate,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onShowMonth: (YearMonth) -> Unit,
    onGoToToday: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    var picking by rememberSaveable { mutableStateOf(false) }

    // "മീനം – മേടം 1202": the traditional months this page spans.
    val traditional = days.takeIf { it.isNotEmpty() }?.let { list ->
        val months = list.map { strings.text(strings.traditionalMonthCopy(it)) }.distinct()
        val years = list.map { day ->
            if (strings.mode == AppLanguageMode.ENGLISH) {
                day.traditionalYear.toString()
            } else {
                day.traditionalYearLabelNative.substringAfterLast(' ')
            }
        }.distinct()
        "${months.joinToString(" – ")} ${years.joinToString("–")}"
    }
    val subtitle = listOfNotNull(
        strings.englishMonth(month.monthValue).takeIf { strings.mode != AppLanguageMode.ENGLISH },
        traditional
    ).joinToString("  ·  ")
    val showToday = today.year == CalendarCoverage.YEAR && month != YearMonth.from(today)

    Column(modifier = Modifier.fillMaxWidth().background(accents.masthead)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MastheadArrow(
                icon = R.drawable.ic_chevron_left,
                description = strings.text(strings.copy.previousMonth),
                enabled = month > CalendarCoverage.minMonth,
                onClick = onPrevious
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        onClickLabel = strings.text(strings.copy.monthPickerTitle),
                        role = Role.Button,
                        onClick = { picking = true }
                    )
                    .semantics(mergeDescendants = true) { heading() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FitText(
                        text = "${strings.monthName(month.monthValue)} ${month.year}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = strings.headingFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            letterSpacing = 0.sp
                        ),
                        color = accents.onMasthead,
                        modifier = Modifier.weight(1f, fill = false),
                        minFontSize = 15.sp
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = accents.onMasthead,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (subtitle.isNotBlank()) {
                    FitText(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 13.sp,
                            letterSpacing = 0.sp
                        ),
                        color = accents.onMasthead,
                        modifier = Modifier.fillMaxWidth(),
                        minFontSize = 9.sp
                    )
                }
            }
            MastheadArrow(
                icon = R.drawable.ic_chevron_right,
                description = strings.text(strings.copy.nextMonth),
                enabled = month < CalendarCoverage.maxMonth,
                onClick = onNext
            )
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_settings),
                    contentDescription = strings.text(strings.copy.settings),
                    tint = accents.onMasthead,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        if (showToday) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 6.dp)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accents.onMasthead)
                    .clickable(role = Role.Button, onClick = onGoToToday)
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.text(strings.copy.goToToday),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accents.masthead
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(accents.mastheadRule))
    }

    if (picking) {
        MonthPickerSheet(
            selected = month,
            onSelect = {
                picking = false
                onShowMonth(it)
            },
            onDismiss = { picking = false }
        )
    }
}

@Composable
private fun MastheadArrow(
    icon: Int,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val accents = LocalCalendarAccents.current
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = description,
            tint = if (enabled) accents.onMasthead else accents.onMasthead.copy(alpha = 0.3f),
            modifier = Modifier.size(28.dp)
        )
    }
}

/** All twelve months of the edition as large buttons. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthPickerSheet(
    selected: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val appDensity = LocalDensity.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = scheme.surface
    ) {
        KeepTextScale(appDensity) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${strings.text(strings.copy.monthPickerTitle)} · ${CalendarCoverage.YEAR}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                (1..12).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { number ->
                            val isSelected = number == selected.monthValue
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) accents.masthead else scheme.surfaceContainerHigh
                                    )
                                    .clickable(role = Role.Button) {
                                        onSelect(YearMonth.of(CalendarCoverage.YEAR, number))
                                    }
                                    .semantics {
                                        this.selected = isSelected
                                        contentDescription = strings.monthName(number)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                FitText(
                                    text = strings.monthName(number),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    ),
                                    color = if (isSelected) accents.onMasthead else scheme.onSurface,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                    minFontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
