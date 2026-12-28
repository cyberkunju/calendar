package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.bharatcalendar.R
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.MonthUiState
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.time.YearMonth

/**
 * "About this month" sheet: explains the marks, how to use the calendar, any
 * review-needed dates in this month, and the data behind it.
 */
@Composable
fun MonthInfoSheet(
    month: YearMonth,
    monthState: MonthUiState,
    datasetInfo: DatasetInfo?,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val reviewNeededCount = remember(monthState.festivalsByDay) {
        monthState.festivalsByDay.values.flatten().count { it.verificationStatus == "review-needed" }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = true
        )
    ) {
        val dialogView = LocalView.current
        val isDarkPage = scheme.background.luminance() < 0.5f
        SideEffect {
            val window = (dialogView.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, dialogView)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !isDarkPage
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 720.dp)
                .padding(top = 72.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = scheme.surface,
                contentColor = scheme.onSurface,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp, bottom = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accents.ruleStrong)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.text(strings.copy.monthInfoTitle),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = scheme.onSurface
                            )
                            Text(
                                text = strings.text(strings.monthYearCopy(month)),
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_close),
                                contentDescription = strings.text(strings.copy.close),
                                tint = scheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    InfoSectionTitle(strings.text(strings.copy.monthInfoMarks))
                    LegendLine(
                        swatch = { Box(Modifier.size(8.dp).background(accents.red)) },
                        text = strings.copy.legendFestival
                    )
                    LegendLine(
                        swatch = { Box(Modifier.size(12.dp).border(1.5.dp, accents.red)) },
                        text = strings.copy.legendToday
                    )
                    LegendLine(
                        swatch = { Box(Modifier.size(12.dp).background(accents.holidayWash)) },
                        text = strings.copy.publicHoliday
                    )

                    Spacer(Modifier.height(12.dp))
                    InfoSectionTitle(strings.text(strings.copy.monthInfoHowTo))
                    TipLine("1", strings.copy.tipTapDay)
                    TipLine("2", strings.copy.tipSwipe)
                    TipLine("3", strings.copy.tipMonthTitle)

                    Spacer(Modifier.height(12.dp))
                    InfoSectionTitle(strings.text(strings.copy.monthInfoData))
                    if (reviewNeededCount > 0) {
                        Text(
                            text = strings.format(strings.copy.reviewNeededMonthNote, reviewNeededCount),
                            modifier = Modifier.padding(bottom = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = accents.red
                        )
                    }
                    if (datasetInfo != null) {
                        PrintValueRow(strings.copy.datasetIdLabel, datasetInfo.datasetId)
                        PrintValueRow(
                            strings.copy.verificationLabel,
                            strings.text(strings.verificationCopy(datasetInfo.verification))
                        )
                        PrintValueRow(
                            strings.copy.coverageDatesLabel,
                            strings.coverageCopy(datasetInfo)?.let(strings::text)
                        )
                        PrintValueRow(
                            strings.copy.referenceLocation,
                            datasetInfo.referenceLocationName
                        )
                    } else {
                        Text(
                            text = strings.text(strings.copy.loadingDataset),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = accents.rule, thickness = 0.7.dp)
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = strings.text(strings.copy.close),
                            style = MaterialTheme.typography.labelLarge,
                            color = accents.red
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoSectionTitle(text: String) {
    val accents = LocalCalendarAccents.current
    Text(
        text = text.uppercase(),
        modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            fontSize = 11.sp
        ),
        color = accents.red
    )
}

@Composable
private fun LegendLine(
    swatch: @Composable () -> Unit,
    text: Copy
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(22.dp), contentAlignment = Alignment.CenterStart) { swatch() }
        Spacer(Modifier.width(8.dp))
        Text(
            text = strings.text(text),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface
        )
    }
}

@Composable
private fun TipLine(number: String, text: Copy) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(50))
                .background(accents.holidayWash),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                color = accents.red
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = strings.text(text),
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurface
        )
    }
}
