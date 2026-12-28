package com.bharatcalendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings

/**
 * Non-blocking banner for view-model errors (seed import failure, database read
 * failure). Dismissible, with the technical message kept small; it never covers the
 * content or blocks interaction.
 */
@Composable
fun GlobalErrorBanner(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    if (message.isNullOrBlank()) return
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        color = scheme.errorContainer,
        contentColor = scheme.onErrorContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_error_outline),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                CopyText(
                    value = strings.copy.dataUnavailable,
                    style = MaterialTheme.typography.titleSmall,
                    color = scheme.onErrorContainer,
                    secondaryStyle = MaterialTheme.typography.labelSmall,
                    secondaryColor = scheme.onErrorContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onErrorContainer,
                    maxLines = 3
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = strings.text(strings.copy.dismiss),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Calm in-screen error card with an explanation and an honest Retry action backed by
 * `CalendarViewModel.retry()`.
 */
@Composable
fun ErrorCard(
    title: Copy,
    modifier: Modifier = Modifier,
    body: Copy? = null,
    technicalDetail: String? = null,
    onRetry: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.large,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_error_outline),
                    contentDescription = null,
                    tint = scheme.error,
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
            if (!technicalDetail.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = technicalDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            if (onRetry != null || onDismiss != null) {
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (onRetry != null) {
                        FilledTonalButton(onClick = onRetry) {
                            Text(strings.text(strings.copy.retry))
                        }
                    }
                    if (onDismiss != null) {
                        TextButton(onClick = onDismiss) {
                            Text(strings.text(strings.copy.dismiss))
                        }
                    }
                }
            }
        }
    }
}
