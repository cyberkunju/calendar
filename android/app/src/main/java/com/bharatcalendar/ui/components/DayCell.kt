package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.text.BreakIterator
import java.time.LocalDate
import java.util.Locale

/**
 * One printed-calendar cell: Gregorian numeral, traditional day/tithi, a fixed
 * at-a-glance line (festival, holiday or nakshatra), and ruled paper states.
 *
 * The tertiary line is intentionally secondary; the merged accessibility description
 * always carries the full date, traditional date and every festival. Colour alone is
 * never the only signal.
 */
@Composable
fun DayCell(
    date: LocalDate,
    day: DayEntity?,
    festivals: List<FestivalEntity>,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val showTertiary = LocalDensity.current.fontScale < 1.3f

    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val containerColor = when {
        isSelected -> accents.red
        isHoliday -> accents.holidayWash
        else -> Color.Transparent
    }
    val primaryContent = when {
        isSelected -> scheme.onPrimary
        date.dayOfWeek.value == 7 -> accents.sunday
        isToday -> accents.red
        else -> scheme.onSurface
    }
    val secondaryContent = when {
        isSelected -> scheme.onPrimary.copy(alpha = 0.86f)
        isHoliday -> accents.festivalText
        else -> scheme.onSurfaceVariant
    }
    val tertiaryContent = when {
        isSelected -> scheme.onPrimary
        else -> accents.festivalText
    }

    // Malayalam cells show the solar day-of-month. Gujarati panchang cells show
    // paksha + tithi; the same lunar day number repeats twice a month.
    val sublabel: String = when {
        day == null -> ""
        strings.copy.regionId == "gujarati" && day.tithiIndex != null -> {
            val paksha = day.pakshaNative?.trim().orEmpty()
            val pakshaDay = when (day.tithiIndex) {
                15, 30 -> 15
                else -> day.tithiIndex % 15
            }
            if (paksha.isNotEmpty()) "$paksha $pakshaDay" else pakshaDay.toString()
        }
        else -> day.traditionalDay.toString()
    }

    val primaryFestival = festivals.firstOrNull()
    val shortNakshatra = day?.nakshatraNative?.takeIf(::fitsGridTertiary)
    val specialTithi = strings.specialTithiLabel(day)
    val tertiary: String? = when {
        primaryFestival != null -> strings.text(strings.festivalName(primaryFestival))
        day?.isHoliday == true -> strings.text(strings.copy.publicHoliday)
        specialTithi != null -> strings.text(specialTithi)
        shortNakshatra != null -> shortNakshatra
        else -> null
    }
    val tertiaryIsRed = primaryFestival != null || day?.isHoliday == true || specialTithi != null
    // A fourth line is only justified when the third line is a red observance and
    // there is still room for the nakshatra. Ordinary days stay at three lines.
    val secondaryDetail = if (tertiary != null && tertiary != shortNakshatra) shortNakshatra else null

    val description = strings.dayCellDescription(date, day, festivals, isToday)

    Column(
        modifier = modifier
            .heightIn(min = 86.dp)
            .fillMaxHeight()
            .background(containerColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(width = 2.dp, color = accents.red)
                } else {
                    Modifier
                }
            )
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                contentDescription = description
                selected = isSelected
            }
            .padding(horizontal = 3.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = if (isToday || date.dayOfWeek.value == 7) {
                    FontWeight.Bold
                } else {
                    FontWeight.SemiBold
                },
                fontSize = 30.sp,
                lineHeight = 32.sp
            ),
            color = primaryContent,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = sublabel,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.sp
            ),
            color = secondaryContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        if (showTertiary && tertiary != null) {
            Text(
                text = tertiary,
                modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    fontWeight = if (tertiaryIsRed) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    letterSpacing = 0.sp
                ),
                color = if (tertiaryIsRed) tertiaryContent else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        if (showTertiary && secondaryDetail != null) {
            Text(
                text = secondaryDetail,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    letterSpacing = 0.sp
                ),
                color = if (isSelected) scheme.onPrimary.copy(alpha = 0.86f) else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Nakshatra names are only shown in a cell when the full name fits the 11sp
 * tertiary line; otherwise the day page carries it. This avoids the fake-density
 * failure mode of ellipsized 8sp text.
 */
private fun fitsGridTertiary(text: String): Boolean {
    if (text.isBlank()) return false
    val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("ml-IN"))
    iterator.setText(text)
    var count = 0
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        count++
        if (count > 6) return false
        start = end
        end = iterator.next()
    }
    return true
}

