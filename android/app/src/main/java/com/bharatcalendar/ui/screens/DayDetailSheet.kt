package com.bharatcalendar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.bharatcalendar.R
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.DayDetailUiState
import com.bharatcalendar.ui.components.DayLeaf
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.KeepTextScale
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.util.sharePlainText
import java.time.YearMonth

/** Full-screen day page: a labelled Back button and the day leaf. */
@Composable
fun DayDetailSheet(
    state: DayDetailUiState,
    datasetInfo: DatasetInfo?,
    onDismiss: () -> Unit,
    onToggleFavourite: () -> Unit,
    onViewMonth: (YearMonth) -> Unit,
    onRetry: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val context = LocalContext.current
    val date = state.date
    val day = state.day
    val appDensity = LocalDensity.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false
        )
    ) {
        KeepTextScale(appDensity) {
            // The dialog is its own window, so set its system-bar icons here: light
            // over the red band, and following the theme at the bottom.
            val dialogView = LocalView.current
            val isDarkPage = scheme.background.luminance() < 0.5f
            SideEffect {
                val window = (dialogView.parent as? DialogWindowProvider)?.window ?: return@SideEffect
                val controller = WindowCompat.getInsetsController(window, dialogView)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !isDarkPage
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = scheme.surface,
                contentColor = scheme.onSurface
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accents.masthead)
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(role = Role.Button, onClick = onDismiss)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = null,
                                tint = accents.onMasthead,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = strings.text(strings.copy.back),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = accents.onMasthead
                            )
                        }
                    }
                    HorizontalDivider(color = accents.mastheadRule, thickness = 3.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .navigationBarsPadding()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                            .padding(top = 10.dp, bottom = 28.dp)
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
                                    onShare = {
                                        sharePlainText(
                                            context = context,
                                            text = strings.shareText(date, day, state.festivals),
                                            chooserTitle = strings.text(strings.copy.shareWith)
                                        )
                                    }
                                )
                                Spacer(Modifier.height(12.dp))
                                TextButton(
                                    onClick = { onViewMonth(YearMonth.from(date)) },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                ) {
                                    Text(
                                        text = strings.text(strings.copy.viewMonth),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = accents.red
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
