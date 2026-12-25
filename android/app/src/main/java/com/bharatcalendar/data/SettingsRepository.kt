package com.bharatcalendar.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calendar_settings",
    // A corrupt preferences file is replaced by empty defaults instead of making
    // every later write fail with CorruptionException.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** User-owned data only. Never mixed into the published calendar database. */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val language = stringPreferencesKey("language_mode")
        val theme = stringPreferencesKey("theme_mode")
        val textSize = stringPreferencesKey("text_size")
        val favorites = stringSetPreferencesKey("favorite_days")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences ->
            AppSettings(
                languageMode = AppLanguageMode.fromStorage(preferences[Keys.language]),
                themeMode = ThemeMode.fromStorage(preferences[Keys.theme]),
                textSize = TextSizeOption.fromStorage(preferences[Keys.textSize]),
                favoriteDays = preferences[Keys.favorites]
                    .orEmpty()
                    .mapNotNull { it.toLongOrNull() }
                    .toSet()
            )
        }

    suspend fun setLanguageMode(mode: AppLanguageMode): Result<Unit> =
        write { it[Keys.language] = mode.name }

    suspend fun setThemeMode(mode: ThemeMode): Result<Unit> =
        write { it[Keys.theme] = mode.name }

    suspend fun setTextSize(option: TextSizeOption): Result<Unit> =
        write { it[Keys.textSize] = option.name }

    suspend fun toggleFavorite(epochDay: Long): Result<Unit> = write { preferences ->
        val current = preferences[Keys.favorites].orEmpty()
        val key = epochDay.toString()
        preferences[Keys.favorites] = if (key in current) current - key else current + key
    }

    /** Persistence failures are returned, never thrown into the ViewModel scope. */
    private suspend fun write(block: suspend (MutablePreferences) -> Unit): Result<Unit> =
        runCatching { context.settingsDataStore.edit { block(it) } }
}
