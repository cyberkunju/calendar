package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText

/**
 * Section heading used across Today, Festivals, Settings and the day sheet.
 * Native primary is a heading for screen readers; the English bilingual line is not.
 */
@Composable
fun SectionHeading(
    value: Copy,
    modifier: Modifier = Modifier
) {
    CopyText(
        value = value,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        secondaryStyle = MaterialTheme.typography.bodySmall,
        secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
        heading = true
    )
    Spacer(Modifier.height(6.dp))
}
