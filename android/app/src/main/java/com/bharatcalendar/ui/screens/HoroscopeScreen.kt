package com.bharatcalendar.ui.screens

import com.bharatcalendar.R
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import com.bharatcalendar.ui.components.FitText
import com.bharatcalendar.ui.components.KeepTextScale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.data.horoscope.HoroscopeContent
import com.bharatcalendar.data.horoscope.HoroscopeError
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.RashiSign
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.ui.HoroscopeUiState
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.PrintSectionTitle
import com.bharatcalendar.ui.components.SkeletonLine
import com.bharatcalendar.ui.copy.AppCopy
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/**
 * Horoscope destination: pick a rashi, pick daily / monthly / yearly, read the
 * phalam. Text comes from the public kexhost API (English) and is machine-translated
 * into the app language when the app is in Malayalam or Gujarati.
 */
@Composable
fun HoroscopeScreen(
    state: HoroscopeUiState,
    regionId: String,
    onSelectSign: (RashiSign) -> Unit,
    onSelectPeriod: (HoroscopePeriod) -> Unit,
    onRetry: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current

    Column(modifier = Modifier.fillMaxSize()) {
        // --- rashi picker ------------------------------------------------------
        SignSelector(
            selected = state.sign,
            regionId = regionId,
            onSelect = onSelectSign
        )

        Spacer(Modifier.height(6.dp))

        // --- period tabs -------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            HoroscopePeriod.entries.forEach { period ->
                val selected = period == state.period
                val label = when (period) {
                    HoroscopePeriod.DAILY -> strings.copy.horoscopeDaily
                    HoroscopePeriod.MONTHLY -> strings.copy.horoscopeMonthly
                    HoroscopePeriod.YEARLY -> strings.copy.horoscopeYearly
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onSelectPeriod(period) }
                        )
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = strings.text(label),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) accents.red else scheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(
                        color = if (selected) accents.red else accents.rule,
                        thickness = if (selected) 2.dp else 0.6.dp
                    )
                }
            }
        }

        // --- content -----------------------------------------------------------
        when {
            state.loading -> HoroscopeSkeleton()
            state.error != null -> ErrorCard(
                title = strings.copy.horoscopeErrorTitle,
                body = errorBody(state.error, strings.copy),
                onRetry = onRetry,
                modifier = Modifier.padding(14.dp)
            )
            state.content != null -> HoroscopeContentColumn(
                content = state.content,
                state = state,
                regionId = regionId,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

private fun errorBody(error: HoroscopeError, copy: AppCopy): Copy = when (error) {
    HoroscopeError.NETWORK -> copy.horoscopeErrorBody
    HoroscopeError.SERVER -> copy.horoscopeErrorServer
    HoroscopeError.NOT_READY -> copy.horoscopeErrorNotReady
    HoroscopeError.PARSE -> copy.horoscopeErrorParse
}

private val RashiSign.iconRes: Int
    get() = when (this) {
        RashiSign.ARIES -> R.drawable.ic_zodiac_aries
        RashiSign.TAURUS -> R.drawable.ic_zodiac_taurus
        RashiSign.GEMINI -> R.drawable.ic_zodiac_gemini
        RashiSign.CANCER -> R.drawable.ic_zodiac_cancer
        RashiSign.LEO -> R.drawable.ic_zodiac_leo
        RashiSign.VIRGO -> R.drawable.ic_zodiac_virgo
        RashiSign.LIBRA -> R.drawable.ic_zodiac_libra
        RashiSign.SCORPIO -> R.drawable.ic_zodiac_scorpio
        RashiSign.SAGITTARIUS -> R.drawable.ic_zodiac_sagittarius
        RashiSign.CAPRICORN -> R.drawable.ic_zodiac_capricorn
        RashiSign.AQUARIUS -> R.drawable.ic_zodiac_aquarius
        RashiSign.PISCES -> R.drawable.ic_zodiac_pisces
    }

/** The chosen sign as one large button; tapping it shows all twelve. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignSelector(
    selected: RashiSign,
    regionId: String,
    onSelect: (RashiSign) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    var choosing by rememberSaveable { mutableStateOf(false) }
    fun name(sign: RashiSign) =
        if (strings.mode == AppLanguageMode.ENGLISH) sign.englishName else sign.nativeName(regionId)
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .padding(top = 10.dp)
            .heightIn(min = 60.dp)
            .clip(shape)
            .border(1.5.dp, accents.ruleStrong, shape)
            .clickable(role = Role.Button) { choosing = true }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = selected.iconRes),
            contentDescription = null,
            tint = accents.red,
            modifier = Modifier.size(32.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = name(selected),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = strings.headingFont,
                fontWeight = FontWeight.Bold
            ),
            color = scheme.onSurface,
            maxLines = 1
        )
        Text(
            text = strings.text(strings.copy.changeSign),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = accents.red,
            maxLines = 1
        )
        Spacer(Modifier.width(4.dp))
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_down),
            contentDescription = null,
            tint = accents.red,
            modifier = Modifier.size(18.dp)
        )
    }

    if (choosing) {
        val appDensity = LocalDensity.current
        ModalBottomSheet(
            onDismissRequest = { choosing = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = scheme.surface
        ) {
            KeepTextScale(appDensity) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 24.dp)
                        .selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.text(strings.copy.horoscopeChooseSign),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = scheme.onSurface
                    )
                    RashiSign.entries.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { sign ->
                                val isSelected = sign == selected
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 76.dp)
                                        .clip(shape)
                                        .background(
                                            if (isSelected) accents.masthead else scheme.surfaceContainerHigh
                                        )
                                        .selectable(selected = isSelected, role = Role.RadioButton) {
                                            choosing = false
                                            onSelect(sign)
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = sign.iconRes),
                                        contentDescription = null,
                                        tint = if (isSelected) accents.onMasthead else accents.red,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    FitText(
                                        text = name(sign),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        ),
                                        color = if (isSelected) accents.onMasthead else scheme.onSurface,
                                        modifier = Modifier.fillMaxWidth(),
                                        minFontSize = 10.sp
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HoroscopeContentColumn(
    content: HoroscopeContent,
    state: HoroscopeUiState,
    regionId: String,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val rashiName = if (strings.mode == AppLanguageMode.ENGLISH) {
        content.sign.englishName
    } else {
        content.sign.nativeName(regionId)
    }
    val isEnglish = state.language == AppLanguageMode.ENGLISH

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 10.dp, bottom = 28.dp)
    ) {
        // Heading: the rashi's own zodiac sign +
        // native rashi name + date label (wraps cleanly on narrow screens).
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = content.sign.iconRes),
                contentDescription = null,
                tint = accents.red,
                modifier = Modifier.padding(end = 4.dp).size(46.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = rashiName,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = strings.headingFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (content.dateLabel.isNotBlank()) {
                        Text(
                            text = content.dateLabel,
                            modifier = Modifier.padding(bottom = 4.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.red,
                            maxLines = 2
                        )
                    }
                }
                if (content.rashiLine.isNotBlank()) {
                    Text(
                        text = content.rashiLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        if (state.translating) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = accents.red
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = strings.text(strings.copy.horoscopeTranslating),
                    style = MaterialTheme.typography.labelSmall,
                    color = accents.red
                )
            }
        } else if (!isEnglish && content.partialTranslation) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.text(strings.copy.horoscopePartialTranslation),
                style = MaterialTheme.typography.labelSmall,
                color = accents.red
            )
        } else if (!isEnglish && !content.translated) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.text(strings.copy.horoscopeEnglishFallback),
                style = MaterialTheme.typography.labelSmall,
                color = accents.red
            )
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = accents.red, thickness = 2.dp)
        Spacer(Modifier.height(4.dp))

        // Sections
        content.sections.forEach { section ->
            Spacer(Modifier.height(10.dp))
            PrintSectionTitle(sectionTitle(section.key, strings.copy))
            Text(
                text = section.body,
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = scheme.onSurface
            )
        }

        // Tarot (daily)
        if (content.period == HoroscopePeriod.DAILY && !content.tarotBody.isNullOrBlank()) {
            Spacer(Modifier.height(14.dp))
            PrintSectionTitle(strings.copy.horoscopeTarot)
            if (!content.tarotCard.isNullOrBlank()) {
                Text(
                    text = content.tarotCard,
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accents.red
                )
            }
            Text(
                text = content.tarotBody,
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = scheme.onSurface
            )
            TarotSub(strings.copy.horoscopeTarotCareer, content.tarotCareer)
            TarotSub(strings.copy.horoscopeTarotLove, content.tarotLove)
            TarotSub(strings.copy.horoscopeTarotHealth, content.tarotHealth)
        }

        // Today at a glance (daily)
        if (content.period == HoroscopePeriod.DAILY &&
            (content.luckyColour != null || content.luckyNumber != null)
        ) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                content.luckyColour?.let { colour ->
                    GlanceChip(
                        label = strings.text(strings.copy.horoscopeLuckyColour),
                        value = colour,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
                content.luckyNumber?.let { number ->
                    GlanceChip(
                        label = strings.text(strings.copy.horoscopeLuckyNumber),
                        value = number.toString(),
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = accents.rule, thickness = 0.7.dp)
        Spacer(Modifier.height(6.dp))
        val sourceCopy = if (!isEnglish && (content.translated || content.partialTranslation)) {
            strings.copy.horoscopeSource
        } else {
            strings.copy.horoscopeSourceEnglish
        }
        Text(
            text = buildString {
                append(strings.text(sourceCopy))
                if (content.offline) {
                    append(" · ")
                    append(strings.text(strings.copy.horoscopeOffline))
                }
            },
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TarotSub(label: Copy, body: String?) {
    if (body.isNullOrBlank()) return
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = strings.text(label).uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = accents.red
        )
        Text(
            text = body,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = scheme.onSurface
        )
    }
}

@Composable
private fun GlanceChip(label: String, value: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accents.holidayWash)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = accents.red
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = scheme.onSurface
        )
    }
}

@Composable
private fun HoroscopeSkeleton() {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics {
                contentDescription = strings.text(strings.copy.horoscopeLoading)
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SkeletonLine(widthFraction = 0.45f, height = 26.dp)
        SkeletonLine(widthFraction = 0.7f, height = 14.dp)
        Spacer(Modifier.height(6.dp))
        repeat(3) {
            SkeletonLine(widthFraction = 0.35f, height = 18.dp)
            SkeletonLine(widthFraction = 1f, height = 12.dp)
            SkeletonLine(widthFraction = 0.95f, height = 12.dp)
            SkeletonLine(widthFraction = 0.8f, height = 12.dp)
            Spacer(Modifier.height(4.dp))
        }
    }
}

private fun sectionTitle(key: String, copy: AppCopy): Copy = when (key) {
    "positive" -> copy.horoscopePositive
    "negative" -> copy.horoscopeNegative
    "career" -> copy.horoscopeCareer
    "love" -> copy.horoscopeLove
    "health" -> copy.horoscopeHealth
    "general" -> copy.horoscopeGeneral
    "finance" -> copy.horoscopeFinance
    "family" -> copy.horoscopeFamily
    "advice" -> copy.horoscopeAdvice
    "business" -> copy.horoscopeBusiness
    "property" -> copy.horoscopeProperty
    "education" -> copy.horoscopeEducation
    "marriage" -> copy.horoscopeMarriage
    "remedies" -> copy.horoscopeRemedies
    else -> Copy(key.replaceFirstChar { it.uppercase() }, key.replaceFirstChar { it.uppercase() })
}
