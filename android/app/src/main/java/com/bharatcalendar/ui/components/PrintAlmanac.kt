package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/** A solid vermilion section band, like a printed almanac subhead. */
@Composable
fun PrintSectionTitle(
    title: Copy,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = strings.text(title).uppercase(),
            modifier = Modifier
                .fillMaxWidth()
                .background(accents.masthead)
                .padding(horizontal = 8.dp, vertical = 5.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.0.sp
            ),
            color = accents.onMasthead,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
    }
}

/** One ruled label/value row used by panchang and timing tables. */
@Composable
fun PrintValueRow(
    label: Copy,
    value: String?,
    modifier: Modifier = Modifier
) {
    if (value == null) return
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.text(label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
            Text(
                text = value,
                modifier = Modifier.weight(1.2f),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = scheme.onSurface,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
    }
}

/** Festival entry in the day index: red name, description, verification status. */
@Composable
fun PrintFestivalItem(
    festival: FestivalEntity,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val description = strings.festivalDescription(festival)
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = strings.text(strings.festivalName(festival)),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    fontWeight = FontWeight.Bold
                ),
                color = accents.red
            )
            if (festival.isPublicHoliday) {
                Text(
                    text = strings.text(strings.copy.publicHoliday).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = accents.onMasthead,
                    modifier = Modifier
                        .background(accents.masthead)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        if (description != null) {
            Text(
                text = strings.text(description),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
        }
        if (festival.verificationStatus == "review-needed") {
            Text(
                text = strings.text(strings.verificationCopy(festival.verificationStatus)),
                style = MaterialTheme.typography.labelSmall,
                color = accents.festivalText
            )
            // The conflict note quotes both candidate dates and their sources, so a
            // "review needed" row is never a bare label.
            val note = festival.notes?.takeIf { it.isNotBlank() }
            if (note != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        if (showDivider) {
            HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
        }
    }
}
