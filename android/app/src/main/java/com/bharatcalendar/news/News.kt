package com.bharatcalendar.news

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.net.toUri
import com.bharatcalendar.BuildConfig
import com.bharatcalendar.MainActivity
import com.bharatcalendar.OpenDay
import com.bharatcalendar.R
import com.bharatcalendar.reminders.Reminders
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

/**
 * Announcements sent from the admin page (`server/appadmin/apppush.php`).
 *
 * The page writes one small JSON file per app; the app reads it while it is open and about every
 * 15 minutes otherwise. Nothing about the user or the phone is sent: it is a plain GET.
 */
object News {
    private const val CHANNEL = "news"
    private const val PREFS = "news"
    private const val JOB_ID = 2027
    private const val EVERY_MILLIS = 15 * 60 * 1000L
    private const val MAX_FEED_BYTES = 256 * 1024
    private const val MAX_IMAGE_BYTES = 1024 * 1024
    private val lock = Mutex()

    fun schedule(context: Context) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        if (scheduler.getPendingJob(JOB_ID) != null) return
        scheduler.schedule(
            JobInfo.Builder(JOB_ID, ComponentName(context, NewsJobService::class.java))
                .setPeriodic(EVERY_MILLIS)
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPersisted(true)
                .build()
        )
    }

    /** Shows whatever is new. Quietly does nothing when offline or notifications are off. */
    suspend fun check(context: Context) = withContext(Dispatchers.IO) {
        if (!Reminders.allowed(context)) return@withContext
        lock.withLock {
            val app = BuildConfig.REGION_ID
            read(context, "${BuildConfig.NEWS_URL}/$app.json", "live")
            // Debug builds are the test phones.
            if (BuildConfig.DEBUG) read(context, "${BuildConfig.NEWS_URL}/test/$app.json", "test")
        }
    }

    private fun read(context: Context, address: String, feed: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        runCatching {
            val connection = open(address)
            try {
                prefs.getString("$feed.tag", null)?.let { connection.setRequestProperty("If-None-Match", it) }
                prefs.getString("$feed.changed", null)
                    ?.let { connection.setRequestProperty("If-Modified-Since", it) }
                val status = connection.responseCode
                val messages = when (status) {
                    HttpURLConnection.HTTP_OK ->
                        parseFeed(connection.inputStream.use { it.readAtMost(MAX_FEED_BYTES) }.decodeToString())
                    // Nothing has been sent to this app yet.
                    HttpURLConnection.HTTP_NOT_FOUND -> emptyList()
                    else -> return
                }
                // The server's clock, so a phone with a wrong date still behaves.
                val now = connection.getHeaderFieldDate("Date", System.currentTimeMillis()) / 1000
                val seen = prefs.getStringSet("$feed.seen", null)
                val result = sortOut(messages, seen, now)
                result.show.forEach { show(context, it) }
                prefs.edit {
                    putStringSet("$feed.seen", result.seen)
                    putString("$feed.tag", connection.getHeaderField("ETag"))
                    putString("$feed.changed", connection.getHeaderField("Last-Modified"))
                }
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun open(address: String): HttpURLConnection =
        (URL(address).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            useCaches = false
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "IndiaCalendar/${BuildConfig.VERSION_NAME} (Android)")
        }

    private fun java.io.InputStream.readAtMost(limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val count = read(buffer)
            if (count < 0) return out.toByteArray()
            require(out.size() + count <= limit) { "Response is larger than $limit bytes" }
            out.write(buffer, 0, count)
        }
    }

    private fun picture(address: String): Bitmap? = runCatching {
        val connection = open(address)
        try {
            val bytes = connection.inputStream.use { it.readAtMost(MAX_IMAGE_BYTES) }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1024 || bounds.outHeight / sample > 1024) sample *= 2
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
        } finally {
            connection.disconnect()
        }
    }.getOrNull()

    private fun show(context: Context, message: NewsMessage) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, context.getString(R.string.news_channel), NotificationManager.IMPORTANCE_DEFAULT)
        )
        val builder = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_nav_calendar)
            .setColor(ContextCompat.getColor(context, R.color.widget_red))
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setContentIntent(tap(context, message))
            .setAutoCancel(true)
        val picture = message.image?.takeIf(::isHttps)?.let(::picture)
        if (picture != null) {
            builder.setStyle(NotificationCompat.BigPictureStyle().bigPicture(picture).setSummaryText(message.body))
        } else {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(message.body))
        }
        try {
            NotificationManagerCompat.from(context).notify(message.id.hashCode(), builder.build())
        } catch (_: SecurityException) {
            // Permission was withdrawn between the check and the post.
        }
    }

    private fun tap(context: Context, message: NewsMessage): PendingIntent {
        val day = message.day?.let { runCatching { LocalDate.parse(it).toEpochDay() }.getOrNull() }
        if (day != null) return OpenDay.pendingIntent(context, day)
        val link = message.link?.takeIf(::isHttps)
        val intent = if (link != null) {
            Intent(Intent.ACTION_VIEW, link.toUri())
        } else {
            Intent(context, MainActivity::class.java)
        }
        return PendingIntent.getActivity(
            context,
            message.id.hashCode(),
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
