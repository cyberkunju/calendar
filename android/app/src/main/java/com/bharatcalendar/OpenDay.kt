package com.bharatcalendar

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/** How a widget or a notification opens the app on one day. */
object OpenDay {
    private const val EXTRA_DAY = "open_day"

    fun pendingIntent(context: Context, epochDay: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_VIEW)
            // Distinct data keeps one day's PendingIntent from replacing another's.
            .setData("calendar2027://day/$epochDay".toUri())
            .putExtra(EXTRA_DAY, epochDay)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun epochDay(intent: Intent?): Long? =
        intent?.getLongExtra(EXTRA_DAY, Long.MIN_VALUE)?.takeIf { it != Long.MIN_VALUE }
}
