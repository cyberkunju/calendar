package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.LocalDate

/**
 * One calendar cell: large Gregorian numeral, native traditional sublabel, festival
 * dot, today ring and selected fill.
 *
 * The dot is a visual hint only: the merged semantics description always includes the
 * full date, traditional date and every festival name, so a screen reader never relies
 * on colour or a dot.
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
    val shape = RoundedCornerShape(12.dp)

    val containerColor = when {
        isSelected -> scheme.primary
        isToday -> scheme.primaryContainer
        else -> Color.Transparent
    }
    val primaryContent = when {
        isSelected -> scheme.onPrimary
        isToday -> scheme.onPrimaryContainer
        else -> scheme.onSurface
    }
    val secondaryContent = when {
        isSelected -> scheme.onPrimary
        isToday -> scheme.onPrimaryContainer
        else -> scheme.onSurfaceVariant
    }
    val dotColor = when {
        isSelected -> scheme.onPrimary
        isToday -> scheme.onPrimaryContainer
        else -> accents.festivalDot
    }

    // Malayalam cells show the solar day-of-month. Gujarati panchang cells show
    // paksha + tithi, because the same lunar day number repeats twice a month.
    val sublabel: String = when {
        day == null -> ""
        strings.copy.regionId == "gujarati" && day.tithiIndex != null -> {
            val paksha = day.pakshaNative?.trim().orEmpty()
            // tithiIndex is 1..30 (15 = Purnima, 30 = Amavasya); show the
            // day within the paksha, which is what Gujarati panchang readers use.
            val pakshaDay = when (day.tithiIndex) {
                15, 30 -> 15
                else -> day.tithiIndex % 15
            }
            if (paksha.isNotEmpty()) "$paksha $pakshaDay" else pakshaDay.toString()
        }
        else -> day.traditionalDay.toString()
    }

    val hasFestivalMark = festivals.isNotEmpty() || day?.isFestival == true
    val description = strings.dayCellDescription(date, day, festivals, isToday)

    Column(
        modifier = modifier
            .heightIn(min = 58.dp)
            .fillMaxHeight()
            .clip(shape)
            .background(containerColor)
            .then(
                if (isToday && !isSelected) {
                    Modifier.border(width = 1.5.dp, color = scheme.primary, shape = shape)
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
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = primaryContent,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(1.dp))
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = secondaryContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            minLines = 1
        )
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier.height(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasFestivalMark) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}
