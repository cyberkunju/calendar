package com.bharatcalendar

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.data.local.MetadataEntity
import com.bharatcalendar.data.seed.CalendarSeeder
import com.bharatcalendar.ui.CalendarCoverage
import com.bharatcalendar.ui.CalendarViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.YearMonth

/**
 * JVM-side runtime check of the actual flavor assets + Room import path.
 * This runs without an emulator and gates every debug build.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = BharatCalendarApplication::class)
class CalendarDataRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: CalendarDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, CalendarDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun seed() = runBlocking {
        CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID
        ).seedIfNeeded()
    }

    @Test
    fun seedImportsFullCoverage() {
        val info = seed()
        assertEquals(1096, info.dayCount)
        assertEquals("2026-01-01", info.coverageStart)
        assertEquals("2028-12-31", info.coverageEnd)
        assertEquals(BuildConfig.REGION_ID, info.region)
        assertEquals("calculated-and-cross-checked", info.verification)
        assertTrue(info.festivalCount > 50)
    }

    @Test
    fun seedContainsTodayAndBothYearBoundaries() = runBlocking {
        seed()
        val dao = database.calendarDao()
        assertNotNull("Current demo date 2026-11-01 missing", dao.getDay(LocalDate.of(2026, 11, 1).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2027, 1, 1).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2027, 12, 31).toEpochDay()))
        assertNotNull(dao.getDay(LocalDate.of(2028, 1, 1).toEpochDay()))
    }

    @Test
    fun datasetVersionChangeReimportsPublishedContentAtomically() = runBlocking {
        seed()
        database.calendarDao().insertMetadata(
            listOf(MetadataEntity("dataset_id", "an-older-dataset"))
        )

        val refreshed = CalendarSeeder(
            context = context,
            database = database,
            dao = database.calendarDao(),
            expectedRegion = BuildConfig.REGION_ID,
            expectedDatasetId = BuildConfig.DATASET_ID
        ).seedIfNeeded()

        assertEquals(BuildConfig.DATASET_ID, refreshed.datasetId)
        assertEquals(1096, database.calendarDao().dayCount())
    }

    @Test
    fun regionalAnchorsAreCorrect() = runBlocking {
        seed()
        val dao = database.calendarDao()
        when (BuildConfig.REGION_ID) {
            "malayalam" -> {
                val makaram1 = dao.getDay(LocalDate.of(2027, 1, 15).toEpochDay())!!
                assertTrue(makaram1.traditionalMonthEnglish.contains("makaram", ignoreCase = true))
                assertEquals(1, makaram1.traditionalDay)
                assertEquals(1202, makaram1.traditionalYear)
                assertNotNull("Rahu Kalam missing from 2027-01-15", makaram1.rahukalamStart)
                assertNotNull("Gulika Kalam missing from 2027-01-15", makaram1.gulikakalamStart)
                assertNotNull("Yamaganda missing from 2027-01-15", makaram1.yamagandamStart)

                val chingam1 = dao.getDay(LocalDate.of(2027, 8, 18).toEpochDay())!!
                assertTrue(chingam1.traditionalMonthEnglish.contains("chingam", ignoreCase = true))
                assertEquals(1, chingam1.traditionalDay)
                assertEquals(1203, chingam1.traditionalYear)

                assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 9, 12).toEpochDay())
                    .any { it.nameEnglish.contains("onam", ignoreCase = true) })
                assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 4, 15).toEpochDay())
                    .any { it.nameEnglish.contains("vishu", ignoreCase = true) })
            }
            "gujarati" -> {
                val bestu = dao.getDay(LocalDate.of(2027, 10, 30).toEpochDay())!!
                assertNotNull("Rahu Kalam missing from 2027-10-30", bestu.rahukalamStart)
                assertNotNull("Gulika Kalam missing from 2027-10-30", bestu.gulikakalamStart)
                assertNotNull("Yamaganda missing from 2027-10-30", bestu.yamagandamStart)
                assertEquals(2084, bestu.traditionalYear)
                assertTrue(bestu.traditionalMonthEnglish.contains("kart", ignoreCase = true))
                assertEquals(1, bestu.traditionalDay)
                assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 1, 14).toEpochDay())
                    .any { it.nameEnglish.contains("uttarayan", ignoreCase = true) })
                assertTrue(dao.getFestivalsForDay(LocalDate.of(2027, 10, 29).toEpochDay())
                    .any { it.nameEnglish.contains("diwali", ignoreCase = true) })
            }
            else -> error("Unexpected region ${BuildConfig.REGION_ID}")
        }
    }

    @Test
    fun everyDayHasCleanNativeDisplayFields() = runBlocking {
        seed()
        val dao = database.calendarDao()
        val nativeRegex = if (BuildConfig.REGION_ID == "malayalam") {
            Regex("[\\u0D00-\\u0D7F]")
        } else {
            Regex("[\\u0A80-\\u0AFF]")
        }
        var cursor = LocalDate.of(2026, 1, 1)
        var count = 0
        while (cursor.year <= 2028) {
            val day = dao.getDay(cursor.toEpochDay())
            assertNotNull("missing $cursor", day)
            requireNotNull(day)
            assertTrue("no native month at $cursor", nativeRegex.containsMatchIn(day.traditionalMonthNative))
            assertTrue("no native date at $cursor", nativeRegex.containsMatchIn(day.traditionalDateNative))
            assertTrue("bad weekday at $cursor", day.weekdayIso in 1..7)
            assertEquals(
                "festival count mismatch at $cursor",
                dao.getFestivalsForDay(cursor.toEpochDay()).size,
                day.festivalCount
            )
            count++
            cursor = cursor.plusDays(1)
        }
        assertEquals(1096, count)
    }

    @Test
    fun coverageConstantsMatchSeededDataset() = runBlocking {
        val info = seed()
        assertEquals(CalendarCoverage.start.toString(), info.coverageStart)
        assertEquals(CalendarCoverage.end.toString(), info.coverageEnd)
        assertEquals(CalendarCoverage.minMonth, YearMonth.from(LocalDate.parse(info.coverageStart)))
        assertEquals(CalendarCoverage.maxMonth, YearMonth.from(LocalDate.parse(info.coverageEnd)))
    }

    @Test
    fun searchNormalizationIsJoinerAndWhitespaceInsensitive() {
        assertEquals("ബക്റീദ്", CalendarViewModel.normalizeForSearch("ബക്\u200Cറീദ്"))
        assertEquals("first onam", CalendarViewModel.normalizeForSearch("  First   Onam  "))
        assertEquals("", CalendarViewModel.normalizeForSearch("   "))
    }

    @Test
    fun priorityOrdersRegionalMajorFirst() = runBlocking {
        seed()
        val dao = database.calendarDao()
        when (BuildConfig.REGION_ID) {
            "malayalam" -> {
                val onam = dao.getFestivalsForDay(LocalDate.of(2026, 8, 26).toEpochDay())
                assertTrue(onam.first().nameEnglish.contains("Thiruvonam"))
                val vishu = dao.getFestivalsForDay(LocalDate.of(2026, 4, 15).toEpochDay())
                assertTrue(vishu.first().nameEnglish.contains("Vishu"))
            }
            "gujarati" -> {
                val diwali = dao.getFestivalsForDay(LocalDate.of(2026, 11, 8).toEpochDay())
                assertTrue(diwali.any { it.nameEnglish.contains("Diwali") })
                val aso1 = dao.getDay(LocalDate.of(2027, 9, 30).toEpochDay())!!
                assertEquals(1, aso1.traditionalDay)
                assertEquals("Aso", aso1.traditionalMonthEnglish)
            }
        }
    }

    @Test
    fun partialDatabaseIsRepairedFromAssets() = runBlocking {
        seed()
        val dao = database.calendarDao()
        // Simulate a truncated import: metadata gone while day rows remain.
        dao.deleteMetadata()
        val info = CalendarSeeder(
            context = context,
            database = database,
            dao = dao,
            expectedRegion = BuildConfig.REGION_ID,
            expectedDatasetId = BuildConfig.DATASET_ID
        ).seedIfNeeded()
        assertEquals(1096, info.dayCount)
        assertEquals(1096, dao.dayCount())
        assertNotNull(dao.getDay(LocalDate.of(2027, 3, 15).toEpochDay()))
    }

    @Test
    fun allReviewNeededFestivalsCarryNotesAndSourcesLoad() = runBlocking {
        seed()
        val dao = database.calendarDao()
        val reviewNeeded = dao.getFestivalsForDay(LocalDate.of(2027, 4, 15).toEpochDay())
            .filter { it.verificationStatus == "review-needed" }
        reviewNeeded.forEach { festival ->
            assertTrue("${festival.id} missing conflict note", !festival.notes.isNullOrBlank())
        }
        if (BuildConfig.REGION_ID == "malayalam") {
            assertTrue(
                dao.getFestivalsForDay(LocalDate.of(2026, 4, 15).toEpochDay())
                    .filter { it.verificationStatus == "review-needed" }
                    .all { !it.notes.isNullOrBlank() }
            )
        } else {
            assertTrue(
                dao.getFestivalsForDay(LocalDate.of(2026, 10, 20).toEpochDay())
                    .filter { it.verificationStatus == "review-needed" }
                    .all { !it.notes.isNullOrBlank() }
            )
        }
        val islamic2027 = dao.getFestivalsForDay(LocalDate.of(2027, 5, 17).toEpochDay())
            .firstOrNull { it.ruleId == "MOON-SIGHTING" }
        assertNotNull("Expected Bakrid 2027-05-17", islamic2027)
        assertTrue(
            "2027 Bakrid missing sighting description",
            islamic2027!!.descriptionEnglish?.contains("sighting", ignoreCase = true) == true
        )
    }

    @Test
    fun copyCataloguesAreHonestAboutOnlineHoroscope() {
        val ml = com.bharatcalendar.ui.copy.MalayalamCopy
        val gu = com.bharatcalendar.ui.copy.GujaratiCopy
        listOf(ml, gu).forEach { copy ->
            assertTrue(
                "${copy.regionId} aboutOffline must mention Horoscope internet usage",
                copy.aboutOffline.english.contains("horoscope", ignoreCase = true) &&
                    copy.aboutOffline.english.contains("internet", ignoreCase = true)
            )
            assertTrue(
                "${copy.regionId} horoscopeSourceEnglish must not claim machine translation",
                !copy.horoscopeSourceEnglish.english.contains("machine translated", ignoreCase = true)
            )
        }
    }
}
