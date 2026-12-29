package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/** Section heading: large ink text over a red rule, the same on every screen. */
@Composable
fun PrintSectionTitle(
    title: Copy,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val accents = LocalCalendarAccents.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = strings.text(title),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 6.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = strings.headingFont,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                letterSpacing = 0.sp
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        HorizontalDivider(color = accents.red, thickness = 2.dp)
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
