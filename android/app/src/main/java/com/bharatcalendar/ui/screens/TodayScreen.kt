package com.bharatcalendar.ui.screens

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import com.bharatcalendar.R
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.TodayUiState
import com.bharatcalendar.ui.components.DayLeaf
import com.bharatcalendar.ui.components.ErrorCard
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
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val day = todayState.day

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = 28.dp)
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
    val accents = LocalCalendarAccents.current
    val daysToGo = ChronoUnit.DAYS.between(date, CalendarCoverage.start).toInt()
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = strings.text(strings.weekdayCopy(date)),
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurfaceVariant
        )
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 110.sp,
                lineHeight = 120.sp
            ),
            color = accents.red
        )
        Text(
            text = "${strings.monthName(date.monthValue)} ${date.year}",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = strings.headingFont,
                fontWeight = FontWeight.Bold
            ),
            color = scheme.onSurface
        )
        Spacer(Modifier.height(28.dp))
        Text(
            text = when {
                daysToGo == 1 -> strings.text(strings.copy.beginsTomorrow)
                daysToGo > 1 -> strings.format(strings.copy.beginsInDays, daysToGo)
                else -> strings.text(strings.copy.editionEnded)
            },
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, lineHeight = 28.sp),
            color = scheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        if (daysToGo > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accents.masthead)
                    .clickable(role = Role.Button, onClick = onViewMonth),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = strings.text(strings.copy.openJanuary),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = accents.onMasthead
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = accents.onMasthead,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
