package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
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
    onToggleFavourite: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val panchang = strings.panchangCopy(day)
    val location = datasetInfo?.referenceLocationName?.let { strings.text(strings.locationCopy(it)) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 76.sp,
                    lineHeight = 82.sp
                ),
                color = accents.red
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.text(strings.monthYearCopy(YearMonth.from(date))),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = strings.headingFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp
                    ),
                    color = scheme.onSurface
                )
                Text(
                    text = strings.text(strings.weekdayCopy(date)),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = scheme.onSurfaceVariant
                )
                strings.traditionalDateCopy(day)?.let {
                    Text(
                        text = strings.text(it),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = strings.headingFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = accents.red
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onToggleFavourite != null) {
                ActionButton(
                    icon = if (isFavorite) R.drawable.ic_star_filled_art else R.drawable.ic_star_outline_art,
                    label = if (isFavorite) strings.copy.savedDay else strings.copy.saveDay,
                    onClick = onToggleFavourite,
                    modifier = Modifier.weight(1f)
                )
            }
            ActionButton(
                icon = R.drawable.ic_share_art,
                label = strings.copy.share,
                onClick = onShare,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))
        if (festivals.isEmpty()) {
            Text(
                text = strings.text(strings.copy.noFestivalOnDay),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
        }
        festivals.forEach { festival ->
            FestivalCard(festival)
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SunTile(strings.copy.sunrise, AppStrings.sunTime(day.sunrise), Modifier.weight(1f).fillMaxHeight())
            SunTile(strings.copy.sunset, AppStrings.sunTime(day.sunset), Modifier.weight(1f).fillMaxHeight())
        }

        Spacer(Modifier.height(18.dp))
        SectionHeading(strings.copy.panchang)
        LeafRow(strings.copy.tithi, panchang?.tithi?.let(strings::text))
        LeafRow(strings.copy.paksha, panchang?.paksha?.let(strings::text))
        LeafRow(strings.copy.nakshatra, panchang?.nakshatra?.let(strings::text))
        LeafRow(strings.copy.rahukalam, strings.timeRange(day.rahukalamStart, day.rahukalamEnd))
        LeafRow(strings.copy.gulikakalam, strings.timeRange(day.gulikakalamStart, day.gulikakalamEnd))
        LeafRow(strings.copy.yamagandam, strings.timeRange(day.yamagandamStart, day.yamagandamEnd))

        Spacer(Modifier.height(12.dp))
        val notes = listOfNotNull(
            strings.text(strings.copy.atSunrise),
            location?.let { strings.format(strings.copy.sunriseSunsetReference, it) },
            strings.format(strings.copy.dayDataStatus, strings.text(strings.dataStatusCopy(day.dataStatus)))
        )
        notes.forEach {
            Text(
                text = it,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionButton(icon: Int, label: Copy, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .border(1.5.dp, accents.ruleStrong, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            // The art icons are drawn pale for the red band; ink them red here.
            tint = if (icon == R.drawable.ic_star_filled_art) Color.Unspecified else accents.red,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(8.dp))
        FitText(
            text = strings.text(label),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
            color = MaterialTheme.colorScheme.onSurface,
            minFontSize = 10.sp
        )
    }
}

@Composable
private fun FestivalCard(festival: FestivalEntity) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(accents.holidayWash)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = strings.text(strings.festivalName(festival)),
                modifier = Modifier.weight(1f).semantics { heading() },
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = strings.headingFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp
                ),
                color = accents.red
            )
            if (festival.isPublicHoliday) HolidayBadge()
        }
        strings.festivalDescription(festival)?.let {
            Text(
                text = strings.text(it),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = scheme.onSurface
            )
        }
        if (festival.verificationStatus == "review-needed") {
            Text(
                text = strings.text(strings.verificationCopy(festival.verificationStatus)),
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accents.red
            )
            Text(
                text = strings.text(strings.reviewNote(festival)),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurface
            )
        }
    }
}

@Composable
private fun SunTile(label: Copy, time: String?, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = strings.text(label),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant
        )
        Text(
            text = time ?: strings.text(strings.copy.unavailable),
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSurface
        )
    }
}

@Composable
private fun SectionHeading(title: Copy) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Text(
        text = strings.text(title),
        modifier = Modifier.semantics { heading() }.padding(bottom = 6.dp),
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = strings.headingFont,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp
        ),
        color = MaterialTheme.colorScheme.onSurface
    )
    HorizontalDivider(color = accents.red, thickness = 2.dp)
}

@Composable
private fun LeafRow(label: Copy, value: String?) {
    if (value == null) return
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = strings.text(label),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp
            ),
            color = scheme.onSurface
        )
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(accents.rule))
}

/** Textual holiday marker, set like a small-caps note in print. */
@Composable
fun HolidayBadge(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Text(
        text = strings.text(strings.copy.publicHoliday),
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(accents.red)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 0.sp
        ),
        color = MaterialTheme.colorScheme.onPrimary,
        maxLines = 1
    )
}
