package com.bharatcalendar.reminders

import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.UserEvent
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** An event without a time is announced in the morning. */
val WholeDayReminderTime: LocalTime = LocalTime.of(8, 0)

/** Festivals are announced the evening before, while there is time to prepare. */
val FestivalReminderTime: LocalTime = LocalTime.of(18, 0)

/** A reminder missed while the phone was off is still shown for this long. */
private const val LATE_LIMIT_MILLIS = 24L * 60 * 60 * 1000

/** One notification that should appear at [atMillis], about the day [epochDay]. */
data class Reminder(
    val atMillis: Long,
    val epochDay: Long,
    val event: UserEvent? = null,
    val festivals: List<FestivalEntity> = emptyList()
)

private fun millisAt(date: LocalDate, time: LocalTime, zone: ZoneId): Long =
    date.atTime(time).atZone(zone).toInstant().toEpochMilli()

fun eventReminders(events: List<UserEvent>, zone: ZoneId): List<Reminder> =
    events.filter { it.remind }.mapNotNull { event ->
        val time = event.minuteOfDay?.let { LocalTime.of(it / 60, it % 60) } ?: WholeDayReminderTime
        val at = millisAt(LocalDate.ofEpochDay(event.epochDay), time, zone)
        if (at < event.savedAt) null else Reminder(at, event.epochDay, event = event)
    }

fun festivalReminders(festivals: List<FestivalEntity>, since: Long, zone: ZoneId): List<Reminder> =
    festivals.groupBy { it.epochDay }.mapNotNull { (epochDay, onDay) ->
        val eve = LocalDate.ofEpochDay(epochDay).minusDays(1)
        val at = millisAt(eve, FestivalReminderTime, zone)
        if (at < since) null else Reminder(at, epochDay, festivals = onDay)
    }

/** Reminders whose time came after [deliveredUntil] and is not too old to show. */
fun List<Reminder>.due(deliveredUntil: Long, now: Long): List<Reminder> =
    filter { it.atMillis > deliveredUntil && it.atMillis <= now && now - it.atMillis <= LATE_LIMIT_MILLIS }
        .sortedBy { it.atMillis }

fun List<Reminder>.nextAfter(now: Long): Reminder? =
    filter { it.atMillis > now }.minByOrNull { it.atMillis }
