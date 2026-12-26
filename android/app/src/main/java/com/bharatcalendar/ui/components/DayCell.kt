package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.theme.NativeSerif
import java.time.LocalDate

/**
 * One printed-calendar cell, set like a real Malayalam month sheet:
 *
 * ```
 *      25          ← large Gregorian numeral (red on Sundays)
 *      10          ← traditional day (Malayalam day / Gujarati paksha+tithi)
 *   ക്രിസ്മസ്        ← festival name in red (up to two lines)
 *   പുനർതം         ← nakshatra
 *   ദ്വിതീയ         ← tithi (red for Purnima / Amavasya)
 * ```
 *
 * Text fitting is measured against the real cell width. In dense (6-row) months the
 * tithi line is dropped on festival days so the whole month still fits one screen;
 * at ≥1.3× text the detail lines become a red dot. The merged accessibility
 * description always carries the full date, traditional date and every festival.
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
    rowHeight: Dp = 105.dp,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val showDetail = fontScale < 1.3f
    // At very large system font scales the base sizes step down so the whole month
    // still fits one screen without clipping (the effective size stays large).
    val compact = fontScale >= 1.5f
    // Six-row months get shorter rows: slightly smaller numeral and tighter lines.
    val dense = rowHeight < 100.dp && !compact
    val numeralSize = when {
        compact -> 24.sp
        dense -> 30.sp
        else -> 34.sp
    }
    val numeralLine = when {
        compact -> 26.sp
        dense -> 32.sp
        else -> 36.sp
    }
    val subSize = when {
        compact -> 12.sp
        dense -> 13.sp
        else -> 13.5.sp
    }
    val subLine = when {
        compact -> 14.sp
        dense -> 15.sp
        else -> 16.sp
    }
    // Fine-print almanac lines (nakshatra, tithi): 10 sp like a printed calendar's
    // small type, so the longest names (തിരുവോണം, അമാവാസി, ത്രയോദശി) still fit.
    val smallSize = if (compact) 9.5.sp else 10.sp
    val smallLine = if (compact) 11.5.sp else 12.5.sp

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
    val festivalContent = when {
        isSelected -> accents.onMasthead
        else -> accents.festivalText
    }
    val mutedContent = when {
        isSelected -> accents.onMasthead.copy(alpha = 0.86f)
        else -> scheme.onSurfaceVariant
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
        with(density) { (((widthDp - 12f - 1.6f - 3.6f) / 7f) - 2f).dp.toPx() }
    }
    val festivalStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(
        fontFamily = NativeSerif,
        fontWeight = FontWeight.Bold,
        fontSize = smallSize,
        lineHeight = smallLine,
        letterSpacing = 0.sp
    )
    val smallStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = smallSize,
        lineHeight = smallLine,
        letterSpacing = 0.sp
    )
    fun fitsOneLine(text: String, style: TextStyle): Boolean =
        textMeasurer.measure(
            text = text,
            style = style,
            maxLines = 1,
            softWrap = false
        ).size.width <= cellInnerWidthPx

    val primaryFestival = festivals.firstOrNull()
    val festivalText: String? = primaryFestival?.let { strings.text(strings.festivalName(it)) }
    val festivalFits = remember(festivalText, festivalStyle, cellInnerWidthPx) {
        festivalText != null && fitsOneLine(festivalText, festivalStyle)
    }
    // Red observances may wrap to two lines so the full name is visible.
    val festivalMaxLines = if (festivalText != null && !festivalFits) 2 else 1

    // Fine print may step down from 10 sp to 9 sp for the longest names
    // (തിരുവോണം, അമാവാസി, ത്രയോദശി, പൂരുരുട്ടാതി) so the printed almanac stays
    // complete; anything that still does not fit is left to the day page.
    val tinyStyle: TextStyle = smallStyle.copy(fontSize = 9.sp, lineHeight = 11.5.sp)
    val microStyle: TextStyle = smallStyle.copy(fontSize = 8.5.sp, lineHeight = 11.sp)
    fun fitStyle(text: String?): TextStyle? = when {
        text == null -> null
        fitsOneLine(text, smallStyle) -> smallStyle
        fitsOneLine(text, tinyStyle) -> tinyStyle
        fitsOneLine(text, microStyle) -> microStyle
        else -> null
    }

    val nakshatraText = strings.nakshatraCopy(day)
        ?.let { strings.text(it) }
        ?.takeIf { it.isNotBlank() }
    val nakshatraStyle = remember(nakshatraText, smallStyle, cellInnerWidthPx) { fitStyle(nakshatraText) }

    val tithiText = strings.panchangCopy(day)?.tithi?.let { strings.text(it) }?.takeIf { it.isNotBlank() }
    val tithiStyle = remember(tithiText, smallStyle, cellInnerWidthPx) { fitStyle(tithiText) }
    val tithiIsSpecial = day?.tithiIndex == 15 || day?.tithiIndex == 30

    // A two-line festival already fills the cell; the tithi line is dropped there.
    // In dense (6-row) months the tithi is also dropped on festival days so the
    // whole month still fits one screen. The day page always carries everything.
    val showTithi = showDetail && tithiStyle != null && festivalMaxLines == 1 &&
        (!dense || festivalText == null)
    val showNakshatra = showDetail && nakshatraStyle != null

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
            .padding(horizontal = 1.dp, vertical = 2.dp),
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
        if (showDetail && festivalText != null) {
            Text(
                text = festivalText,
                modifier = Modifier.fillMaxWidth(),
                style = festivalStyle,
                color = festivalContent,
                maxLines = festivalMaxLines,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
        if (showNakshatra && nakshatraText != null && nakshatraStyle != null) {
            Text(
                text = nakshatraText,
                modifier = Modifier.fillMaxWidth(),
                style = nakshatraStyle,
                color = mutedContent,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center
            )
        }
        if (showTithi && tithiText != null && tithiStyle != null) {
            Text(
                text = tithiText,
                modifier = Modifier.fillMaxWidth(),
                style = tithiStyle,
                color = if (tithiIsSpecial) festivalContent else mutedContent,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center
            )
        }
        if (!showDetail && (festivalText != null || isHoliday || tithiIsSpecial)) {
            // Extra-large text hides the detail lines; a red dot keeps festival,
            // holiday and Purnima/Amavasya days visible at a glance.
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(6.dp)
                    .background(if (isSelected) accents.onMasthead else accents.red, CircleShape)
            )
        }
    }
}
