package com.bharatcalendar.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import com.bharatcalendar.ui.components.InfoRow
import com.bharatcalendar.ui.components.SkeletonLine
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.CopyText
import com.bharatcalendar.ui.copy.LocalAppStrings
import java.util.Locale

/**
 * Settings: real controls only — language mode, theme, text size — plus read-only
 * dataset facts and an honest About note that panchang values are calculated.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    datasetInfo: DatasetInfo?,
    onLanguageModeChange: (AppLanguageMode) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onTextSizeChange: (TextSizeOption) -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 10.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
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

        SettingsSection(title = strings.copy.datasetSection) {
            if (datasetInfo == null) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                InfoRow(
                    label = strings.copy.datasetIdLabel,
                    value = Copy(datasetInfo.datasetId, datasetInfo.datasetId)
                )
                InfoRow(
                    label = strings.copy.verificationLabel,
                    value = strings.verificationCopy(datasetInfo.verification)
                )
                InfoRow(
                    label = strings.copy.coverageDatesLabel,
                    value = coverage ?: strings.copy.unavailable
                )
                InfoRow(
                    label = strings.copy.generatedLabel,
                    value = generated ?: strings.copy.unavailable
                )
                InfoRow(
                    label = strings.copy.datasetContents,
                    value = contents
                )
                InfoRow(
                    label = strings.copy.referenceLocation,
                    value = referenceLocationCopy(datasetInfo),
                    showDivider = false
                )
            }
        }

        SettingsSection(title = strings.copy.aboutSection) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                Text(
                    text = strings.text(strings.copy.appTitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: Copy,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        CopyText(
            value = title,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleMedium,
            color = scheme.onBackground,
            secondaryStyle = MaterialTheme.typography.bodySmall,
            secondaryColor = scheme.onSurfaceVariant,
            heading = true
        )
        Spacer(Modifier.height(6.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainerLow,
            contentColor = scheme.onSurface,
            border = BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.7f))
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp).selectableGroup(), content = content)
        }
    }
}

@Composable
private fun ChoiceRow(
    value: Copy,
    selected: Boolean,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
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
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
            RadioButton(
                selected = selected,
                onClick = null
            )
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = scheme.outlineVariant.copy(alpha = 0.6f)
            )
        }
    }
}

private fun contentsCopy(info: DatasetInfo, strings: AppStrings): Copy = Copy(
    native = "${strings.formatIn(strings.copy.daysCount, false, info.dayCount)} · " +
        strings.formatIn(strings.copy.festivalsCount, false, info.festivalCount),
    english = "${strings.formatIn(strings.copy.daysCount, true, info.dayCount)} · " +
        strings.formatIn(strings.copy.festivalsCount, true, info.festivalCount)
)

private fun referenceLocationCopy(info: DatasetInfo): Copy {
    val coordinates = String.format(
        Locale.US,
        "%.4f, %.4f",
        info.referenceLocationLat,
        info.referenceLocationLon
    )
    val display = "${info.referenceLocationName} · $coordinates"
    return Copy(display, display)
}
