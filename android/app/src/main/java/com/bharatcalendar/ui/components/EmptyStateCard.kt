package com.bharatcalendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                CopyText(
                    value = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant,
                    heading = true
                )
            }
            if (body != null) {
                Spacer(Modifier.height(10.dp))
                CopyText(
                    value = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = onAction,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = strings.text(actionLabel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
