package com.bharatcalendar.ui.screens

import com.bharatcalendar.model.UserEvent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.DayLeaf
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.QuietButton
import com.bharatcalendar.ui.components.TodaySkeleton
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.util.sharePlainText
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Today as a full day leaf, or a countdown before the edition year begins. */
@Composable
fun TodayScreen(
    todayState: TodayUiState,
    datasetInfo: DatasetInfo?,
    onOpenDay: (LocalDate) -> Unit,
    onViewMonth: () -> Unit,
    onRetry: () -> Unit,
    events: List<UserEvent> = emptyList(),
    onAddEvent: (() -> Unit)? = null,
    onEditEvent: (UserEvent) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val day = todayState.day

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 24.dp)
    ) {
        when {
            todayState.loading -> TodaySkeleton()
            todayState.error != null -> ErrorCard(
                title = strings.copy.errorTodayTitle,
                body = strings.copy.errorCalendarBody,
                onRetry = onRetry
            )
            todayState.outOfRange || day == null -> OutsideEdition(todayState.date, onViewMonth)
            else -> DayLeaf(
                date = todayState.date,
                day = day,
                festivals = todayState.festivals,
                datasetInfo = datasetInfo,
                events = events,
                onAddEvent = onAddEvent,
                onEditEvent = onEditEvent,
                onShare = {
                    sharePlainText(
                        context = context,
                        text = strings.shareText(todayState.date, day, todayState.festivals),
                        chooserTitle = strings.text(strings.copy.shareWith)
                    )
                }
            )
        }
    }
}

@Composable
private fun OutsideEdition(date: LocalDate, onViewMonth: () -> Unit) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val daysToGo = ChronoUnit.DAYS.between(date, CalendarCoverage.start).toInt()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = scheme.onSurface
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = "${strings.monthName(date.monthValue)} ${date.year}",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                    color = scheme.onSurface
                )
                Text(
                    text = strings.text(strings.weekdayCopy(date)),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = LocalCalendarAccents.current.ruleStrong, thickness = 1.dp)
        Spacer(Modifier.height(16.dp))
        Text(
            text = when {
                daysToGo == 1 -> strings.text(strings.copy.beginsTomorrow)
                daysToGo > 1 -> strings.format(strings.copy.beginsInDays, daysToGo)
                else -> strings.text(strings.copy.editionEnded)
            },
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurface
        )
        Spacer(Modifier.height(16.dp))
        if (daysToGo > 0) {
            QuietButton(
                text = strings.text(strings.copy.openJanuary),
                onClick = onViewMonth,
                chevron = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
