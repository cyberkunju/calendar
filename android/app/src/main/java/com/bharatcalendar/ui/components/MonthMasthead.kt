package com.bharatcalendar.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
 * The top of the wall calendar: the month in large type, with arrows on both
 * sides. Tapping the month shows all twelve.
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
    val showToday = today.year == CalendarCoverage.YEAR && month != YearMonth.from(today)

    Column(modifier = Modifier.fillMaxWidth().background(accents.masthead)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MastheadButton(
                icon = R.drawable.ic_chevron_left,
                description = strings.text(strings.copy.previousMonth),
                enabled = month > CalendarCoverage.minMonth,
                onClick = onPrevious
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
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
                            fontFamily = strings.headingFont
                        ),
                        color = accents.onMasthead,
                        modifier = Modifier.weight(1f, fill = false),
                        minFontSize = 15.sp
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_down),
                        contentDescription = null,
                        tint = accents.onMasthead,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (traditional != null) {
                    FitText(
                        text = traditional,
                        style = MaterialTheme.typography.labelMedium,
                        color = accents.onMasthead,
                        modifier = Modifier.fillMaxWidth(),
                        minFontSize = 9.sp
                    )
                }
            }
            MastheadButton(
                icon = R.drawable.ic_chevron_right,
                description = strings.text(strings.copy.nextMonth),
                enabled = month < CalendarCoverage.maxMonth,
                onClick = onNext
            )
            MastheadButton(
                icon = R.drawable.ic_settings,
                description = strings.text(strings.copy.settings),
                enabled = true,
                onClick = onOpenSettings
            )
        }
        if (showToday) {
            QuietButton(
                text = strings.text(strings.copy.goToToday),
                onClick = onGoToToday,
                color = accents.onMasthead,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 8.dp)
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(accents.mastheadRule))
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
private fun MastheadButton(
    @DrawableRes icon: Int,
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
            modifier = Modifier.size(26.dp)
        )
    }
}

/** All twelve months of the edition. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthPickerSheet(
    selected: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val appDensity = LocalDensity.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = scheme.surfaceContainerLow
    ) {
        KeepTextScale(appDensity) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)
            ) {
                Text(
                    text = "${strings.text(strings.copy.monthPickerTitle)} ${CalendarCoverage.YEAR}",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                    color = scheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                PickerGrid(
                    options = (1..12).toList(),
                    selected = selected.monthValue,
                    onSelect = { onSelect(YearMonth.of(CalendarCoverage.YEAR, it)) },
                    cellHeight = 56.dp
                ) { number, color ->
                    FitText(
                        text = strings.monthName(number),
                        style = MaterialTheme.typography.labelLarge,
                        color = color,
                        modifier = Modifier.fillMaxWidth(),
                        minFontSize = 10.sp
                    )
                }
            }
        }
    }
}
