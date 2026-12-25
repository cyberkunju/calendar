package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.theme.NativeSerif
import java.time.LocalDate

/**
 * One printed-calendar cell: Gregorian numeral, traditional day/tithi, a fixed
 * at-a-glance line (festival, holiday or nakshatra), and ruled paper states.
 *
 * Text fitting is measured against the real cell width instead of guessed from
 * character counts: Malayalam/Gujarati conjuncts and vowel signs make code-point
 * length a poor proxy for rendered width. Red observances may wrap to two lines so
 * the full name is shown; nakshatra names are only printed when they fit on one
 * line, otherwise the day page carries them. Nothing is silently ellipsized.
 *
 * The merged accessibility description always carries the full date, traditional
 * date and every festival. Colour alone is never the only signal.
 */
@Composable
fun DayCell(
    date: LocalDate,
    day: DayEntity?,
    festivals: List<FestivalEntity>,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    // One measurer per month grid (hoisted by MonthGrid); the default keeps the
    // composable usable on its own in previews/tests.
    textMeasurer: TextMeasurer = rememberTextMeasurer(),
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val density = LocalDensity.current
    val showTertiary = density.fontScale < 1.3f
    // At very large system font scales the base sizes step down so the whole month
    // still fits one screen without clipping (the effective size stays large).
    val compact = density.fontScale >= 1.5f
    val numeralSize = if (compact) 21.sp else 27.sp
    val numeralLine = if (compact) 23.sp else 29.sp
    val subSize = if (compact) 11.5.sp else 13.5.sp
    val subLine = if (compact) 14.sp else 16.sp
    val tertiarySize = if (compact) 10.sp else 11.sp
    val tertiaryLine = if (compact) 12.sp else 13.5.sp

    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val containerColor = when {
        isSelected -> accents.masthead
        isHoliday -> accents.holidayWash
        else -> Color.Transparent
    }
    val primaryContent = when {
        isSelected -> accents.onMasthead
        date.dayOfWeek.value == 7 -> accents.sunday
        isToday -> accents.red
        else -> scheme.onSurface
    }
    val secondaryContent = when {
        isSelected -> accents.onMasthead.copy(alpha = 0.86f)
        isHoliday -> accents.festivalText
        else -> scheme.onSurfaceVariant
    }
    val tertiaryContent = when {
        isSelected -> accents.onMasthead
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

    // --- measured text fitting -------------------------------------------------
    val windowWidthPx = LocalWindowInfo.current.containerSize.width
    // Grid: 8dp page padding each side, 0.8dp border each side, six 0.6dp column
    // rules, 2dp inner padding each side of a cell.
    val cellInnerWidthPx = remember(windowWidthPx, density) {
        val widthDp = windowWidthPx / density.density
        with(density) { (((widthDp - 16f - 1.6f - 3.6f) / 7f) - 4f).dp.toPx() }
    }
    // Red observances use the 11sp floor so more names fit on one line and
    // multi-word names break at the space instead of mid-word. Nakshatras stay
    // at 12sp and are only shown when they measure as fitting.
    val redTertiaryStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = NativeSerif,
        fontWeight = FontWeight.Bold,
        fontSize = tertiarySize,
        lineHeight = tertiaryLine,
        letterSpacing = 0.sp
    )
    val nakshatraStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = tertiarySize,
        lineHeight = tertiaryLine,
        letterSpacing = 0.sp
    )
    fun fitsOneLine(text: String, style: TextStyle): Boolean =
        textMeasurer.measure(
            text = text,
            style = style,
            maxLines = 1,
            softWrap = false
        ).size.width <= cellInnerWidthPx

    val nakshatraText = strings.nakshatraCopy(day)
        ?.let { strings.text(it) }
        ?.takeIf { it.isNotBlank() }
    val nakshatraFits = remember(nakshatraText, nakshatraStyle, cellInnerWidthPx) {
        nakshatraText != null && fitsOneLine(nakshatraText, nakshatraStyle)
    }
    val primaryFestival = festivals.firstOrNull()
    val specialTithi = strings.specialTithiLabel(day)
    val tertiary: String? = when {
        primaryFestival != null -> strings.text(strings.festivalName(primaryFestival))
        day?.isHoliday == true -> strings.text(strings.copy.publicHoliday)
        specialTithi != null -> strings.text(specialTithi)
        nakshatraFits -> nakshatraText
        else -> null
    }
    val tertiaryIsRed = primaryFestival != null || day?.isHoliday == true || specialTithi != null
    val tertiaryStyle = if (tertiaryIsRed) redTertiaryStyle else nakshatraStyle
    val tertiaryFits = remember(tertiary, tertiaryStyle, cellInnerWidthPx) {
        tertiary != null && fitsOneLine(tertiary, tertiaryStyle)
    }
    // Red observances may wrap to two lines so the full name is visible. At larger
    // text sizes a single long word is not split mid-word ("Amavasy / a"); it
    // ellipsizes on one line instead and the full name stays in the month key-date
    // strip and on the day page. Multi-word names still break at the space.
    val tertiaryMaxLines = when {
        !tertiaryIsRed || tertiaryFits -> 1
        density.fontScale > 1.0f && tertiary?.contains(' ') != true -> 1
        else -> 2
    }
    // A fourth line is only justified when the third line is a single-line red
    // observance and the nakshatra fits underneath. When a red name wraps to two
    // lines the cell already has four lines, so the nakshatra is dropped to keep
    // the whole month inside one screen without clipping. Ordinary days stay at
    // three lines.
    val secondaryDetail = if (
        tertiary != null && tertiary != nakshatraText && nakshatraFits && tertiaryMaxLines == 1
    ) {
        nakshatraText
    } else {
        null
    }

    val description = strings.dayCellDescription(date, day, festivals, isToday)

    Column(
        modifier = modifier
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
            .padding(horizontal = 2.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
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
                fontSize = numeralSize,
                lineHeight = numeralLine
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
                fontFamily = NativeSerif,
                fontWeight = FontWeight.Bold,
                fontSize = subSize,
                lineHeight = subLine,
                letterSpacing = 0.sp
            ),
            color = secondaryContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        if (!showTertiary && tertiaryIsRed) {
            // Extra-large text hides the detail lines; a red dot keeps festival and
            // holiday days visible at a glance (the legend explains the marker).
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .size(6.dp)
                    .background(if (isSelected) accents.onMasthead else accents.red, CircleShape)
            )
        }
        if (showTertiary && tertiary != null) {
            Text(
                text = tertiary,
                modifier = Modifier.fillMaxWidth().padding(top = 1.dp),
                style = tertiaryStyle.copy(
                    fontWeight = if (tertiaryIsRed) FontWeight.Bold else FontWeight.Medium
                ),
                color = when {
                    isSelected -> accents.onMasthead
                    tertiaryIsRed -> tertiaryContent
                    else -> scheme.onSurfaceVariant
                },
                maxLines = tertiaryMaxLines,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        if (showTertiary && secondaryDetail != null) {
            Text(
                text = secondaryDetail,
                modifier = Modifier.fillMaxWidth(),
                style = nakshatraStyle,
                color = if (isSelected) accents.onMasthead.copy(alpha = 0.86f) else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center
            )
        }
    }
}
