package com.bharatcalendar.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Something the user wrote on a day. It is stored only on this phone. */
@Immutable
@Serializable
data class UserEvent(
    val id: String,
    val title: String,
    val epochDay: Long,
    /** Minutes after midnight, or null for the whole day. */
    val minuteOfDay: Int? = null,
    val remind: Boolean = false,
    /** When it was last saved. A reminder time already past by then is never announced. */
    val savedAt: Long = 0L
)

/** Whole-day events first, then by time, then by name. */
val EventOrder: Comparator<UserEvent> =
    compareBy<UserEvent>({ it.epochDay }, { it.minuteOfDay ?: -1 }, { it.title })

/** The stored form of the event list: one JSON string in the user's preferences. */
object EventList {
    private val json = Json { ignoreUnknownKeys = true }

    fun decode(stored: String?): List<UserEvent> =
        stored?.let { runCatching { json.decodeFromString<List<UserEvent>>(it) }.getOrNull() }
            .orEmpty()

    /** Adds the event, or replaces the one with the same id. */
    fun save(stored: String?, event: UserEvent): String = json.encodeToString(
        (decode(stored).filterNot { it.id == event.id } + event).sortedWith(EventOrder)
    )

    fun delete(stored: String?, id: String): String =
        json.encodeToString(decode(stored).filterNot { it.id == id })
}
