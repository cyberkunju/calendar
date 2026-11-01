package com.bharatcalendar

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.data.seed.CalendarSeeder
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * This is the runtime accuracy gate: it verifies the actual APK assets and the
 * actual Room import, not just the Python pipeline.
 */
@RunWith(AndroidJUnit4::class)
class CalendarDataContractTest {

    private lateinit var context: Context
    private lateinit var database: CalendarDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Use an isolated in-memory database so the app's own warm-up import cannot
        // race this test and no user data is touched.
        database = Room.inMemoryDatabaseBuilder(context, CalendarDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun importsFullCoverageAndBothYearTransitions() = runBlocking {
        val info = CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID
        ).seedIfNeeded()

        assertEquals(1096, info.dayCount)
        assertEquals("2026-01-01", info.coverageStart)
        assertEquals("2028-12-31", info.coverageEnd)
        assertTrue(info.verification.isNotBlank())

        val dao = database.calendarDao()
        assertNotNull(dao.getDay(LocalDate.of(2026, 1, 1).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2026, 11, 1).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2027, 1, 1).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2027, 12, 31).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2028, 12, 31).toEpochDay()))
    }

    @Test
    fun everyPublishedDayHasNativeTraditionalDateAndPanchangFields() = runBlocking {
        CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID
        ).seedIfNeeded()

        val dao = database.calendarDao()
        val start = LocalDate.of(2026, 1, 1)
        val end = LocalDate.of(2028, 12, 31)
        var cursor = start
        var checked = 0
        while (!cursor.isAfter(end)) {
            val day = dao.getDay(cursor.toEpochDay())
            assertNotNull("Missing day $cursor", day)
            requireNotNull(day)
            assertTrue("Traditional year missing on $cursor", day.traditionalYear > 0)
            assertTrue("Traditional day missing on $cursor", day.traditionalDay > 0)
            assertTrue("Native month missing on $cursor", day.traditionalMonthNative.isNotBlank())
            assertFalse("English month missing on $cursor", day.traditionalMonthEnglish.isBlank())
            assertTrue("Weekday invalid on $cursor", day.weekdayIso in 1..7)
            assertTrue(
                "Festival count inconsistent on $cursor",
                day.festivalCount == dao.getFestivalsForDay(cursor.toEpochDay()).size
            )
            checked++
            cursor = cursor.plusDays(1)
        }
        assertEquals(1096, checked)
    }

    @Test
    fun malayalamAnchorsMatchTheResearchContract() = runBlocking {
        if (BuildConfig.REGION_ID != "malayalam") return@runBlocking
        CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID
        ).seedIfNeeded()
        val dao = database.calendarDao()

        // Makaram 1, Kollavarsham 1202. Official IMD 1948 SE month table.
        val makaram1 = dao.getDay(LocalDate.of(2027, 1, 15).toEpochDay())
        assertNotNull(makaram1)
        requireNotNull(makaram1)
        assertTrue(makaram1.traditionalMonthEnglish.contains("makaram", ignoreCase = true))
        assertEquals(1, makaram1.traditionalDay)
        assertEquals(1202, makaram1.traditionalYear)
        assertNotNull(makaram1.nakshatraEnglish)
        assertNotNull(makaram1.sunrise)

        // Chingam 1 / Kollavarsham 1203 — conflict A-01 is deliberately kept
        // review-needed, but 18 Aug is the working published value.
        val chingam1 = dao.getDay(LocalDate.of(2027, 8, 18).toEpochDay())
        assertNotNull(chingam1)
        requireNotNull(chingam1)
        assertTrue(chingam1.traditionalMonthEnglish.contains("chingam", ignoreCase = true))
        assertEquals(1, chingam1.traditionalDay)
        assertEquals(1203, chingam1.traditionalYear)

        val onam = dao.getFestivalsForDay(LocalDate.of(2027, 9, 12).toEpochDay())
        assertTrue("Thiruvonam missing on 2027-09-12: $onam",
            onam.any { it.nameEnglish.contains("onam", ignoreCase = true) })
        val vishu = dao.getFestivalsForDay(LocalDate.of(2027, 4, 15).toEpochDay())
        assertTrue("Vishu missing on 2027-04-15: $vishu",
            vishu.any { it.nameEnglish.contains("vishu", ignoreCase = true) })

        // Malayalam script must be present in native display fields.
        val mlRegex = Regex("[\\u0D00-\\u0D7F]")
        assertTrue(mlRegex.containsMatchIn(makaram1.traditionalMonthNative))
        assertTrue(mlRegex.containsMatchIn(makaram1.traditionalDateNative))
    }

    @Test
    fun gujaratiAnchorsMatchTheResearchContract() = runBlocking {
        if (BuildConfig.REGION_ID != "gujarati") return@runBlocking
        CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID
        ).seedIfNeeded()
        val dao = database.calendarDao()

        // Uttarayan 2027 is the observance on 15 Jan (transit was 14 Jan evening).
        val uttarayan = dao.getFestivalsForDay(LocalDate.of(2027, 1, 15).toEpochDay())
        assertTrue("Uttarayan missing on 2027-01-15: $uttarayan",
            uttarayan.any { it.nameEnglish.contains("uttarayan", ignoreCase = true) })

        // VS 2083 -> 2084 and Kartak 1 on 2027-10-30 (Bestu Varas).
        val bestu = dao.getDay(LocalDate.of(2027, 10, 30).toEpochDay())
        assertNotNull(bestu)
        requireNotNull(bestu)
        assertEquals(2084, bestu.traditionalYear)
        assertTrue(bestu.traditionalMonthEnglish.contains("kart", ignoreCase = true))
        assertEquals(1, bestu.traditionalDay)
        val bestuFestivals = dao.getFestivalsForDay(LocalDate.of(2027, 10, 30).toEpochDay())
        assertTrue("Bestu Varas missing on 2027-10-30: $bestuFestivals",
            bestuFestivals.any {
                it.nameEnglish.contains("bestu", ignoreCase = true) ||
                    it.nameEnglish.contains("new year", ignoreCase = true)
            })

        // Diwali is 29 Oct 2027; Janmashtami 25 Aug 2027.
        assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 10, 29).toEpochDay())
            .any { it.nameEnglish.contains("diwali", ignoreCase = true) })
        assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 8, 25).toEpochDay())
            .any { it.nameEnglish.contains("janmashtami", ignoreCase = true) })

        // Gujarati script must be present in native display fields.
        val guRegex = Regex("[\\u0A80-\\u0AFF]")
        assertTrue(guRegex.containsMatchIn(bestu.traditionalMonthNative))
        assertTrue(guRegex.containsMatchIn(bestu.traditionalDateNative))
    }

    private fun assertFalse(message: String, condition: Boolean) {
        assertTrue(message, !condition)
    }
}
