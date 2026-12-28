package com.bharatcalendar.ui.screens

import com.bharatcalendar.model.AppLanguageMode
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.bharatcalendar.R
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.ui.DayDetailUiState
import com.bharatcalendar.ui.components.EmptyStateCard
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.FitText
import com.bharatcalendar.ui.components.KeepTextScale
import com.bharatcalendar.ui.components.PrintFestivalItem
import com.bharatcalendar.ui.components.PrintSectionTitle
import com.bharatcalendar.ui.components.PrintValueRow
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import com.bharatcalendar.ui.util.sharePlainText
import java.time.YearMonth

/**
 * Full-screen day page, not a floating bottom sheet.
 *
 * The layout follows a printed day leaf: red masthead, large civil day, traditional
 * date, ruled panchang/timing tables, then the observances. It deliberately shows
 * only values present in the verified dataset; missing values are omitted rather than
 * filled with invented placeholders.
 */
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
    val festivals = state.festivals
    val traditional = strings.traditionalDateCopy(day)
    val panchang = strings.panchangCopy(day)
    val monthYear = strings.monthYearCopy(YearMonth.from(date))
    val locationName = datasetInfo?.referenceLocationName
    val isHoliday = day?.isHoliday == true || festivals.any { it.isPublicHoliday }
    val favouriteDescription = strings.text(
        if (state.isFavorite) strings.copy.removeFavourite else strings.copy.addFavourite
    )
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
            // The dialog is a separate window: the activity's system-bar appearance does
            // not apply here. The day page has a vermilion masthead in both themes, so
            // its status-bar icons must be light (white), and the navigation icons must
            // follow the page theme.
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
                    // Vermilion page header.
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accents.masthead)
                            .statusBarsPadding()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            .height(58.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = strings.text(strings.copy.back),
                                tint = accents.onMasthead
                            )
                        }
                        FitText(
                            text = strings.text(strings.copy.dayDetails),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = accents.onMasthead,
                            textAlign = TextAlign.Start,
                            minFontSize = 12.sp
                        )
                        if (day != null && state.error == null) {
                            IconButton(
                                onClick = {
                                    sharePlainText(
                                        context = context,
                                        text = strings.shareText(date, day, festivals),
                                        chooserTitle = strings.text(strings.copy.shareWith)
                                    )
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_share_art),
                                    contentDescription = strings.text(strings.copy.share),
                                    tint = Color.Unspecified
                                )
                            }
                            IconToggleButton(
                                checked = state.isFavorite,
                                onCheckedChange = { onToggleFavourite() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (state.isFavorite) R.drawable.ic_star_filled_art else R.drawable.ic_star_outline_art
                                    ),
                                    contentDescription = favouriteDescription,
                                    tint = Color.Unspecified
                                )
                            }
                        }
                    }
                    HorizontalDivider(
                        color = accents.mastheadRule,
                        thickness = 2.dp
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            // Inset the scroll viewport above the system navigation bar so
                            // content never scrolls underneath the 3-button glyphs.
                            .navigationBarsPadding()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp)
                            .padding(bottom = 28.dp)
                    ) {
                        Spacer(Modifier.height(14.dp))
                        when {
                            state.error != null -> {
                                ErrorCard(
                                    title = strings.copy.errorCalendarTitle,
                                    body = strings.copy.errorCalendarBody,
                                        onRetry = onRetry
                                )
                            }
                            day == null -> {
                                EmptyStateCard(
                                    title = strings.copy.noDataForMonth,
                                    body = strings.copy.aboutCoverage,
                                    actionLabel = strings.copy.viewMonth,
                                    onAction = { onViewMonth(YearMonth.from(date)) }
                                )
                            }
                            else -> {
                                DayMasthead(
                                    day = day,
                                    festivals = festivals,
                                    date = date,
                                    traditional = traditional,
                                    monthYear = monthYear,
                                    isHoliday = isHoliday
                                )

                                Spacer(Modifier.height(14.dp))
                                PrintSectionTitle(strings.copy.panchang)
                                PrintValueRow(strings.copy.tithi, panchang?.tithi?.let(strings::text))
                                PrintValueRow(strings.copy.paksha, panchang?.paksha?.let(strings::text))
                                PrintValueRow(strings.copy.nakshatra, panchang?.nakshatra?.let(strings::text))
                                Text(
                                    text = strings.text(strings.copy.atSunrise),
                                    modifier = Modifier.padding(top = 5.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )

                                Spacer(Modifier.height(16.dp))
                                PrintSectionTitle(strings.copy.sunriseSunsetSection)
                                PrintValueRow(strings.copy.sunrise, AppStrings.sunTime(day.sunrise))
                                PrintValueRow(strings.copy.sunset, AppStrings.sunTime(day.sunset))
                                PrintValueRow(
                                    strings.copy.rahukalam,
                                    strings.timeRange(day.rahukalamStart, day.rahukalamEnd)
                                )
                                PrintValueRow(
                                    strings.copy.gulikakalam,
                                    strings.timeRange(day.gulikakalamStart, day.gulikakalamEnd)
                                )
                                PrintValueRow(
                                    strings.copy.yamagandam,
                                    strings.timeRange(day.yamagandamStart, day.yamagandamEnd)
                                )
                                if (locationName != null) {
                                    Text(
                                        text = strings.format(strings.copy.sunriseSunsetReference, strings.text(strings.locationCopy(locationName))),
                                        modifier = Modifier.padding(top = 6.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = scheme.onSurfaceVariant
                                    )
                                }

                                Spacer(Modifier.height(18.dp))
                                PrintSectionTitle(strings.copy.specialObservances)
                                if (festivals.isEmpty()) {
                                    Text(
                                        text = strings.text(strings.copy.noFestivalOnDay),
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = scheme.onSurfaceVariant
                                    )
                                } else {
                                    festivals.forEachIndexed { index, festival ->
                                        PrintFestivalItem(
                                            festival = festival,
                                            showDivider = index < festivals.lastIndex
                                        )
                                    }
                                }

                                Spacer(Modifier.height(18.dp))
                                HorizontalDivider(color = accents.rule, thickness = 0.8.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = strings.format(
                                        strings.copy.dayDataStatus,
                                        strings.text(strings.dataStatusCopy(day.dataStatus))
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )
                                if (locationName != null) {
                                    Text(
                                        text = strings.format(strings.copy.panchangFootnote, strings.text(strings.locationCopy(locationName))),
                                        modifier = Modifier.padding(top = 3.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 15.sp),
                                        color = scheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                TextButton(
                                    onClick = { onViewMonth(YearMonth.from(date)) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.text(strings.copy.viewMonth).uppercase(),
                                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp),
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

@Composable
private fun DayMasthead(
    day: com.bharatcalendar.data.local.DayEntity?,
    festivals: List<FestivalEntity>,
    date: java.time.LocalDate,
    traditional: Copy?,
    monthYear: Copy,
    isHoliday: Boolean
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = accents.red,
                maxLines = 1
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f).padding(bottom = 6.dp)) {
                Text(
                    text = strings.text(monthYear),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = strings.headingFont
                    ),
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (strings.mode != AppLanguageMode.ENGLISH) {
                    Text(
                        text = strings.englishMonth(date.monthValue).uppercase() + " " + date.year,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = accents.red,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(2.dp))
                CopyText(
                    value = strings.weekdayCopy(date),
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        Spacer(Modifier.height(8.dp))
        if (traditional != null) {
            Text(
                text = strings.text(strings.copy.traditionalDate).uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                color = accents.red
            )
            CopyText(
                value = traditional,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = strings.headingFont,
                    fontWeight = FontWeight.Bold
                ),
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodyMedium,
                secondaryColor = scheme.onSurfaceVariant
            )
        }
        if (festivals.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            festivals.forEach { festival ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .background(accents.red)
                    )
                    Spacer(Modifier.width(7.dp))
                    CopyText(
                        value = strings.festivalName(festival),
                        style = MaterialTheme.typography.titleSmall,
                        color = accents.red,
                        secondaryStyle = MaterialTheme.typography.bodySmall,
                        secondaryColor = accents.red
                    )
                    if (festival.isPublicHoliday) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.text(strings.copy.publicHoliday).uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = accents.onMasthead,
                            modifier = Modifier.background(accents.masthead).padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        } else if (isHoliday) {
            Text(
                text = strings.text(strings.copy.publicHoliday),
                style = MaterialTheme.typography.labelMedium,
                color = accents.red
            )
        }
    }
}



