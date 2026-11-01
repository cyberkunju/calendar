package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.copy.PanchangCopy

/** Label above a value; grows vertically so long values and large text never clip. */
@Composable
fun InfoRow(
    label: Copy,
    value: Copy,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        CopyText(
            value = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            secondaryStyle = MaterialTheme.typography.labelSmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        CopyText(
            value = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    if (showDivider) {
        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )
    }
}

/** Two-column label/value row used by panchang summaries. */
@Composable
fun PanchangRow(
    label: Copy,
    value: Copy,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top
    ) {
        CopyText(
            value = label,
            modifier = Modifier.weight(0.38f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            secondaryStyle = MaterialTheme.typography.labelSmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        CopyText(
            value = value,
            modifier = Modifier.weight(0.62f),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start
        )
    }
}

/**
 * Tithi / paksha / nakshatra rows, or a calm explanation when the day is solar-only
 * or the dataset does not carry panchang values for it.
 */
@Composable
fun PanchangRows(
    panchang: PanchangCopy?,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier.fillMaxWidth()) {
        if (panchang == null || panchang.isEmpty) {
            CopyText(
                value = strings.copy.panchangUnavailable,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            panchang.tithi?.let { PanchangRow(strings.copy.tithi, it) }
            panchang.paksha?.let { PanchangRow(strings.copy.paksha, it) }
            panchang.nakshatra?.let { PanchangRow(strings.copy.nakshatra, it) }
        }
    }
}
