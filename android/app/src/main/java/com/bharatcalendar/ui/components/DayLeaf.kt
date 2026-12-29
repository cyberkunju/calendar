package com.bharatcalendar.ui.components

import com.bharatcalendar.model.UserEvent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bharatcalendar.R
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate
import java.time.YearMonth

/**
 * One day set out in full: the date, what is celebrated, sunrise and sunset, then
 * the panchang and the day's timings. Used by the Today tab and the day page.
 * Only values present in the dataset are shown.
 */
@Composable
fun DayLeaf(
    date: LocalDate,
    day: DayEntity,
    festivals: List<FestivalEntity>,
    datasetInfo: DatasetInfo?,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onToggleFavourite: (() -> Unit)? = null,
    events: List<UserEvent> = emptyList(),
    onAddEvent: (() -> Unit)? = null,
    onEditEvent: (UserEvent) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val panchang = strings.panchangCopy(day)
    val location = datasetInfo?.referenceLocationName?.let { strings.text(strings.locationCopy(it)) }
    val isRed = day.isHoliday || date.dayOfWeek.value == 7

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = if (isRed) accents.red else scheme.onSurface
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.text(strings.monthYearCopy(YearMonth.from(date))),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                    color = scheme.onSurface
                )
                Text(
                    text = strings.text(strings.weekdayCopy(date)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant
                )
                strings.traditionalDateCopy(day)?.let {
                    Text(
                        text = strings.text(it),
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = strings.headingFont),
                        color = scheme.onSurface
                    )
                }
            }
        }

        // The user's own events sit right under the date, above everything printed.
        events.forEach { event -> EventRow(event, onClick = { onEditEvent(event) }) }
        if (onAddEvent != null) {
            QuietButton(
                text = strings.text(strings.copy.addEvent),
                onClick = onAddEvent,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onToggleFavourite != null) {
                QuietButton(
                    text = strings.text(if (isFavorite) strings.copy.savedDay else strings.copy.saveDay),
                    onClick = onToggleFavourite,
                    icon = if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star,
                    modifier = Modifier.weight(1f)
                )
            }
            QuietButton(
                text = strings.text(strings.copy.share),
                onClick = onShare,
                icon = R.drawable.ic_share,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))
        festivals.forEach { festival -> FestivalEntry(festival) }
        if (festivals.isEmpty()) {
            Text(
                text = strings.text(strings.copy.noFestivalOnDay),
                modifier = Modifier.padding(bottom = 12.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
        }

        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        PrintValueRow(strings.copy.sunrise, strings.inOrder(AppStrings.sunTime(day.sunrise)))
        PrintValueRow(strings.copy.sunset, strings.inOrder(AppStrings.sunTime(day.sunset)))

        if (panchang?.isEmpty == false) {
            Spacer(Modifier.height(16.dp))
            PrintSectionTitle(strings.copy.panchang)
            HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
            PrintValueRow(strings.copy.tithi, panchang?.tithi?.let(strings::text))
            PrintValueRow(strings.copy.paksha, panchang?.paksha?.let(strings::text))
            PrintValueRow(strings.copy.nakshatra, panchang?.nakshatra?.let(strings::text))
            PrintValueRow(strings.copy.rahukalam, strings.timeRange(day.rahukalamStart, day.rahukalamEnd))
            PrintValueRow(strings.copy.gulikakalam, strings.timeRange(day.gulikakalamStart, day.gulikakalamEnd))
            PrintValueRow(strings.copy.yamagandam, strings.timeRange(day.yamagandamStart, day.yamagandamEnd))
        }

        Spacer(Modifier.height(12.dp))
        listOfNotNull(
            strings.text(strings.copy.atSunrise).takeIf { day.tithiIndex != null },
            location?.let { strings.format(strings.copy.sunriseSunsetReference, it) }
        ).forEach {
            Text(
                text = it,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FestivalEntry(festival: FestivalEntity) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(
            text = strings.text(strings.festivalName(festival)),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = strings.headingFont),
            color = accents.red
        )
        if (festival.isPublicHoliday) HolidayLabel()
        strings.festivalDescription(festival)?.let {
            Text(
                text = strings.text(it),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface
            )
        }
        if (festival.verificationStatus == "review-needed") {
            Text(
                text = strings.text(strings.verificationCopy(festival.verificationStatus)),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface
            )
            Text(
                text = strings.text(strings.reviewNote(festival)),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
        }
    }
}
