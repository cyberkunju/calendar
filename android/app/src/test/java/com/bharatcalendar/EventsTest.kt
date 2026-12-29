package com.bharatcalendar

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.bharatcalendar.data.events.STARS
import com.bharatcalendar.data.events.TITHIS
import com.bharatcalendar.data.events.moonDays
import com.bharatcalendar.data.events.suggestedDays
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.data.seed.CalendarSeedDto
import com.bharatcalendar.model.AppLanguageMode
import com.bharatcalendar.model.EventList
import com.bharatcalendar.model.UserEvent
import com.bharatcalendar.reminders.due
import com.bharatcalendar.reminders.eventReminders
import com.bharatcalendar.reminders.festivalReminders
import com.bharatcalendar.reminders.nextAfter
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.appCopyFor
import com.bharatcalendar.widget.CalendarWidgets
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

/** The user's own events, birth stars, reminder times and the two widgets. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EventsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val zone: ZoneId = ZoneId.of("Asia/Kolkata")

    private val seed: CalendarSeedDto by lazy {
        val text = context.assets.open("calendar-2027.json").bufferedReader().use { it.readText() }
        Json { ignoreUnknownKeys = true }.decodeFromString(CalendarSeedDto.serializer(), text)
    }

    private fun millis(text: String): Long =
        LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    private fun event(date: String, minute: Int? = null, savedAt: Long = 0, remind: Boolean = true) =
        UserEvent(
            id = "$date-$minute",
            title = "Test",
            epochDay = LocalDate.parse(date).toEpochDay(),
            minuteOfDay = minute,
            remind = remind,
            savedAt = savedAt
        )

    // ------------------------------------------------------------ birth days

    private fun fakeDays(vararg stars: Int): List<DayEntity> {
        val template = seed.days.first()
        return stars.mapIndexed { index, star ->
            template.copy(
                epochDay = 100L + index,
                traditionalMonthIndex = 9,
                traditionalYear = 1202,
                nakshatraIndex = star
            )
        }
    }

    @Test
    fun aStarThatComesTwiceSuggestsTheLaterDay() {
        val days = fakeDays(5, 6, 7, 8, 5)
        val found = moonDays(days, 9, 5, STARS) { it.nakshatraIndex }
        assertEquals(listOf(100L, 104L), found.map { it.epochDay })
        assertEquals(setOf(104L), suggestedDays(found))
    }

    @Test
    fun aStarSkippedAtSunriseIsFoundOnTheDayItPasses() {
        // 27 wraps to 1: star 27 comes and goes during the first day.
        val days = fakeDays(26, 1, 2)
        val found = moonDays(days, 9, 27, STARS) { it.nakshatraIndex }
        assertEquals(listOf(100L), found.map { it.epochDay })
        assertEquals(false, found.single().atSunrise)
    }

    @Test
    fun everyMonthOfTheYearHasEveryBirthStarOrTithi() {
        val byStar = BuildConfig.REGION_ID == "malayalam"
        val days = seed.days.filter { it.date >= "2026-12-01" && it.date <= "2028-01-31" }
        // Months wholly inside 2027 must offer a day for every choice.
        val whole = days.groupBy { it.traditionalMonthIndex to it.traditionalYear }
            .filterValues { it.first().date > "2027-01-01" && it.last().date < "2027-12-31" }
        assertTrue(whole.size >= 10)
        whole.keys.forEach { (month, year) ->
            for (wanted in 1..(if (byStar) STARS else TITHIS)) {
                val found = moonDays(days, month, wanted, if (byStar) STARS else TITHIS) {
                    if (byStar) it.nakshatraIndex else it.tithiIndex
                }.filter { it.traditionalYear == year }
                assertTrue("month $month value $wanted", found.isNotEmpty())
            }
        }
    }

    // ------------------------------------------------------------- reminders

    @Test
    fun anEventIsAnnouncedAtItsTimeOrInTheMorning() {
        val reminders = eventReminders(
            listOf(event("2027-04-15", minute = 17 * 60 + 30), event("2027-04-16")),
            zone
        )
        assertEquals(millis("2027-04-15T17:30"), reminders[0].atMillis)
        assertEquals(millis("2027-04-16T08:00"), reminders[1].atMillis)
    }

    @Test
    fun noReminderForATimeAlreadyPastWhenSavedOrSwitchedOff() {
        val late = event("2027-04-15", savedAt = millis("2027-04-15T09:00"))
        val off = event("2027-04-20", remind = false)
        assertTrue(eventReminders(listOf(late, off), zone).isEmpty())
    }

    @Test
    fun dueReminderIsDeliveredOnceAndTheNextOneIsArmed() {
        val reminders = eventReminders(listOf(event("2027-04-15"), event("2027-04-20")), zone)
        val now = millis("2027-04-15T08:00")
        assertEquals(1, reminders.due(deliveredUntil = 0, now = now).size)
        assertTrue(reminders.due(deliveredUntil = now, now = now + 1).isEmpty())
        assertEquals(millis("2027-04-20T08:00"), reminders.nextAfter(now)?.atMillis)
        // A phone that was off for two days does not show stale reminders.
        assertTrue(reminders.due(deliveredUntil = 0, now = millis("2027-04-17T09:00")).isEmpty())
    }

    @Test
    fun festivalsAreAnnouncedTheEveningBefore() {
        val vishu: List<FestivalEntity> = seed.festivals.filter { it.date == "2027-04-15" }
        val reminder = festivalReminders(vishu, since = 0, zone = zone).single()
        assertEquals(millis("2027-04-14T18:00"), reminder.atMillis)
        assertNull(festivalReminders(vishu, since = millis("2027-04-14T19:00"), zone = zone).firstOrNull())
    }

    // --------------------------------------------------------------- storage

    @Test
    fun storedEventsCanBeAddedChangedAndRemoved() {
        val first = event("2027-05-01", minute = 600)
        var stored = EventList.save(null, first)
        stored = EventList.save(stored, first.copy(title = "അമ്മ"))
        assertEquals(listOf("അമ്മ"), EventList.decode(stored).map { it.title })
        assertTrue(EventList.decode(EventList.delete(stored, first.id)).isEmpty())
        // A damaged value is an empty list, never a crash.
        assertTrue(EventList.decode("{oops").isEmpty())
    }

    // --------------------------------------------------------------- widgets

    private fun View.texts(): List<String> = when {
        visibility != View.VISIBLE -> emptyList()
        this is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).texts() }
        this is TextView -> listOf(text.toString())
        else -> emptyList()
    }

    private val strings by lazy {
        AppStrings(appCopyFor(BuildConfig.REGION_ID, BuildConfig.UI_LOCALE), AppLanguageMode.NATIVE)
    }

    @Test
    fun todayWidgetShowsTheDateFestivalAndEvent() {
        val date = LocalDate.of(2027, 4, 15)
        val day = seed.days.first { it.date == date.toString() }
        val festivals = seed.festivals.filter { it.date == date.toString() }
        val views = CalendarWidgets.todayViews(
            context, strings, date, day, festivals, listOf(event("2027-04-15", minute = 600))
        )
        val shown = views.apply(context, FrameLayout(context)).texts()
        assertTrue(shown.toString(), "15" in shown)
        assertTrue(shown.toString(), shown.any { festivals.first().nameNative in it })
        assertTrue(shown.toString(), shown.any { "10:00 AM" in it && "Test" in it })
    }

    @Test
    fun gujaratiMonthOpeningDayIsWrittenSudOne() {
        if (BuildConfig.REGION_ID != "gujarati") return
        // 30 September 2027 opens Aso while Amas is still running at sunrise.
        val day = seed.days.first { it.date == "2027-09-30" }
        assertEquals(30, day.tithiIndex)
        assertEquals("સુદ ૧", strings.cellDayLabel(day))
    }

    @Test
    fun monthWidgetHasEveryDayOfTheMonth() {
        val month = YearMonth.of(2027, 5)
        val days = seed.days.filter { YearMonth.from(LocalDate.parse(it.date)) == month }
        val views = CalendarWidgets.monthViews(
            context, strings, month, month.atDay(3), days, emptyMap(), emptySet()
        )
        val root = views.apply(context, FrameLayout(context))
        assertNotNull(root)
        val shown = root.texts()
        (1..31).forEach { assertTrue("day $it", it.toString() in shown) }
    }
}
