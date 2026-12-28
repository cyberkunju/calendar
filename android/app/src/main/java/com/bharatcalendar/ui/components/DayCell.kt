package com.bharatcalendar.ui.components

import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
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
import com.bharatcalendar.R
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
 * Text is measured against the real cell width: names step down in size and wrap
 * only between words. [FitColumn] drops whole lines when the row is short, so
 * nothing is ever cut in half. Numerals sit at the same height across a row. At
 * ≥1.3× text the nakshatra and ordinary tithi are left to the day page, and a
 * festival whose name cannot fit is marked with a red dot. The merged
 * accessibility description always carries the full date and every festival.
 */
@Composable
fun DayCell(
    date: LocalDate,
    day: DayEntity?,
    festivals: List<FestivalEntity>,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // One measurer per month grid (hoisted by MonthGrid); the default keeps the
    // composable usable on its own in previews/tests.
    textMeasurer: TextMeasurer = rememberTextMeasurer(),
    rowHeight: Dp = 105.dp,
    cellWidth: Dp = 56.dp,
    isFavorite: Boolean = false
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val density = LocalDensity.current
    val fontScale = density.fontScale
    val showDetail = fontScale < 1.3f
    // At very large system font scales the base sizes step down so the month stays
    // legible without clipping (the effective size stays large).
    val compact = fontScale >= 1.5f
    // Six-row months and short screens get a slightly smaller numeral.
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
    // Fine-print almanac lines: 10 sp like a printed calendar's small type.
    val smallSize = if (compact) 9.5.sp else 10.sp
    val smallLine = if (compact) 11.5.sp else 13.sp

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
    val festivalContent = if (isSelected) accents.onMasthead else accents.festivalText
    val mutedContent = if (isSelected) accents.onMasthead.copy(alpha = 0.86f) else scheme.onSurfaceVariant

    val sublabel = strings.cellDayLabel(day)

    // --- measured text fitting -------------------------------------------------
    val cellInnerWidthPx = with(density) { (cellWidth - 2.dp).toPx() }
    val smallStyle: TextStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = smallSize,
        lineHeight = smallLine,
        letterSpacing = 0.sp
    )
    val festivalStyle: TextStyle = smallStyle.copy(fontFamily = NativeSerif, fontWeight = FontWeight.Bold)

    fun fitsOneLine(text: String, style: TextStyle): Boolean =
        textMeasurer.measure(
            text = text,
            style = style,
            maxLines = 1,
            softWrap = false
        ).size.width <= cellInnerWidthPx

    // Fine print steps down from 10 sp for the longest names (തിരുവോണം,
    // പൂരുരുട്ടാതി); anything that still does not fit is left to the day page.
    fun fitStyle(text: String?): TextStyle? {
        if (text == null) return null
        // 7.5 sp is only legible once the text scale has already enlarged it.
        val sizes = if (fontScale >= 1.25f) listOf(9f, 8.5f, 8f, 7.5f, 7f) else listOf(smallSize.value, 9f, 8.5f, 8f)
        return sizes
            .map { smallStyle.copy(fontSize = it.sp) }
            .firstOrNull { fitsOneLine(text, it) }
    }

    // The traditional date is essential, so it shrinks to the cell and, as a last
    // resort, wraps ("વદ / ૧૦") rather than being cut to "વદ…".
    val sublabelStyle: TextStyle = smallStyle.copy(
        fontFamily = NativeSerif,
        fontWeight = FontWeight.Bold,
        fontSize = subSize,
        lineHeight = subLine
    )
    val sublabelFit = remember(sublabel, sublabelStyle, cellInnerWidthPx, density) {
        listOf(subSize.value, 12f, 11f, 10f, 9f, 8f)
            .filter { it <= subSize.value }
            .map { sublabelStyle.copy(fontSize = it.sp) }
            .firstOrNull { fitsOneLine(sublabel, it) }
    }

    val festivalName: String? = festivals.firstOrNull()?.let { strings.text(strings.festivalName(it)) }
    // The largest size at which every word of the name fits, so wrapping happens
    // between words only; among those, prefer one that needs at most two lines.
    // A long compound that fits at no size is split where the language splits it.
    val (festivalText, festivalFit) = remember(festivalName, festivalStyle, cellInnerWidthPx, density) {
        fun fit(name: String): TextStyle? {
            // Very large system text can step further down and still read
            // bigger than the default size.
            val sizes = listOf(smallSize.value, 9f, 8.5f, 8f, 7.5f) +
                if (fontScale >= 1.5f) listOf(7f, 6.5f, 6f) else emptyList()
            val wholeWords = sizes
                .map { festivalStyle.copy(fontSize = it.sp, lineHeight = minOf(smallLine.value, it * 1.3f).sp) }
                .filter { style -> name.split(' ', COMPOUND_BREAK).all { fitsOneLine(it, style) } }
            return wholeWords.firstOrNull { style ->
                textMeasurer.measure(
                    text = name,
                    style = style,
                    maxLines = 2,
                    constraints = Constraints(maxWidth = cellInnerWidthPx.toInt())
                ).hasVisualOverflow.not()
            } ?: wholeWords.firstOrNull()
        }
        if (festivalName == null) {
            null to null
        } else {
            val plain = fit(festivalName)
            if (plain != null) {
                festivalName to plain
            } else {
                val split = withCompoundBreaks(festivalName)
                split to fit(split)
            }
        }
    }
    val festivalOnOneLine = festivalText != null && festivalFit != null && fitsOneLine(festivalText, festivalFit)

    val nakshatraText = strings.nakshatraCopy(day)
        ?.let { strings.text(it) }
        ?.takeIf { it.isNotBlank() }
    val nakshatraStyle = remember(nakshatraText, smallStyle, cellInnerWidthPx, density) { fitStyle(nakshatraText) }

    val tithiText = strings.panchangCopy(day)?.tithi?.let { strings.text(it) }?.takeIf { it.isNotBlank() }
    val tithiStyle = remember(tithiText, smallStyle, cellInnerWidthPx, density) { fitStyle(tithiText) }
    val tithiIsSpecial = day?.tithiIndex == 15 || day?.tithiIndex == 30

    // Uniform for every cell of the grid, so the numerals line up across a row
    // while the block still sits near the middle of a tall cell.
    val typicalContent = with(density) { (numeralLine.toDp() + subLine.toDp() + smallLine.toDp() * 2) }
    val topPadding = ((rowHeight - typicalContent) / 2).coerceIn(1.dp, 18.dp)

    val description = strings.dayCellDescription(date, day, festivals, isToday, isFavorite)

    Box(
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
    ) {
        FitColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 1.dp, end = 1.dp, top = topPadding, bottom = 1.dp)
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                modifier = Modifier.fillMaxWidth().fitPriority(0),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = if (isToday || date.dayOfWeek.value == 7) {
                        FontWeight.Bold
                    } else {
                        FontWeight.SemiBold
                    },
                    fontSize = numeralSize,
                    lineHeight = numeralLine,
                    letterSpacing = 0.sp
                ),
                color = primaryContent,
                maxLines = 1,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center
            )
            Text(
                text = sublabel,
                modifier = Modifier.fillMaxWidth().fitPriority(1).padding(top = 1.dp),
                style = sublabelFit ?: sublabelStyle.copy(fontSize = 10.sp),
                color = secondaryContent,
                maxLines = if (sublabelFit != null) 1 else 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            if (festivalText != null) {
                // Alternatives for one slot: the name, the name set tighter for a
                // short row, then a dot. Never a word cut in half.
                if (festivalFit != null) {
                    val tightSize = minOf(festivalFit.fontSize.value, 8.5f)
                    val choices = if (festivalOnOneLine) {
                        listOf(festivalFit)
                    } else {
                        listOf(
                            festivalFit,
                            festivalFit.copy(fontSize = tightSize.sp, lineHeight = (tightSize * 1.2f).sp)
                        )
                    }
                    choices.forEach { style ->
                        Text(
                            text = festivalText,
                            modifier = Modifier.fillMaxWidth().fitPriority(2),
                            style = style,
                            color = festivalContent,
                            maxLines = if (festivalOnOneLine) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fitPriority(2)
                        .padding(top = 2.dp)
                        .size(6.dp)
                        .background(if (isSelected) accents.onMasthead else accents.red, CircleShape)
                )
            }
            if (showDetail && nakshatraText != null && nakshatraStyle != null) {
                Text(
                    text = nakshatraText,
                    modifier = Modifier.fillMaxWidth().fitPriority(if (tithiIsSpecial) 4 else 3),
                    style = nakshatraStyle,
                    color = mutedContent,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center
                )
            }
            if (tithiText != null && tithiStyle != null && (showDetail || tithiIsSpecial)) {
                Text(
                    text = tithiText,
                    modifier = Modifier.fillMaxWidth().fitPriority(if (tithiIsSpecial) 3 else 4),
                    style = tithiStyle,
                    color = if (tithiIsSpecial) festivalContent else mutedContent,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center
                )
            }
        }
        if (isFavorite) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star_filled_art),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.align(Alignment.TopEnd).padding(2.dp).size(10.dp)
            )
        }
    }
}

private const val COMPOUND_BREAK = '\u200B'

/** Compounds too long for one grid cell, split at their natural boundary. */
private val COMPOUNDS = listOf(
    listOf("മഹാ", "ശിവ", "രാത്രി"),
    listOf("മകര", "വിളക്ക്"),
    listOf("വിജയ", "ദശമി"),
    listOf("ദുഃഖ", "വെള്ളി"),
    listOf("മഹാ", "നവമി"),
    listOf("મહા", "શિવ", "રાત્રી"),
    listOf("રક્ષા", "બંધન")
)

private fun withCompoundBreaks(name: String): String = COMPOUNDS.fold(name) { text, parts ->
    text.replace(parts.joinToString(""), parts.joinToString(COMPOUND_BREAK.toString()))
}
