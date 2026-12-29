package com.bharatcalendar.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.bharatcalendar.widget.CalendarWidgets

/**
 * One entry point for the alarm and for the system changes that move dates:
 * restart, clock or time-zone change and app update.
 */
class SystemEventsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in handled) return
        runAsync {
            Reminders.sync(context)
            CalendarWidgets.updateAll(context)
        }
    }

    companion object {
        const val ACTION_REMIND = "com.bharatcalendar.action.REMIND"
        const val ACTION_NEW_DAY = "com.bharatcalendar.action.NEW_DAY"

        private val handled = setOf(
            ACTION_REMIND,
            ACTION_NEW_DAY,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED
        )
    }
}
