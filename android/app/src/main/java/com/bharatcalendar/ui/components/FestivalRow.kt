package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import java.time.LocalDate

/**
 * Festival list row: date badge, native name with English secondary (bilingual mode),
 * Gregorian + traditional date and a textual public-holiday marker. The whole row is a
 * single accessible target with a full spoken description.
 */
@Composable
fun FestivalRow(
    festival: FestivalEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val date = LocalDate.ofEpochDay(festival.epochDay)
    val description = strings.festivalRowDescription(festival)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                onClickLabel = strings.text(strings.copy.openDayDetails),
                role = Role.Button,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) { contentDescription = description }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        DateBadge(date = date)
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            CopyText(
                value = strings.festivalName(festival),
                style = MaterialTheme.typography.titleSmall,
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            CopyText(
                value = strings.monthDayCopy(date),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.labelSmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            if (festival.isPublicHoliday) {
                Spacer(Modifier.height(2.dp))
                HolidayBadge()
            }
        }
    }
}

/** Date badge shared by festival rows: serif day number plus short weekday. */
@Composable
private fun DateBadge(date: LocalDate) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(scheme.surfaceContainerHigh)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Text(
            text = strings.weekdayShort(date.dayOfWeek.value),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Non-clickable festival block with the short reviewed description and the verification
 * status, used by the Today screen and the day detail sheet.
 */
@Composable
fun FestivalDetailItem(
    festival: FestivalEntity,
    showDivider: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                CopyText(
                    value = strings.festivalName(festival),
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onSurface,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
            if (festival.isPublicHoliday) {
                Spacer(Modifier.width(8.dp))
                HolidayBadge()
            }
        }
        val description = strings.festivalDescription(festival)
        if (description != null) {
            Spacer(Modifier.height(4.dp))
            CopyText(
                value = description,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
        }
        val verification = strings.verificationCopy(festival.verificationStatus)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${strings.text(strings.copy.verificationLabel)}: ${strings.text(verification)}",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant
        )
    }
    if (showDivider) {
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))
    }
}

/** Spacing helper so lists of festivals breathe without nested cards. */
@Composable
fun FestivalListDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 4.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

/** Semantic helper used by the Today screen when there is no festival. */
@Composable
fun QuietNote(
    label: com.bharatcalendar.ui.copy.Copy,
    modifier: Modifier = Modifier
) {
    CopyText(
        value = label,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        secondaryStyle = MaterialTheme.typography.bodySmall,
        secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Small decorative dot used next to festival names (never the only signal). */
@Composable
fun FestivalDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(6.dp)
            .clip(RoundedCornerShape(50))
            .background(com.bharatcalendar.ui.theme.LocalCalendarAccents.current.festivalDot)
    )
}
