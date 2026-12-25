package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.YearMonth

/**
 * Compact today line at the top of the month page. Flat paper and a red rule, not a
 * floating card: it reads like the "today" box in a printed calendar.
 */
@Composable
fun TodayStrip(
    todayState: TodayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val day = todayState.day
    val traditional = strings.traditionalDateCopy(day)
    val firstFestival = todayState.festivals.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.viewToday),
                role = Role.Button,
                onClick = onClick
            )
            .background(scheme.surface)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = strings.text(strings.copy.navToday).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    letterSpacing = 1.1.sp
                ),
                color = accents.red,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            if (firstFestival != null) {
                Text(
                    text = strings.text(strings.festivalName(firstFestival)),
                    style = MaterialTheme.typography.labelMedium,
                    color = accents.red,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(4.dp))
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = accents.red,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(3.dp))
        if (todayState.loading) {
            SkeletonLine(widthFraction = 0.72f, height = 18.dp)
        } else {
            CopyText(
                value = strings.gregorianDateCopy(todayState.date),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            if (traditional != null) {
                CopyText(
                    value = traditional,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.labelSmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
    }
}

/**
 * Large day hero for the Today page. Vermilion numeral, month and weekday, with the
 * traditional date on a ruled strip underneath.
 */
@Composable
fun TodayHero(
    todayState: TodayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val date = todayState.date
    val day = todayState.day
    val traditional = strings.traditionalDateCopy(day)
    val monthYear = strings.monthYearCopy(YearMonth.from(date))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.dayDetails),
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = accents.red,
                maxLines = 1
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f).padding(bottom = 6.dp)) {
                Text(
                    text = strings.text(monthYear),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = com.bharatcalendar.ui.theme.NativeSerif
                    ),
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = strings.englishMonth(date.monthValue).uppercase() + " " + date.year,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                    color = accents.red,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                CopyText(
                    value = strings.weekdayCopy(date),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        Spacer(Modifier.height(8.dp))
        if (traditional != null) {
            CopyText(
                value = strings.copy.traditionalDate,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = accents.red,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = accents.red
            )
            CopyText(
                value = traditional,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    fontWeight = FontWeight.Bold
                ),
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodyMedium,
                secondaryColor = scheme.onSurfaceVariant
            )
        } else {
            Text(
                text = strings.text(strings.copy.unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
        if (todayState.festivals.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            HolidayAwareFestivalHint(todayState)
        }
        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = accents.rule, thickness = 0.7.dp)
    }
}

@Composable
private fun HolidayAwareFestivalHint(todayState: TodayUiState) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val first = todayState.festivals.first()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(20.dp)
                .background(accents.red)
        )
        Spacer(Modifier.width(8.dp))
        CopyText(
            value = strings.festivalName(first),
            style = MaterialTheme.typography.titleSmall,
            color = accents.red,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = accents.red
        )
        if (first.isPublicHoliday) {
            Spacer(Modifier.width(8.dp))
            HolidayBadge()
        }
    }
}

/** Textual holiday marker, set like a small-caps note in print. */
@Composable
fun HolidayBadge(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Text(
        text = strings.text(strings.copy.publicHoliday).uppercase(),
        modifier = modifier
            .background(accents.masthead)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            letterSpacing = 0.6.sp
        ),
        color = accents.onMasthead,
        maxLines = 1
    )
}

/**
 * Newspaper-style month masthead: native month/year in display type, the English
 * month as a tracked eyebrow, and square arrows. A strong red rule closes it.
 */
@Composable
fun MonthHeader(
    month: YearMonth,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonthArrow(
                previous = true,
                enabled = canGoPrevious,
                description = strings.text(strings.copy.previousMonth),
                onClick = onPrevious
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp)
                    .clickable(
                        onClickLabel = strings.text(strings.copy.chooseMonthYear),
                        role = Role.Button,
                        onClick = onOpenPicker
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${strings.monthName(month.monthValue)} ${month.year}",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = com.bharatcalendar.ui.theme.NativeSerif
                    ),
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // The small-caps English line is the bilingual counterpart of a
                // native month title; in English mode it would just repeat the title.
                if (strings.mode != com.bharatcalendar.model.AppLanguageMode.ENGLISH) {
                    Text(
                        text = strings.englishMonth(month.monthValue).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                        color = accents.red,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
            MonthArrow(
                previous = false,
                enabled = canGoNext,
                description = strings.text(strings.copy.nextMonth),
                onClick = onNext
            )
        }
        HorizontalDivider(color = accents.red, thickness = 2.dp)
    }
}

@Composable
private fun MonthArrow(
    previous: Boolean,
    enabled: Boolean,
    description: String,
    onClick: () -> Unit
) {
    val accents = LocalCalendarAccents.current
    val scheme = MaterialTheme.colorScheme
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = if (previous) {
                Icons.AutoMirrored.Outlined.KeyboardArrowLeft
            } else {
                Icons.AutoMirrored.Outlined.KeyboardArrowRight
            },
            contentDescription = description,
            tint = if (enabled) accents.red else scheme.onSurfaceVariant.copy(alpha = 0.38f),
            modifier = Modifier.size(28.dp)
        )
    }
}
