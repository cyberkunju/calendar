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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.TodayUiState

/**
 * Compact "today" strip at the top of the calendar screen: civil date plus traditional
 * date (and the first festival if there is one). Tapping it switches to the Today
 * screen; it also shows why a screen reader could care, via the merged text.
 */
@Composable
fun TodayStrip(
    todayState: TodayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val day = todayState.day
    val traditional = strings.traditionalDateCopy(day)
    val firstFestival = todayState.festivals.firstOrNull()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(
                onClickLabel = strings.text(strings.copy.viewToday),
                role = Role.Button,
                onClick = onClick
            ),
        shape = MaterialTheme.shapes.large,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CopyText(
                    value = strings.copy.navToday,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onPrimaryContainer,
                    secondaryStyle = MaterialTheme.typography.labelSmall,
                    secondaryColor = scheme.onPrimaryContainer
                )
                if (todayState.loading) {
                    SkeletonLine(widthFraction = 0.7f, height = 16.dp)
                } else {
                    CopyText(
                        value = strings.gregorianDateCopy(todayState.date),
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onPrimaryContainer,
                        secondaryStyle = MaterialTheme.typography.bodySmall,
                        secondaryColor = scheme.onPrimaryContainer
                    )
                    if (traditional != null) {
                        CopyText(
                            value = traditional,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onPrimaryContainer,
                            secondaryStyle = MaterialTheme.typography.labelSmall,
                            secondaryColor = scheme.onPrimaryContainer
                        )
                    }
                    if (firstFestival != null) {
                        Row(
                            modifier = Modifier.padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(scheme.onPrimaryContainer)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.text(strings.festivalName(firstFestival)),
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onPrimaryContainer
            )
        }
    }
}

/**
 * Large Gregorian day with month/year and weekday, used at the top of the Today screen.
 * Uses the serif display face for the numeral, like a printed calendar page.
 */
@Composable
fun TodayHero(
    todayState: TodayUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val date = todayState.date
    val day = todayState.day
    val traditional = strings.traditionalDateCopy(day)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(
                onClickLabel = strings.text(strings.copy.dayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = scheme.primary,
                maxLines = 1
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.text(strings.monthYearCopy(java.time.YearMonth.from(date))),
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onBackground,
                    maxLines = 2
                )
                CopyText(
                    value = strings.weekdayCopy(date),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
        }
        if (traditional != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer
            ) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    CopyText(
                        value = strings.copy.traditionalDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSecondaryContainer,
                        secondaryStyle = MaterialTheme.typography.labelSmall,
                        secondaryColor = scheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(2.dp))
                    CopyText(
                        value = traditional,
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onSecondaryContainer,
                        secondaryStyle = MaterialTheme.typography.bodyMedium,
                        secondaryColor = scheme.onSecondaryContainer
                    )
                }
            }
        } else {
            CopyText(
                value = strings.copy.traditionalDate,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            Text(
                text = strings.text(strings.copy.unavailable),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
        if (todayState.festivals.isNotEmpty()) {
            HolidayAwareFestivalHint(todayState)
        }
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
                .size(6.dp)
                .clip(RoundedCornerShape(50))
                .background(accents.festivalDot)
        )
        Spacer(Modifier.width(8.dp))
        CopyText(
            value = strings.festivalName(first),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (first.isPublicHoliday) {
            Spacer(Modifier.width(8.dp))
            HolidayBadge()
        }
    }
}

/** Textual public-holiday marker; meaning is carried by the label, not a colour. */
@Composable
fun HolidayBadge(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = modifier.heightIn(min = 22.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = strings.text(strings.copy.publicHoliday),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1
        )
    }
}

/** Small clickable month/year heading; used by the calendar screen. */
@Composable
fun MonthHeader(
    month: java.time.YearMonth,
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val monthYear = strings.monthYearCopy(month)
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPrevious,
            enabled = canGoPrevious,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ChevronLeft,
                contentDescription = strings.text(strings.copy.previousMonth),
                tint = if (canGoPrevious) scheme.onBackground else scheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    onClickLabel = strings.text(strings.copy.chooseMonthYear),
                    role = Role.Button,
                    onClick = onOpenPicker
                )
                .padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CopyText(
                value = monthYear,
                style = MaterialTheme.typography.headlineMedium,
                color = scheme.onBackground,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                heading = true
            )
        }
        IconButton(
            onClick = onNext,
            enabled = canGoNext,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = strings.text(strings.copy.nextMonth),
                tint = if (canGoNext) scheme.onBackground else scheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        }
    }
}
