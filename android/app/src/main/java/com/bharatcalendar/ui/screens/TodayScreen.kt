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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.FestivalDetailItem
import com.bharatcalendar.ui.components.PaperCard
import com.bharatcalendar.ui.components.PanchangRows
import com.bharatcalendar.ui.components.QuietNote
import com.bharatcalendar.ui.components.SectionHeading
import com.bharatcalendar.ui.components.TodayHero
import com.bharatcalendar.ui.components.TodaySkeleton
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import java.time.LocalDate

/**
 * Today screen: a very large Gregorian day, month/weekday, the traditional date, today's
 * festivals, panchang fields, sunrise/sunset explicitly labelled with the dataset's
 * reference location, and a "View month" action.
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
    val day = todayState.day
    val panchang = strings.panchangCopy(day)
    val locationName = datasetInfo?.referenceLocationName
    val sunrise = AppStrings.sunTime(day?.sunrise)
    val sunset = AppStrings.sunTime(day?.sunset)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        when {
            todayState.loading -> TodaySkeleton()
            todayState.error != null -> ErrorCard(
                title = strings.copy.errorTodayTitle,
                body = strings.copy.errorCalendarBody,
                technicalDetail = todayState.error,
                onRetry = onRetry
            )
            else -> {
                TodayHero(
                    todayState = todayState,
                    onClick = { onOpenDay(todayState.date) }
                )

                SectionHeading(strings.copy.todayFestivals)
                if (todayState.festivals.isEmpty()) {
                    QuietNote(strings.copy.noFestivalToday)
                } else {
                    PaperCard {
                        todayState.festivals.forEachIndexed { index, festival ->
                            FestivalDetailItem(
                                festival = festival,
                                showDivider = index < todayState.festivals.lastIndex
                            )
                        }
                    }
                }

                SectionHeading(strings.copy.panchang)
                PaperCard {
                    PanchangRows(panchang = panchang)
                }

                SectionHeading(strings.copy.sunriseSunsetSection)
                PaperCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SunTimeField(
                            label = strings.copy.sunrise,
                            icon = Icons.Outlined.WbSunny,
                            time = sunrise,
                            modifier = Modifier.weight(1f)
                        )
                        SunTimeField(
                            label = strings.copy.sunset,
                            icon = Icons.Outlined.WbTwilight,
                            time = sunset,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (locationName != null) {
                            strings.format(strings.copy.sunriseSunsetReference, locationName)
                        } else {
                            strings.text(strings.copy.aboutCalculated)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = onViewMonth,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    CopyText(
                        value = strings.copy.viewMonth,
                        style = MaterialTheme.typography.labelLarge,
                        color = LocalContentColor.current,
                        secondaryStyle = MaterialTheme.typography.labelSmall,
                        secondaryColor = LocalContentColor.current
                    )
                }
            }
        }
    }
}

@Composable
private fun SunTimeField(
    label: Copy,
    icon: ImageVector,
    time: String?,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = scheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            CopyText(
                value = label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = scheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = time ?: strings.text(strings.copy.unavailable),
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface,
            maxLines = 1
        )
    }
}
