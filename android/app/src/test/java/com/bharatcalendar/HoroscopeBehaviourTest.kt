package com.bharatcalendar

import com.bharatcalendar.data.horoscope.HoroscopeContent
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.HoroscopeRepository
import com.bharatcalendar.data.horoscope.HoroscopeSection
import com.bharatcalendar.data.horoscope.RashiSign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.net.URLDecoder
import java.time.OffsetDateTime
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class HoroscopeBehaviourTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun json(sign: String, period: String) =
        """{"sign":"$sign","period":"$period","date_label":"x","rashi":"Mesha Rashi","positive":"ok","general":"ok"}"""

    private fun content(vararg bodies: String) = HoroscopeContent(
        sign = RashiSign.ARIES,
        period = HoroscopePeriod.DAILY,
        dateLabel = "",
        rashiLine = "Mesha Rashi · Ruled By Mars",
        sections = bodies.mapIndexed { index, body -> HoroscopeSection("positive$index", body) }
    )

    private fun echoTranslator(url: String): String {
        val q = URLDecoder.decode(url.substringAfter("q=").substringBefore("&"), "UTF-8")
        return """[[["TR:$q","$q",null,null,1]]]"""
    }

    @Test
    fun abandonedRequestReleasesTheCallerAndStillFillsTheCache() = runBlocking {
        val release = CountDownLatch(1)
        val calls = AtomicInteger(0)
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = {
                calls.incrementAndGet()
                release.await(10, TimeUnit.SECONDS)
                json("aries", "daily")
            },
            retryDelayMs = 0L
        )

        val request = async(Dispatchers.Default) { repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY) }
        while (calls.get() == 0) delay(10)
        // The socket is still blocked, yet cancelling returns promptly.
        withTimeout(2_000) { request.cancelAndJoin() }

        release.countDown()
        delay(500)
        val cached = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        assertTrue(cached.fromCache)
        assertEquals(1, calls.get())
    }

    @Test
    fun monthlyAndYearlyReadingsExpireWhenTheIstPeriodChanges() = runBlocking {
        var now = OffsetDateTime.parse("2026-12-31T23:30:00+05:30").toInstant().toEpochMilli()
        val calls = AtomicInteger(0)
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "gu",
            httpGetFn = { url ->
                calls.incrementAndGet()
                json("aries", url.substringAfter("period=").substringBefore("&"))
            },
            nowMs = { now },
            retryDelayMs = 0L
        )
        repo.fetch(RashiSign.ARIES, HoroscopePeriod.MONTHLY).getOrThrow()
        repo.fetch(RashiSign.ARIES, HoroscopePeriod.YEARLY).getOrThrow()
        assertEquals(2, calls.get())

        now += TimeUnit.HOURS.toMillis(1) // 00:30 on 1 January, still inside six hours
        assertFalse(repo.fetch(RashiSign.ARIES, HoroscopePeriod.MONTHLY).getOrThrow().fromCache)
        assertFalse(repo.fetch(RashiSign.ARIES, HoroscopePeriod.YEARLY).getOrThrow().fromCache)
        assertEquals(4, calls.get())
    }

    @Test
    fun translatedTextIsReusedFromTheCache() = runBlocking {
        val urls = CopyOnWriteArrayList<String>()
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { url -> urls.add(url); echoTranslator(url) },
            retryDelayMs = 0L
        )
        repo.translateContent(content("Good energy.", "Steady work."), languageIsEnglish = false)
        assertEquals(2, urls.size)
        val again = repo.translateContent(content("Good energy.", "Steady work."), languageIsEnglish = false)
        assertEquals(2, urls.size)
        assertEquals("TR:Good energy.", again.sections[0].body)
    }

    @Test
    fun rashiLineIsWrittenLocallyAndNeverMachineTranslated() = runBlocking {
        val urls = CopyOnWriteArrayList<String>()
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { url -> urls.add(url); echoTranslator(url) },
            retryDelayMs = 0L
        )
        val result = repo.translateContent(content("Good energy."), languageIsEnglish = false)
        assertEquals("മേടം രാശി · അധിപൻ: ചൊവ്വ", result.rashiLine)
        assertTrue(urls.none { it.contains("Mesha") })
        assertEquals(
            "Mesha Rashi · Ruled By Mars",
            repo.translateContent(content("Good energy."), languageIsEnglish = true).rashiLine
        )
    }

    @Test
    fun everySignHasANativeRashiLineInBothLanguages() {
        RashiSign.entries.forEach { sign ->
            val malayalam = sign.nativeRashiLine("ml")
            val gujarati = sign.nativeRashiLine("gu")
            assertTrue(malayalam.startsWith("${sign.malayalamName} രാശി · അധിപൻ: "))
            assertTrue(gujarati.startsWith("${sign.gujaratiName} રાશિ · સ્વામી: "))
        }
        assertEquals("સિંહ રાશિ · સ્વામી: સૂર્ય", RashiSign.LEO.nativeRashiLine("gu"))
    }
}
