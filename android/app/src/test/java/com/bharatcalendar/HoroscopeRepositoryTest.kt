package com.bharatcalendar

import com.bharatcalendar.data.horoscope.HoroscopeContent
import com.bharatcalendar.data.horoscope.HoroscopeError
import com.bharatcalendar.data.horoscope.HoroscopeException
import com.bharatcalendar.data.horoscope.HoroscopePeriod
import com.bharatcalendar.data.horoscope.HoroscopeRepository
import com.bharatcalendar.data.horoscope.HoroscopeSection
import com.bharatcalendar.data.horoscope.RashiSign
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.net.URLDecoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class HoroscopeRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun sampleJson(sign: String = "aries", period: String = "daily", text: String = "Good day."): String =
        """{"sign":"$sign","period":"$period","date_label":"28 Dec 2026","rashi":"Aries","positive":"$text"}"""

    @Test
    fun freshCacheHitIsNotMarkedOffline() = runBlocking {
        var now = 1_766_900_000_000L
        val calls = AtomicInteger(0)
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = {
                calls.incrementAndGet()
                sampleJson()
            },
            nowMs = { now },
            retryDelayMs = 0L
        )

        val first = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        assertFalse(first.fromCache)
        assertFalse(first.offline)
        assertEquals(1, calls.get())

        // 10 minutes later: fresh cache hit must NOT claim to be an offline copy.
        now += TimeUnit.MINUTES.toMillis(10)
        val second = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        assertTrue(second.fromCache)
        assertFalse(second.offline)
        assertEquals(1, calls.get())
    }

    @Test
    fun staleCacheFallbackOnNetworkErrorIsMarkedOffline() = runBlocking {
        var now = 1_766_900_000_000L
        var fail = false
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "gu",
            httpGetFn = {
                if (fail) throw HoroscopeException(HoroscopeError.NETWORK)
                sampleJson(text = "Steady progress.")
            },
            nowMs = { now },
            retryDelayMs = 0L
        )

        repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        now += TimeUnit.HOURS.toMillis(4)
        fail = true

        val fallback = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        assertTrue(fallback.fromCache)
        assertTrue(fallback.offline)
    }

    @Test
    fun forceRefreshBypassesFreshCacheAndPreservesServerError() = runBlocking {
        val calls = AtomicInteger(0)
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = {
                val n = calls.incrementAndGet()
                if (n == 1) sampleJson(text = "v1") else sampleJson(text = "v2")
            },
            retryDelayMs = 0L
        )

        val first = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY).getOrThrow()
        assertEquals("v1", first.raw.positive)

        val refreshed = repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY, forceRefresh = true).getOrThrow()
        assertFalse(refreshed.fromCache)
        assertEquals("v2", refreshed.raw.positive)
        assertEquals(2, calls.get())

        val errorRepo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { throw HoroscopeException(HoroscopeError.NOT_READY) },
            retryDelayMs = 0L
        )
        val failure = errorRepo.fetch(RashiSign.LEO, HoroscopePeriod.DAILY).exceptionOrNull() as HoroscopeException
        assertEquals(HoroscopeError.NOT_READY, failure.kind)
    }

    @Test
    fun partialTranslationFailureSetsPartialFlagAndBatchesCache() = runBlocking {
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { url ->
                val q = URLDecoder.decode(url.substringAfter("q=").substringBefore("&"), "UTF-8")
                if (q.contains("fail")) throw HoroscopeException(HoroscopeError.SERVER)
                """[[["TR:$q","$q",null,null,1]]]"""
            },
            retryDelayMs = 0L
        )

        val content = HoroscopeContent(
            sign = RashiSign.ARIES,
            period = HoroscopePeriod.DAILY,
            dateLabel = "28 Dec 2026",
            rashiLine = "Aries",
            sections = listOf(
                HoroscopeSection("positive", "Good energy."),
                HoroscopeSection("negative", "This should fail.")
            )
        )

        val result = repo.translateContent(content, languageIsEnglish = false)
        assertFalse(result.translated)
        assertTrue(result.partialTranslation)
        assertEquals("TR:Good energy.", result.sections[0].body)
        assertEquals("This should fail.", result.sections[1].body)
    }

    @Test
    fun splitForTranslationRespectsMaxChunkLength() {
        val longText = (1..20).joinToString(" ") {
            "Sentence number $it brings steady growth and thoughtful reflection."
        }
        val chunks = HoroscopeRepository.splitForTranslation(longText, maxChars = 450)
        assertTrue(chunks.size > 1)
        assertTrue(chunks.all { it.length <= 450 })
        assertEquals(longText, chunks.joinToString(" "))
    }

    @Test(expected = CancellationException::class)
    fun fetchPropagatesCancellationException(): Unit = runBlocking {
        val repo = HoroscopeRepository(
            cacheDir = tempFolder.newFolder(),
            targetLanguage = "ml",
            httpGetFn = { throw CancellationException("cancelled") },
            retryDelayMs = 0L
        )
        repo.fetch(RashiSign.ARIES, HoroscopePeriod.DAILY)
        Unit
    }
}
