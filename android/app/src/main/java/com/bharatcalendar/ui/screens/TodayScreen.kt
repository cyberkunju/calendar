package com.bharatcalendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.PrintFestivalItem
import com.bharatcalendar.ui.components.PrintSectionTitle
import com.bharatcalendar.ui.components.PrintValueRow
import com.bharatcalendar.ui.components.TodayHero
import com.bharatcalendar.ui.components.TodaySkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate

/**
 * Today as a full printed day leaf: large civil date, traditional date, observances,
 * panchang and the day-segment times, with the reference location stated plainly.
 */
@Composable
fun TodayScreen(
    todayState: TodayUiState,
    datasetInfo: DatasetInfo?,
    onOpenDay: (LocalDate) -> Unit,
    onViewMonth: () -> Unit,
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val day = todayState.day
    val panchang = strings.panchangCopy(day)
    val locationName = datasetInfo?.referenceLocationName
    val sunrise = AppStrings.sunTime(day?.sunrise)
    val sunset = AppStrings.sunTime(day?.sunset)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        when {
            todayState.loading -> TodaySkeleton()
            todayState.error != null -> ErrorCard(
                title = strings.copy.errorTodayTitle,
                body = strings.copy.errorCalendarBody,
                onRetry = onRetry
            )
            todayState.outOfRange -> {
                // The device date is outside the bundled 2026-2028 edition. Show an
                // explicit notice and a way to the nearest covered month instead of a
                // half-empty almanac.
                Spacer(Modifier.height(24.dp))
                EmptyStateCard(
                    title = strings.copy.noDataForMonth,
                    body = strings.copy.aboutCoverage,
                    actionLabel = strings.copy.viewMonth,
                    onAction = onViewMonth
                )
            }
            else -> {
                TodayHero(
                    todayState = todayState,
                    onClick = { onOpenDay(todayState.date) }
                )

                Spacer(Modifier.height(14.dp))
                PrintSectionTitle(strings.copy.todayFestivals)
                if (todayState.festivals.isEmpty()) {
                    Text(
                        text = strings.text(strings.copy.noFestivalToday),
                        modifier = Modifier.padding(vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                } else {
                    todayState.festivals.forEachIndexed { index, festival ->
                        PrintFestivalItem(
                            festival = festival,
                            showDivider = index < todayState.festivals.lastIndex
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                PrintSectionTitle(strings.copy.panchang)
                PrintValueRow(strings.copy.tithi, panchang?.tithi?.let(strings::text))
                PrintValueRow(strings.copy.paksha, panchang?.paksha?.let(strings::text))
                PrintValueRow(strings.copy.nakshatra, panchang?.nakshatra?.let(strings::text))
                Text(
                    text = strings.text(strings.copy.atSunrise),
                    modifier = Modifier.padding(top = 5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))
                PrintSectionTitle(strings.copy.sunriseSunsetSection)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    PrintTimeCell(
                        label = strings.copy.sunrise,
                        time = sunrise,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .width(0.7.dp)
                            .height(42.dp)
                            .background(accents.rule)
                    )
                    PrintTimeCell(
                        label = strings.copy.sunset,
                        time = sunset,
                        modifier = Modifier.weight(1f).padding(start = 14.dp)
                    )
                }
                HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
                PrintValueRow(
                    strings.copy.rahukalam,
                    strings.timeRange(day?.rahukalamStart, day?.rahukalamEnd)
                )
                PrintValueRow(
                    strings.copy.gulikakalam,
                    strings.timeRange(day?.gulikakalamStart, day?.gulikakalamEnd)
                )
                PrintValueRow(
                    strings.copy.yamagandam,
                    strings.timeRange(day?.yamagandamStart, day?.yamagandamEnd)
                )
                if (locationName != null) {
                    Text(
                        text = strings.format(
                            strings.copy.sunriseSunsetReference,
                            strings.text(strings.locationCopy(locationName))
                        ),
                        modifier = Modifier.padding(top = 7.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(14.dp))
                TextButton(
                    onClick = onViewMonth,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(
                        text = strings.text(strings.copy.viewMonth).uppercase(),
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp),
                        color = accents.red
                    )
                }
            }
        }
    }
}

@Composable
private fun PrintTimeCell(
    label: Copy,
    time: String?,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier) {
        CopyText(
            value = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            secondaryStyle = MaterialTheme.typography.labelSmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time ?: strings.text(strings.copy.unavailable),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}
