package com.bharatcalendar.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.bharatcalendar.BharatCalendarApplication
import com.bharatcalendar.OpenDay
import com.bharatcalendar.R
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.ZoneId

/**
 * Delivers reminders that are due and arms one alarm for the next.
 *
 * Safe to call from anywhere and as often as wanted: the stored "delivered until"
 * mark stops a reminder appearing twice, and there is only ever one alarm.
 */
object Reminders {
    private const val CHANNEL = "reminders"
    private val lock = Mutex()

    suspend fun sync(context: Context, now: Long = System.currentTimeMillis()) = lock.withLock {
        val app = context.applicationContext as BharatCalendarApplication
        val container = app.container
        val settings = container.settingsRepository.settings.first()
        val marks = container.settingsRepository.reminderMarks()
        val zone = ZoneId.systemDefault()

        val festivals = if (settings.festivalReminders) {
            val year = "${CalendarCoverage.YEAR}-"
            festivalReminders(
                container.calendarRepository.observeAllFestivals().first()
                    .filter { it.date.startsWith(year) },
                since = marks.festivalsSince,
                zone = zone
            )
        } else {
            emptyList()
        }
        val all = eventReminders(settings.events, zone) + festivals

        // A mark in the future means the clock was ahead and has been corrected.
        // Keeping it would silence every reminder until that time came round again.
        val clockWentBack = marks.remindedUntil > now
        val due = all.due(minOf(marks.remindedUntil, now), now)
        if (due.isNotEmpty()) {
            val strings = AppStrings(
                appCopyFor(container.regionConfig.id, container.regionConfig.uiLocale),
                settings.languageMode
            )
            due.forEach { show(app, strings, it) }
        }
        if (due.isNotEmpty() || marks.remindedUntil == 0L || clockWentBack) {
            container.settingsRepository.setRemindedUntil(now)
        }
        arm(app, all.nextAfter(now))
    }

    fun allowed(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED)

    private fun arm(context: Context, next: Reminder?) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, SystemEventsReceiver::class.java).setAction(SystemEventsReceiver.ACTION_REMIND),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (next == null) {
            alarms.cancel(intent)
            return
        }
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
        if (exact) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.atMillis, intent)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.atMillis, intent)
        }
    }

    private fun show(context: Context, strings: AppStrings, reminder: Reminder) {
        if (!allowed(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                strings.text(strings.copy.reminders),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )
        val date = strings.text(strings.gregorianDateCopy(LocalDate.ofEpochDay(reminder.epochDay)))
        val title = reminder.event?.title
            ?: reminder.festivals.joinToString { strings.text(strings.festivalName(it)) }
        val body = if (reminder.event != null) date else "${strings.text(strings.copy.tomorrow)}, $date"
        val id = reminder.event?.id?.hashCode() ?: reminder.epochDay.toInt()
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_nav_calendar)
            .setColor(ContextCompat.getColor(context, R.color.widget_red))
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(OpenDay.pendingIntent(context, reminder.epochDay))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission was withdrawn between the check and the post.
        }
    }
}
