package com.bharatcalendar.model

import androidx.compose.runtime.Immutable

/** How much of the interface is shown in the regional language. */
enum class AppLanguageMode {
    NATIVE,
    ENGLISH,
    BILINGUAL;

    companion object {
        fun fromStorage(value: String?): AppLanguageMode =
            entries.firstOrNull { it.name == value } ?: NATIVE
    }
}

/** Appearance preference. Follows the system by default. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

/** Text size options deliberately use a small number of clearly different steps. */
enum class TextSizeOption(val scale: Float, val labelKey: String) {
    NORMAL(1.0f, "normal"),
    LARGE(1.15f, "large"),
    EXTRA_LARGE(1.30f, "extra_large");

    companion object {
        fun fromStorage(value: String?): TextSizeOption =
            entries.firstOrNull { it.name == value } ?: NORMAL
    }
}

@Immutable
data class AppSettings(
    val languageMode: AppLanguageMode = AppLanguageMode.NATIVE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val textSize: TextSizeOption = TextSizeOption.NORMAL,
    val favoriteDays: Set<Long> = emptySet(),
    val events: List<UserEvent> = emptyList(),
    val festivalReminders: Boolean = false
)

@Immutable
data class RegionConfig(
    val id: String,
    val uiLocale: String,
    val accentArgb: Long
)
