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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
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
import java.time.LocalDate

/** Smallest text a month cell may use. Anything that needs less becomes a dot. */
private val CellTextFloor = 12.sp

/**
 * Size and width for a long one-word name, best first. Narrowing the letters is
 * tried before making them smaller, because height is what keeps them readable.
 */
private val NarrowSteps = listOf(
    12f to 1f, 12f to 0.9f, 12f to 0.82f, 11f to 0.85f, 11f to 0.76f, 10f to 0.78f, 10f to 0.7f,
    9f to 0.72f, 8f to 0.72f
)

/** Below this size a name with a natural break is set on two lines instead. */
private const val TwoLineBelowSp = 11f

/**
 * One day of the month table, set like a wall calendar: a big date, the
 * traditional date under it, the nakshatra where the region reads it, and the
 * festival name. Sundays and holidays are red, today is filled, and the chosen
 * day is boxed in ink.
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
    startsTraditionalMonth: Boolean = false,
    eventTitles: List<String> = emptyList()
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val density = LocalDensity.current

    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val numeralColor = when {
        isToday -> accents.onRedFill
        isHoliday || date.dayOfWeek.value == 7 -> accents.red
        else -> scheme.onSurface
    }
    val numeralStyle = MaterialTheme.typography.displaySmall
    val marker = with(density) { numeralStyle.lineHeight.toDp() } + 2.dp

    val label = strings.cellDayLabel(day)
    val labelStyle = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp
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

    val nakshatra = if (strings.cellsShowNakshatra) {
        strings.nakshatraCopy(day)?.let(strings::text)
    } else {
        null
    }
    // The text to draw and its style: one line while that stays near full size,
    // else two lines split where the name splits.
    val nakshatraFit = remember(nakshatra, labelStyle, innerWidthPx, density) {
        nakshatra?.let { name ->
            fun style(size: Float, width: Float) = labelStyle.copy(
                fontSize = size.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Medium,
                textGeometricTransform = TextGeometricTransform(scaleX = width)
            )
            // Enlarged system text may step down further and still read large.
            val steps = NarrowSteps.filter { (size, _) -> size * density.fontScale >= 10f }
            val oneLine = steps.firstOrNull { (size, width) -> fitsLine(name, style(size, width)) }
            val split = withCompoundBreaks(name)
            val twoLines = if (split != name && (oneLine == null || oneLine.first < TwoLineBelowSp)) {
                steps.firstOrNull { (size, width) ->
                    split.split(COMPOUND_BREAK).all { fitsLine(it, style(size, width)) }
                }
            } else {
                null
            }
            when {
                twoLines != null -> split to style(twoLines.first, twoLines.second)
                oneLine != null -> name to style(oneLine.first, oneLine.second)
                else -> null
            }
        }
    }
    // A festival named after its star (Thiruvonam) is written once, in red.
    val starIsFestival = nakshatraFit != null && festival == nakshatra
    val captionText = if (starIsFestival) monthName else festival ?: monthName
    val caption = remember(captionText, nameStyle, innerWidthPx, density) {
        captionText?.let(::cellName)
    }
    val description = (listOf(strings.dayCellDescription(date, day, festivals, isToday, isFavorite)) +
        eventTitles).joinToString()

    Box(
        modifier = modifier
            // Today already stands out, so the box marks only another chosen day.
            .then(if (isSelected && !isToday) Modifier.border(2.dp, scheme.onSurface) else Modifier)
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
        FitColumn(modifier = Modifier.fillMaxSize().padding(top = 3.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().fitPriority(0),
                contentAlignment = Alignment.Center
            ) {
                if (isToday) {
                    Box(Modifier.size(marker).background(accents.redFill, CircleShape))
                }
                Text(
                    text = date.dayOfMonth.toString(),
                    style = numeralStyle,
                    color = numeralColor,
                    maxLines = 1
                )
            }
            if (label.isNotEmpty()) {
                FitText(
                    text = label,
                    style = labelStyle,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().fitPriority(1),
                    minFontSize = 10.sp
                )
            }
            // Declared above the festival, but the festival claims space first.
            if (nakshatraFit != null) {
                Text(
                    text = nakshatraFit.first,
                    modifier = Modifier.fillMaxWidth().fitPriority(3),
                    style = nakshatraFit.second,
                    color = if (starIsFestival) accents.red else scheme.onSurface,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
            }
            if (caption != null) {
                Text(
                    text = caption,
                    modifier = Modifier.fillMaxWidth().fitPriority(2),
                    style = nameStyle,
                    color = if (captionText == festival) accents.red else scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
            if (festival != null && !starIsFestival) {
                Box(
                    modifier = Modifier
                        .fitPriority(2)
                        .padding(top = 3.dp)
                        .size(8.dp)
                        .background(accents.red, CircleShape)
                )
            }
        }
        if (eventTitles.isNotEmpty()) {
            EventMark(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp))
        }
        val moon = Modifier.align(Alignment.TopEnd).padding(3.dp).size(8.dp)
        when (day?.tithiIndex) {
            30 -> Box(moon.background(scheme.onSurface, CircleShape))
            15 -> Box(moon.border(1.4.dp, scheme.onSurface, CircleShape))
        }
        if (isFavorite) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star_filled),
                contentDescription = null,
                tint = scheme.onSurface,
                modifier = Modifier.align(Alignment.TopStart).padding(2.dp).size(11.dp)
            )
        }
    }
}

internal const val COMPOUND_BREAK = '\u200B'

/** Compounds too long for one grid cell, split at their natural boundary. */
private val COMPOUNDS = listOf(
    listOf("മഹാ", "ശിവ", "രാത്രി"),
    listOf("മകര", "വിളക്ക്"),
    listOf("വിജയ", "ദശമി"),
    listOf("ദുഃഖ", "വെള്ളി"),
    listOf("മഹാ", "നവമി"),
    listOf("મહા", "શિવ", "રાત્રી"),
    listOf("રક્ષા", "બંધન"),
    listOf("തിരു", "വോണം"),
    listOf("തിരു", "വാതിര"),
    listOf("പൂരു", "രുട്ടാതി"),
    listOf("ഉത്തൃ", "ട്ടാതി")
)

internal fun withCompoundBreaks(name: String): String = COMPOUNDS.fold(name) { text, parts ->
    text.replace(parts.joinToString(""), parts.joinToString(COMPOUND_BREAK.toString()))
}
