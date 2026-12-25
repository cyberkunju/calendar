package com.bharatcalendar.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import com.bharatcalendar.ui.components.ErrorCard
import com.bharatcalendar.ui.components.PrintSectionTitle
import com.bharatcalendar.ui.components.PrintValueRow
import com.bharatcalendar.ui.components.SkeletonLine
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents
import java.util.Locale

/**
 * Colophon/settings page: printed form controls, ruled dataset facts, no cards.
 * Only controls that actually work are shown.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    datasetInfo: DatasetInfo?,
    onLanguageModeChange: (AppLanguageMode) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTextSizeChange: (TextSizeOption) -> Unit,
    datasetInfoError: String? = null,
    onRetry: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        SettingsSection(title = strings.copy.languageSection) {
            ChoiceRow(
                value = strings.copy.languageNativeOption,
                selected = settings.languageMode == AppLanguageMode.NATIVE,
                onClick = { onLanguageModeChange(AppLanguageMode.NATIVE) }
            )
            ChoiceRow(
                value = strings.copy.languageEnglishOption,
                selected = settings.languageMode == AppLanguageMode.ENGLISH,
                onClick = { onLanguageModeChange(AppLanguageMode.ENGLISH) }
            )
            ChoiceRow(
                value = strings.copy.languageBilingualOption,
                selected = settings.languageMode == AppLanguageMode.BILINGUAL,
                onClick = { onLanguageModeChange(AppLanguageMode.BILINGUAL) },
                showDivider = false
            )
        }

        SettingsSection(title = strings.copy.themeSection) {
            ChoiceRow(
                value = strings.copy.themeSystem,
                selected = settings.themeMode == ThemeMode.SYSTEM,
                onClick = { onThemeModeChange(ThemeMode.SYSTEM) }
            )
            ChoiceRow(
                value = strings.copy.themeLight,
                selected = settings.themeMode == ThemeMode.LIGHT,
                onClick = { onThemeModeChange(ThemeMode.LIGHT) }
            )
            ChoiceRow(
                value = strings.copy.themeDark,
                selected = settings.themeMode == ThemeMode.DARK,
                onClick = { onThemeModeChange(ThemeMode.DARK) },
                showDivider = false
            )
        }

        SettingsSection(title = strings.copy.textSizeSection) {
            ChoiceRow(
                value = strings.copy.textNormal,
                selected = settings.textSize == TextSizeOption.NORMAL,
                onClick = { onTextSizeChange(TextSizeOption.NORMAL) }
            )
            ChoiceRow(
                value = strings.copy.textLarge,
                selected = settings.textSize == TextSizeOption.LARGE,
                onClick = { onTextSizeChange(TextSizeOption.LARGE) }
            )
            ChoiceRow(
                value = strings.copy.textExtraLarge,
                selected = settings.textSize == TextSizeOption.EXTRA_LARGE,
                onClick = { onTextSizeChange(TextSizeOption.EXTRA_LARGE) },
                showDivider = false
            )
        }

        PrintSectionTitle(strings.copy.datasetSection)
        if (datasetInfo == null && datasetInfoError != null) {
            ErrorCard(
                title = strings.copy.errorCalendarTitle,
                body = strings.copy.errorCalendarBody,
                technicalDetail = datasetInfoError,
                onRetry = onRetry,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else if (datasetInfo == null) {
            Column(
                modifier = Modifier.padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CopyText(
                    value = strings.copy.loadingDataset,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    secondaryStyle = MaterialTheme.typography.bodySmall,
                    secondaryColor = scheme.onSurfaceVariant
                )
                SkeletonLine(widthFraction = 0.7f)
                SkeletonLine(widthFraction = 0.45f)
            }
        } else {
            val coverage = strings.coverageCopy(datasetInfo)
            val generated = strings.generatedCopy(datasetInfo)
            val contents = remember(strings, datasetInfo) { contentsCopy(datasetInfo, strings) }
            PrintValueRow(strings.copy.datasetIdLabel, datasetInfo.datasetId)
            PrintValueRow(
                strings.copy.verificationLabel,
                strings.text(strings.verificationCopy(datasetInfo.verification))
            )
            PrintValueRow(strings.copy.coverageDatesLabel, coverage?.let(strings::text))
            PrintValueRow(strings.copy.generatedLabel, generated?.let(strings::text))
            PrintValueRow(strings.copy.datasetContents, strings.text(contents))
            PrintValueRow(
                strings.copy.referenceLocation,
                strings.text(referenceLocationCopy(datasetInfo))
            )
        }

        PrintSectionTitle(strings.copy.aboutSection)
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.brand_logo),
                contentDescription = strings.text(strings.copy.appTitle),
                modifier = Modifier
                    .size(116.dp)
                    .align(Alignment.CenterHorizontally),
                contentScale = ContentScale.Fit
            )
            HorizontalDivider(color = accents.rule, thickness = 0.7.dp)
            CopyText(
                value = strings.copy.aboutCalculated,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            CopyText(
                value = strings.copy.aboutOffline,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            CopyText(
                value = strings.copy.aboutCoverage,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = accents.rule, thickness = 0.7.dp)
            Text(
                text = strings.text(strings.copy.appTitle),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
                color = accents.red
            )
            Text(
                text = "MILESTONE 1 · OFFLINE EDITION",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: Copy,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        PrintSectionTitle(title)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            content = content
        )
    }
}

@Composable
private fun ChoiceRow(
    value: Copy,
    selected: Boolean,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.RadioButton,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = LocalIndication.current
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CopyText(
                value = value,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurface,
                secondaryStyle = MaterialTheme.typography.bodySmall,
                secondaryColor = scheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .border(1.dp, if (selected) accents.red else accents.ruleStrong)
                    .background(if (selected) accents.red else MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(color = accents.rule, thickness = 0.6.dp)
        }
    }
}

private fun contentsCopy(info: DatasetInfo, strings: AppStrings): Copy = Copy(
    // Regional copy, not hardcoded Malayalam: the Gujarati app must read
    // "તહેવારો · દિવસો" in native mode.
    native = "${strings.festivalCountLabel(info.festivalCount)} · ${strings.dayCountLabel(info.dayCount)}",
    english = "${strings.festivalCountLabel(info.festivalCount, english = true)} · " +
        strings.dayCountLabel(info.dayCount, english = true)
)

private fun referenceLocationCopy(info: DatasetInfo): Copy = Copy(
    native = info.referenceLocationName,
    english = info.referenceLocationName
)
