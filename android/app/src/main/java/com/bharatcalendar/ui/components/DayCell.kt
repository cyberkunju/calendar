package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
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

/** Smallest text a month cell may use. Anything that needs less becomes a dot. */
private val CellTextFloor = 12.sp

/**
 * One day of the month table, set like a wall calendar: a big date, the
 * traditional date under it, and the festival name. Nakshatra, tithi and timings
 * are read from the panel below the table, so the cell stays legible.
 *
 * Full and new moon are marked in the corner the way printed calendars do it.
 */
@Composable
fun DayCell(
    date: LocalDate,
    day: DayEntity?,
    festivals: List<FestivalEntity>,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    textMeasurer: TextMeasurer,
    cellWidth: Dp,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    startsTraditionalMonth: Boolean = false
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val density = LocalDensity.current

    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val isRedDay = isHoliday || date.dayOfWeek.value == 7
    val container = when {
        isSelected -> accents.masthead
        isHoliday -> accents.holidayWash
        else -> Color.Transparent
    }
    val numeralColor = when {
        isSelected -> accents.onMasthead
        isRedDay -> accents.red
        else -> scheme.onSurface
    }
    val traditionalColor = if (isSelected) accents.onMasthead else scheme.onSurfaceVariant
    val nameColor = if (isSelected) accents.onMasthead else accents.red

    val label = strings.cellDayLabel(day)
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        fontFamily = NativeSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    )
    val nameStyle = labelStyle.copy(fontSize = CellTextFloor, lineHeight = 14.5.sp)
    val innerWidthPx = with(density) { (cellWidth - 1.dp).toPx() }

    fun fitsLine(text: String, style: TextStyle): Boolean =
        textMeasurer.measure(text = text, style = style, maxLines = 1, softWrap = false)
            .size.width <= innerWidthPx

    /** The name if every word is whole at the floor size in two lines, else null. */
    fun cellName(name: String): String? = listOf(name, withCompoundBreaks(name)).firstOrNull { text ->
        text.split(' ', COMPOUND_BREAK).all { fitsLine(it, nameStyle) } &&
            !textMeasurer.measure(
                text = text,
                style = nameStyle,
                maxLines = 2,
                constraints = Constraints(maxWidth = innerWidthPx.toInt())
            ).hasVisualOverflow
    }

    // A festival wins the third line; otherwise the first day of a traditional
    // month announces the month, as printed calendars do.
    val festival = festivals.firstOrNull()?.let { strings.text(strings.festivalName(it)) }
    val monthName = if (startsTraditionalMonth) {
        day?.let { strings.text(strings.traditionalMonthCopy(it)) }
    } else {
        null
    }
    val caption = remember(festival, monthName, nameStyle, innerWidthPx, density) {
        (festival ?: monthName)?.let(::cellName)
    }

    val description = strings.dayCellDescription(date, day, festivals, isToday, isFavorite)

    Box(
        modifier = modifier
            .background(container)
            .then(
                // The border also sets the chosen day apart from a holiday at night.
                if (isToday || isSelected) {
                    Modifier.border(2.5.dp, accents.red, RoundedCornerShape(3.dp))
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
        FitColumn(modifier = Modifier.fillMaxSize().padding(top = 1.dp)) {
            Text(
                text = date.dayOfMonth.toString(),
                modifier = Modifier.fillMaxWidth().fitPriority(0),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    lineHeight = 29.sp,
                    letterSpacing = 0.sp
                ),
                color = numeralColor,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            FitText(
                text = label,
                style = labelStyle,
                color = traditionalColor,
                modifier = Modifier.fillMaxWidth().fitPriority(1),
                minFontSize = 10.sp
            )
            if (caption != null) {
                Text(
                    text = caption,
                    modifier = Modifier.fillMaxWidth().fitPriority(2),
                    style = nameStyle,
                    color = if (festival != null) nameColor else numeralColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            if (festival != null) {
                Box(
                    modifier = Modifier
                        .fitPriority(2)
                        .padding(top = 3.dp)
                        .size(8.dp)
                        .background(nameColor, CircleShape)
                )
            }
        }
        val moonColor = if (isSelected) accents.onMasthead else scheme.onSurface
        val moon = Modifier.align(Alignment.TopEnd).padding(3.dp).size(8.dp)
        when (day?.tithiIndex) {
            30 -> Box(moon.background(moonColor, CircleShape))
            15 -> Box(moon.border(1.4.dp, moonColor, CircleShape))
        }
        if (isFavorite) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star_filled),
                contentDescription = null,
                tint = if (isSelected) accents.onMasthead else accents.favourite,
                modifier = Modifier.align(Alignment.TopStart).padding(2.dp).size(11.dp)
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
