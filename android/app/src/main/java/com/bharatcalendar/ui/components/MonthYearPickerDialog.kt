package com.bharatcalendar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.YearMonth

/**
 * Month + year picker dialog opened from the calendar header.
 *
 * The year range is clamped to the dataset coverage, so users cannot wander into
 * months the app cannot honestly answer for. Month cells are radio-semantics
 * selectables with at least 48dp targets and wrapping labels.
 */
@Composable
fun MonthYearPickerDialog(
    initialMonth: YearMonth,
    yearRange: IntRange,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val safeRange = if (yearRange.isEmpty()) initialMonth.year..initialMonth.year else yearRange
    var year by rememberSaveable { mutableIntStateOf(initialMonth.year.coerceIn(safeRange.first, safeRange.last)) }
    var monthValue by rememberSaveable { mutableIntStateOf(initialMonth.monthValue) }
    val scheme = MaterialTheme.colorScheme
    val appDensity = LocalDensity.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        shape = RectangleShape,
        tonalElevation = 0.dp,
        titleContentColor = scheme.onSurface,
        textContentColor = scheme.onSurfaceVariant,
        title = {
            KeepTextScale(appDensity) {
            CopyText(
                value = strings.copy.monthPickerTitle,
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant,
                heading = true
            )
            }
        },
        text = {
            KeepTextScale(appDensity) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (year > safeRange.first) year -= 1 },
                        enabled = year > safeRange.first,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_left_art),
                            contentDescription = strings.text(strings.copy.previousYear),
                            tint = if (year > safeRange.first) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = year.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = scheme.onSurface,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                        CopyText(
                            value = strings.copy.yearLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            secondaryStyle = MaterialTheme.typography.labelSmall,
                            secondaryColor = scheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    IconButton(
                        onClick = { if (year < safeRange.last) year += 1 },
                        enabled = year < safeRange.last,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_chevron_right_art),
                            contentDescription = strings.text(strings.copy.nextYear),
                            tint = if (year < safeRange.last) scheme.onSurface else scheme.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                for (row in 0 until 6) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (column in 0 until 2) {
                            val value = row * 2 + column + 1
                            MonthChoice(
                                monthValue = value,
                                selected = value == monthValue,
                                onClick = { monthValue = value },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSelect(YearMonth.of(year, monthValue)) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                KeepTextScale(appDensity) { Text(strings.text(strings.copy.select)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                KeepTextScale(appDensity) { Text(strings.text(strings.copy.cancel)) }
            }
        }
    )
}

@Composable
private fun MonthChoice(
    monthValue: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = LocalIndication.current
            ),
        shape = MaterialTheme.shapes.small,
        color = if (selected) accents.masthead else scheme.surface,
        contentColor = if (selected) accents.onMasthead else scheme.onSurface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accents.masthead else scheme.outlineVariant.copy(alpha = 0.8f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FitText(
                text = strings.monthName(monthValue),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected) accents.onMasthead else scheme.onSurface,
                textAlign = TextAlign.Start,
                minFontSize = 11.sp
            )
            if (selected) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = null,
                    tint = accents.onMasthead,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

