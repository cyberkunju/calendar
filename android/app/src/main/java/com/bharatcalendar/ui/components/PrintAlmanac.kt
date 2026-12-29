package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/** Section heading. Space above it does the grouping. */
@Composable
fun PrintSectionTitle(
    title: Copy,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Text(
        text = strings.text(title),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
        color = MaterialTheme.colorScheme.onSurface
    )
}

/** One ruled label and value, the row every table of the app is made of. */
@Composable
fun PrintValueRow(
    label: Copy,
    value: String?,
    modifier: Modifier = Modifier
) {
    if (value == null) return
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.text(label),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                modifier = Modifier.weight(1.2f),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = scheme.onSurface,
                textAlign = TextAlign.End
            )
        }
        HorizontalDivider(color = LocalCalendarAccents.current.rule, thickness = 1.dp)
    }
}
