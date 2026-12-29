package com.bharatcalendar.widget

import com.bharatcalendar.ui.components.withCompoundBreaks
import com.bharatcalendar.ui.components.COMPOUND_BREAK
import androidx.core.content.ContextCompat
import android.util.TypedValue
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.Paint
import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.bharatcalendar.BharatCalendarApplication
import com.bharatcalendar.OpenDay
import com.bharatcalendar.R
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.model.EventOrder
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.reminders.SystemEventsReceiver
import com.bharatcalendar.reminders.runAsync
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

/**
 * The two home-screen widgets, drawn with plain RemoteViews so the app needs no
 * extra library. Colours come from resources and follow the phone's light or
 * dark setting; the language follows the app's.
 */
object CalendarWidgets {
    /** Title and weekday rows, and the smallest row that takes the extra lines. */
    private const val HEADER_DP = 62
    private const val ROOMY_ROW_DP = 70

    suspend fun updateAll(context: Context, today: LocalDate = LocalDate.now()) {
        val app = context.applicationContext as BharatCalendarApplication
        val manager = AppWidgetManager.getInstance(app) ?: return
        val todayIds = manager.getAppWidgetIds(ComponentName(app, TodayWidgetProvider::class.java))
        val monthIds = manager.getAppWidgetIds(ComponentName(app, MonthWidgetProvider::class.java))
        if (todayIds.isEmpty() && monthIds.isEmpty()) return

        val container = app.container
        val settings = container.settingsRepository.settings.first()
        val strings = AppStrings(
            appCopyFor(container.regionConfig.id, container.regionConfig.uiLocale),
            settings.languageMode
        )
        if (todayIds.isNotEmpty()) {
            val details = container.calendarRepository.details(today)
            val views = todayViews(
                app, strings, today, details.day, details.festivals,
                settings.events.filter { it.epochDay == today.toEpochDay() }.sortedWith(EventOrder)
            )
            todayIds.forEach { manager.updateAppWidget(it, views) }
        }
        if (monthIds.isNotEmpty()) {
            val month = CalendarCoverage.clampMonth(YearMonth.from(today))
            val data = container.calendarRepository.observeMonth(month).first()
            val festivals = data.festivals.groupBy { it.epochDay }
            val eventDays = settings.events.mapTo(HashSet()) { it.epochDay }
            // Each widget can be a different size, and the boxes follow it.
            monthIds.forEach { id ->
                val size = manager.getAppWidgetOptions(id)
                val views = monthViews(
                    app, strings, month, today, data.days, festivals, eventDays,
                    widthDp = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH),
                    heightDp = size.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT)
                )
                manager.updateAppWidget(id, views)
            }
        }
        updateAtMidnight(app)
    }

    /** A new date needs a redraw. The alarm does not wake a sleeping phone. */
    private fun updateAtMidnight(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, SystemEventsReceiver::class.java).setAction(SystemEventsReceiver.ACTION_NEW_DAY),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val midnight = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault())
        alarms.set(AlarmManager.RTC, midnight.toInstant().toEpochMilli() + 1_000, intent)
    }

    fun todayViews(
        context: Context,
        strings: AppStrings,
        today: LocalDate,
        day: DayEntity?,
        festivals: List<FestivalEntity>,
        events: List<UserEvent>
    ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_today).apply {
        setTextViewText(R.id.widget_title, strings.text(strings.monthYearCopy(YearMonth.from(today))))
        val red = day?.isHoliday == true || today.dayOfWeek.value == 7
        val number = today.dayOfMonth.toString()
        setTextViewText(R.id.widget_number, number)
        setTextViewText(R.id.widget_number_red, number)
        setViewVisibility(R.id.widget_number, if (red) View.GONE else View.VISIBLE)
        setViewVisibility(R.id.widget_number_red, if (red) View.VISIBLE else View.GONE)
        setTextViewText(R.id.widget_weekday, strings.text(strings.weekdayCopy(today)))
        line(R.id.widget_date, strings.traditionalDateCopy(day)?.let(strings::text))
        line(R.id.widget_star, strings.nakshatraCopy(day)?.let(strings::text))
        line(
            R.id.widget_festival,
            festivals.joinToString { strings.text(strings.festivalName(it)) }.ifEmpty { null }
        )
        line(
            R.id.widget_event,
            events.joinToString("\n") { event ->
                val time = event.minuteOfDay?.let { "${AppStrings.clockTime(it)}  " }.orEmpty()
                "$time${event.title}"
            }.ifEmpty { null }
        )
        setOnClickPendingIntent(R.id.widget_root, OpenDay.pendingIntent(context, today.toEpochDay()))
    }

    private fun RemoteViews.line(id: Int, text: String?) {
        setTextViewText(id, text.orEmpty())
        setViewVisibility(id, if (text == null) View.GONE else View.VISIBLE)
    }

    fun monthViews(
        context: Context,
        strings: AppStrings,
        month: YearMonth,
        today: LocalDate,
        days: List<DayEntity>,
        festivalsByDay: Map<Long, List<FestivalEntity>>,
        eventDays: Set<Long>,
        widthDp: Int = 0,
        heightDp: Int = 0
    ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_month).apply {
        setTextViewText(R.id.widget_title, strings.text(strings.monthYearCopy(month)))
        setTextViewText(R.id.widget_subtitle, strings.traditionalSpan(days).orEmpty())

        removeAllViews(R.id.widget_weekdays)
        listOf(7, 1, 2, 3, 4, 5, 6).forEach { isoDay ->
            val layout = if (isoDay == 7) R.layout.widget_weekday_red else R.layout.widget_weekday
            addView(
                R.id.widget_weekdays,
                RemoteViews(context.packageName, layout).apply {
                    setTextViewText(R.id.widget_weekday_name, strings.weekdayShort(isoDay))
                }
            )
        }

        val byDay = days.associateBy { it.epochDay }
        val blanks = month.atDay(1).dayOfWeek.value % 7
        val length = month.lengthOfMonth()
        removeAllViews(R.id.widget_weeks)
        val weeks = (blanks + length + 6) / 7
        // Tall boxes take a two-line star name and the festival in words.
        val roomy = (heightDp - HEADER_DP) / weeks >= ROOMY_ROW_DP
        val metrics = context.resources.displayMetrics
        val namePaint = Paint().apply {
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11f, metrics)
            typeface = Typeface.DEFAULT_BOLD
        }
        val cellPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, (widthDp - 6) / 7f, metrics)
        // A little spare, because the launcher rounds box widths to whole pixels.
        val fits: (String) -> Boolean = { namePaint.measureText(it) <= cellPx * 0.95f }
        // The two-line star name is set a little smaller and not bold.
        val smallPaint = Paint().apply {
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10.5f, metrics)
        }
        val fitsSmall: (String) -> Boolean = { smallPaint.measureText(it) <= cellPx * 0.97f }
        for (week in 0 until weeks) {
            val row = RemoteViews(context.packageName, R.layout.widget_week)
            for (column in 0 until 7) {
                val number = week * 7 + column - blanks + 1
                val cell = if (number in 1..length) {
                    val date = month.atDay(number)
                    val epochDay = date.toEpochDay()
                    dayViews(
                        context, strings, date, byDay[epochDay],
                        festivalsByDay[epochDay].orEmpty(),
                        isToday = date == today,
                        hasEvent = epochDay in eventDays,
                        roomy = roomy,
                        fits = fits,
                        fitsSmall = fitsSmall
                    )
                } else {
                    RemoteViews(context.packageName, R.layout.widget_day_empty)
                }
                row.addView(R.id.widget_week, cell)
            }
            addView(R.id.widget_weeks, row)
        }
        val open = today.takeIf { YearMonth.from(it) == month } ?: month.atDay(1)
        setOnClickPendingIntent(R.id.widget_header, OpenDay.pendingIntent(context, open.toEpochDay()))
    }

    private fun dayViews(
        context: Context,
        strings: AppStrings,
        date: LocalDate,
        day: DayEntity?,
        festivals: List<FestivalEntity>,
        isToday: Boolean,
        hasEvent: Boolean,
        roomy: Boolean,
        fits: (String) -> Boolean,
        fitsSmall: (String) -> Boolean
    ): RemoteViews = RemoteViews(context.packageName, R.layout.widget_day).apply {
        val red = day?.isHoliday == true || date.dayOfWeek.value == 7 ||
            festivals.any { it.isPublicHoliday }
        val shown = when {
            isToday -> R.id.widget_number_today
            red -> R.id.widget_number_red
            else -> R.id.widget_number
        }
        listOf(R.id.widget_number, R.id.widget_number_red, R.id.widget_number_today).forEach {
            setViewVisibility(it, if (it == shown) View.VISIBLE else View.GONE)
        }
        setTextViewText(shown, date.dayOfMonth.toString())
        line(R.id.widget_day_label, strings.cellDayLabel(day).ifEmpty { null })
        val star = strings.nakshatraCopy(day)?.takeIf { strings.cellsShowNakshatra }?.let(strings::text)
        val split = star?.let(::withCompoundBreaks)
        val twoLines = roomy && split != null && COMPOUND_BREAK in split && !fits(star) &&
            split.split(COMPOUND_BREAK).all(fitsSmall)
        line(R.id.widget_day_star, star.takeUnless { twoLines })
        line(R.id.widget_day_star_two, split?.takeIf { twoLines }?.replace(COMPOUND_BREAK, '\n'))
        // The name when it fits the box whole, else the dot.
        val festival = festivals.firstOrNull()?.let { strings.text(strings.festivalName(it)) }
        val named = festival?.takeIf { roomy && fits(it) }
        // A festival named after its star is written once, in red.
        line(R.id.widget_day_festival, named?.takeUnless { it == star })
        if (named != null && named == star) {
            setTextColor(R.id.widget_day_star, ContextCompat.getColor(context, R.color.widget_red))
        }
        setViewVisibility(
            R.id.widget_festival_mark,
            if (festivals.isNotEmpty() && named == null) View.VISIBLE else View.GONE
        )
        setViewVisibility(R.id.widget_event_mark, if (hasEvent) View.VISIBLE else View.GONE)
        setContentDescription(
            R.id.widget_day,
            strings.dayCellDescription(date, day, festivals, isToday)
        )
        setOnClickPendingIntent(R.id.widget_day, OpenDay.pendingIntent(context, date.toEpochDay()))
    }
}

/** Shared behaviour: any update request redraws every widget from current data. */
abstract class CalendarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        runAsync { CalendarWidgets.updateAll(context) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        runAsync { CalendarWidgets.updateAll(context) }
    }
}

class TodayWidgetProvider : CalendarWidgetProvider()

class MonthWidgetProvider : CalendarWidgetProvider()
