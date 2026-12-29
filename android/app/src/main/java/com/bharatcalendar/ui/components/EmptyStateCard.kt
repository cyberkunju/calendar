package com.bharatcalendar.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings

/**
 * Calm empty/out-of-range state: what happened, the dataset range when known, and the
 * one action that makes sense (usually "go to today"). No fake content is shown.
 */
@Composable
fun EmptyStateCard(
    title: Copy,
    modifier: Modifier = Modifier,
    body: Copy? = null,
    actionLabel: Copy? = null,
    onAction: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        CopyText(
            value = title,
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurface,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = scheme.onSurfaceVariant,
            heading = true
        )
        if (body != null) {
            Spacer(Modifier.height(8.dp))
            CopyText(
                value = body,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            QuietButton(text = strings.text(actionLabel), onClick = onAction)
        }
    }
}
