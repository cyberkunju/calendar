package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/** The mark that means "something of mine", in the month table and in lists. */
@Composable
fun EventMark(modifier: Modifier = Modifier) {
    Box(modifier.width(16.dp).height(3.dp).background(MaterialTheme.colorScheme.onSurface))
}

/** One of the user's events, in ink so it never reads as a festival. */
@Composable
fun EventRow(event: UserEvent, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClickLabel = strings.text(strings.copy.editEvent),
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier.heightIn(min = 52.dp).padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EventMark()
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                val time = strings.inOrder(event.minuteOfDay?.let(AppStrings::clockTime))
                val note = if (event.remind) strings.text(strings.copy.reminderOn) else null
                listOfNotNull(time, note).joinToString(", ").takeIf { it.isNotEmpty() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
        HorizontalDivider(color = LocalCalendarAccents.current.rule, thickness = 1.dp)
    }
}
