package com.bharatcalendar.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.AppSettings
import com.bharatcalendar.model.EventList
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calendar_settings",
    // A corrupt preferences file is replaced by empty defaults instead of making
    // every later write fail with CorruptionException.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

data class ReminderMarks(val remindedUntil: Long, val festivalsSince: Long)

/** User-owned data only. Never mixed into the published calendar database. */
class SettingsRepository(private val context: Context) {

    private object Keys {
        val language = stringPreferencesKey("language_mode")
        val theme = stringPreferencesKey("theme_mode")
        val textSize = stringPreferencesKey("text_size")
        val favorites = stringSetPreferencesKey("favorite_days")
        val events = stringPreferencesKey("events")
        val festivalReminders = booleanPreferencesKey("festival_reminders")
        val festivalRemindersSince = longPreferencesKey("festival_reminders_since")
        val remindedUntil = longPreferencesKey("reminded_until")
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
                    .toSet(),
                events = EventList.decode(preferences[Keys.events]),
                festivalReminders = preferences[Keys.festivalReminders] ?: false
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

    suspend fun saveEvent(event: UserEvent): Result<Unit> =
        write { it[Keys.events] = EventList.save(it[Keys.events], event) }

    suspend fun deleteEvent(id: String): Result<Unit> =
        write { it[Keys.events] = EventList.delete(it[Keys.events], id) }

    suspend fun setFestivalReminders(enabled: Boolean): Result<Unit> = write {
        it[Keys.festivalReminders] = enabled
        // Festivals whose reminder time passed before this moment stay quiet.
        if (enabled) it[Keys.festivalRemindersSince] = System.currentTimeMillis()
    }

    /** How far reminders have been delivered, and since when festivals are wanted. */
    suspend fun reminderMarks(): ReminderMarks {
        val preferences = context.settingsDataStore.data.first()
        return ReminderMarks(
            remindedUntil = preferences[Keys.remindedUntil] ?: 0L,
            festivalsSince = preferences[Keys.festivalRemindersSince] ?: 0L
        )
    }

    suspend fun setRemindedUntil(millis: Long): Result<Unit> =
        write { it[Keys.remindedUntil] = millis }

    /** Persistence failures are returned, never thrown into the ViewModel scope. */
    private suspend fun write(block: suspend (MutablePreferences) -> Unit): Result<Unit> =
        runCatching { context.settingsDataStore.edit { block(it) } }
}
