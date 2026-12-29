package com.bharatcalendar.ui.screens

import com.bharatcalendar.model.UserEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.bharatcalendar.R
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.DayDetailUiState
import com.bharatcalendar.ui.components.DayLeaf
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.KeepTextScale
import com.bharatcalendar.ui.components.QuietButton
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.util.sharePlainText
import java.time.YearMonth

/**
 * Day details rising from the bottom over the month. It always ends at the screen
 * edge, so nothing spills behind the system buttons; the rest scrolls inside.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    state: DayDetailUiState,
    datasetInfo: DatasetInfo?,
    onDismiss: () -> Unit,
    onToggleFavourite: () -> Unit,
    onViewMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit = {},
    events: List<UserEvent> = emptyList(),
    onAddEvent: (() -> Unit)? = null,
    onEditEvent: (UserEvent) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val date = state.date
    val day = state.day
    val appDensity = LocalDensity.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = scheme.surfaceContainerLow,
        dragHandle = {
            Box(Modifier.fillMaxWidth()) {
                BottomSheetDefaults.DragHandle(Modifier.align(Alignment.Center))
                // A visible way out for those who do not swipe sheets down.
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_close),
                        contentDescription = strings.text(strings.copy.back),
                        tint = scheme.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    ) {
        KeepTextScale(appDensity) {
            // Leaves the month's header in view behind the sheet.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                when {
                    state.error != null -> ErrorCard(
                        title = strings.copy.errorCalendarTitle,
                        body = strings.copy.errorCalendarBody,
                        onRetry = onRetry
                    )
                    day == null -> EmptyStateCard(
                        title = strings.copy.noDataForMonth,
                        body = strings.copy.aboutCoverage,
                        actionLabel = strings.copy.viewMonth,
                        onAction = { onViewMonth(YearMonth.from(date)) }
                    )
                    else -> {
                        DayLeaf(
                            date = date,
                            day = day,
                            festivals = state.festivals,
                            datasetInfo = datasetInfo,
                            isFavorite = state.isFavorite,
                            onToggleFavourite = onToggleFavourite,
                            events = events,
                            onAddEvent = onAddEvent,
                            onEditEvent = onEditEvent,
                            onShare = {
                                sharePlainText(
                                    context = context,
                                    text = strings.shareText(date, day, state.festivals),
                                    chooserTitle = strings.text(strings.copy.shareWith)
                                )
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                        QuietButton(
                            text = strings.text(strings.copy.viewMonth),
                            onClick = { onViewMonth(YearMonth.from(date)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
