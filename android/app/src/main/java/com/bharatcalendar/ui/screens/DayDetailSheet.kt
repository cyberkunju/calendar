package com.bharatcalendar.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.DayDetailUiState
import com.bharatcalendar.ui.components.FestivalDetailItem
import com.bharatcalendar.ui.components.HolidayBadge
import com.bharatcalendar.ui.components.PanchangRows
import com.bharatcalendar.ui.components.QuietNote
import com.bharatcalendar.ui.components.SectionHeading
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.util.sharePlainText
import java.time.YearMonth

/**
 * Day detail bottom sheet: full civil date, traditional date, weekday, panchang rows,
 * festivals with reviewed descriptions, public-holiday marker, favourite star, share via
 * the Android Sharesheet and an honest data-status footer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    state: DayDetailUiState,
    datasetInfo: DatasetInfo?,
    onDismiss: () -> Unit,
    onToggleFavourite: () -> Unit,
    onViewMonth: (YearMonth) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val date = state.date
    val day = state.day
    val festivals = state.festivals
    val traditional = strings.traditionalDateCopy(day)
    val panchang = strings.panchangCopy(day)
    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val locationName = datasetInfo?.referenceLocationName
    val favouriteDescription = strings.text(
        if (state.isFavorite) strings.copy.removeFavourite else strings.copy.addFavourite
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = scheme.surface,
        contentColor = scheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                CopyText(
                    value = strings.gregorianDateCopy(date),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onSurface,
                    secondaryStyle = MaterialTheme.typography.bodyMedium,
                    secondaryColor = scheme.onSurfaceVariant,
                    heading = true
                )
                IconToggleButton(
                    checked = state.isFavorite,
                    onCheckedChange = { onToggleFavourite() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (state.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = favouriteDescription,
                        tint = if (state.isFavorite) accents.favourite else scheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheme.surfaceContainerHigh,
                    contentColor = scheme.onSurface
                ) {
                    Text(
                        text = "${strings.text(strings.copy.weekdayLabel)}: " +
                            strings.text(strings.weekdayCopy(date)),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                        maxLines = 1
                    )
                }
                if (isHoliday) {
                    HolidayBadge()
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    CopyText(
                        value = strings.copy.traditionalDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSecondaryContainer,
                        secondaryStyle = MaterialTheme.typography.labelSmall,
                        secondaryColor = scheme.onSecondaryContainer
                    )
                    Spacer(Modifier.height(2.dp))
                    CopyText(
                        value = traditional ?: strings.copy.unavailable,
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onSecondaryContainer,
                        secondaryStyle = MaterialTheme.typography.bodyMedium,
                        secondaryColor = scheme.onSecondaryContainer
                    )
                }
            }

            SectionHeading(strings.copy.panchang)
            PanchangRows(panchang = panchang)

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

            SectionHeading(strings.copy.navFestivals)
            if (festivals.isEmpty()) {
                QuietNote(strings.copy.noFestivalOnDay)
            } else {
                festivals.forEachIndexed { index, festival ->
                    FestivalDetailItem(
                        festival = festival,
                        showDivider = index < festivals.lastIndex
                    )
                }
            }

            HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.6f))

            val statusCopy = strings.dataStatusCopy(day?.dataStatus)
            Text(
                text = strings.format(strings.copy.dayDataStatus, strings.text(statusCopy)),
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
            Text(
                text = if (locationName != null) {
                    strings.format(strings.copy.panchangFootnote, locationName)
                } else {
                    strings.text(strings.copy.aboutCalculated)
                },
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )

            OutlinedButton(
                onClick = {
                    sharePlainText(
                        context = context,
                        text = strings.shareText(date, day, festivals),
                        chooserTitle = strings.text(strings.copy.shareWith)
                    )
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                CopyText(
                    value = strings.copy.share,
                    style = MaterialTheme.typography.labelLarge,
                    color = LocalContentColor.current,
                    secondaryStyle = MaterialTheme.typography.labelSmall,
                    secondaryColor = LocalContentColor.current
                )
            }
            TextButton(
                onClick = { onViewMonth(YearMonth.from(date)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.text(strings.copy.viewMonth))
            }
        }
    }
}
