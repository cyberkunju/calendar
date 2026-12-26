package com.bharatcalendar.data.horoscope

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.TimeUnit

@Serializable
private data class CacheEntry(val savedAt: Long, val payload: String)

@Serializable
private data class TranslationCache(val entries: Map<String, String> = emptyMap())

/**
 * Fetches the daily / monthly / yearly horoscope from the public kexhost API and
 * translates it into the app language.
 *
 * - The API returns English only. When the app is in Malayalam or Gujarati the
 *   English text is machine-translated (Google Translate public endpoint, with
 *   MyMemory as a fallback) and cached on disk, so a reading is translated once.
 * - Raw responses are cached for 3 hours (daily: until the IST date changes).
 * - Everything here is best-effort: any failure returns a typed [HoroscopeError]
 *   and the UI shows a retry card; the calendar itself stays fully offline.
 */
class HoroscopeRepository(
    context: Context,
    private val regionId: String
) {
    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }
    private val cacheFile = File(appContext.filesDir, "horoscope-cache.json")
    private val translationFile = File(appContext.filesDir, "horoscope-translations.json")
    private val cacheMutex = Mutex()
    private val translationMutex = Mutex()

    private val targetLanguage: String = if (regionId == "gujarati") "gu" else "ml"

    // ------------------------------------------------------------------ fetch

    suspend fun fetch(
        sign: RashiSign,
        period: HoroscopePeriod,
        forceRefresh: Boolean = false
    ): Result<HoroscopeFetch> = withContext(Dispatchers.IO) {
        val key = "${period.apiKey}:${sign.apiKey}"
        val cached = readCache()[key]
        if (!forceRefresh && cached != null && isFresh(cached, period)) {
            val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
            if (parsed != null) return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = true))
        }
        try {
            val body = httpGet("$BASE_URL?period=${period.apiKey}&sign=${sign.apiKey}")
            val raw = json.decodeFromString(HoroscopeRaw.serializer(), body)
            if (raw.sign.isBlank() || raw.period.isBlank()) {
                return@withContext Result.failure(HoroscopeException(HoroscopeError.PARSE))
            }
            saveCache(key, body)
            Result.success(HoroscopeFetch(raw, fromCache = false))
        } catch (e: HoroscopeException) {
            // Network failed: fall back to a stale cache entry if we have one.
            if (cached != null) {
                val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
                if (parsed != null) return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = true))
            }
            Result.failure(e)
        } catch (e: Exception) {
            Log.w(TAG, "Horoscope fetch failed", e)
            if (cached != null) {
                val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
                if (parsed != null) return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = true))
            }
            Result.failure(HoroscopeException(HoroscopeError.NETWORK))
        }
    }

    private fun isFresh(entry: CacheEntry, period: HoroscopePeriod): Boolean {
        val age = System.currentTimeMillis() - entry.savedAt
        if (age < 0) return false
        return when (period) {
            HoroscopePeriod.DAILY ->
                age < TimeUnit.HOURS.toMillis(3) && sameIstDate(entry.savedAt, System.currentTimeMillis())
            else -> age < TimeUnit.HOURS.toMillis(6)
        }
    }

    private fun sameIstDate(a: Long, b: Long): Boolean {
        val zone = ZoneId.of("Asia/Kolkata")
        return Instant.ofEpochMilli(a).atZone(zone).toLocalDate() ==
            Instant.ofEpochMilli(b).atZone(zone).toLocalDate()
    }

    private fun httpGet(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 25_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "BharatCalendar/2.1 (Android)")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code == 503) throw HoroscopeException(HoroscopeError.NOT_READY)
            if (code !in 200..299) throw HoroscopeException(HoroscopeError.SERVER)
            return body
        } catch (e: HoroscopeException) {
            throw e
        } catch (e: IOException) {
            throw HoroscopeException(HoroscopeError.NETWORK)
        } finally {
            connection.disconnect()
        }
    }

    // ------------------------------------------------------------------ cache

    private suspend fun readCache(): Map<String, CacheEntry> = cacheMutex.withLock {
        runCatching {
            if (!cacheFile.exists()) return@runCatching emptyMap()
            val text = cacheFile.readText(Charsets.UTF_8)
            if (text.isBlank()) return@runCatching emptyMap()
            json.decodeFromString<Map<String, CacheEntry>>(text)
        }.getOrDefault(emptyMap())
    }

    private suspend fun saveCache(key: String, payload: String) = cacheMutex.withLock {
        runCatching {
            val current = if (cacheFile.exists()) {
                runCatching { json.decodeFromString<Map<String, CacheEntry>>(cacheFile.readText(Charsets.UTF_8)) }
                    .getOrDefault(emptyMap())
            } else {
                emptyMap()
            }
            val updated = current.toMutableMap()
            updated[key] = CacheEntry(System.currentTimeMillis(), payload)
            // Keep the cache small: at most 36 entries (12 signs × 3 periods).
            val trimmed = updated.entries.sortedByDescending { it.value.savedAt }.take(36).associate { it.key to it.value }
            cacheFile.writeText(json.encodeToString(trimmed), Charsets.UTF_8)
        }.onFailure { Log.w(TAG, "Could not write horoscope cache", it) }
    }

    // ------------------------------------------------------------ translation

    /**
     * Translates the reading into the app language. English mode returns the
     * content unchanged. Sections that fail to translate stay in English.
     */
    suspend fun translateContent(content: HoroscopeContent, languageIsEnglish: Boolean): HoroscopeContent {
        if (languageIsEnglish) return content.copy(translated = true)
        val texts = buildList {
            add(content.dateLabel)
            add(content.rashiLine)
            content.sections.forEach { add(it.body) }
            content.tarotCard?.let { add(it) }
            content.tarotBody?.let { add(it) }
            content.tarotCareer?.let { add(it) }
            content.tarotLove?.let { add(it) }
            content.tarotHealth?.let { add(it) }
            content.luckyColour?.let { add(it) }
        }.filter { it.isNotBlank() }.distinct()
        if (texts.isEmpty()) return content.copy(translated = true)

        val semaphore = Semaphore(4)
        val translatedMap: Map<String, String?> = coroutineScope {
            texts.map { text ->
                async(Dispatchers.IO) {
                    semaphore.withPermit { text to translateText(text) }
                }
            }.awaitAll().toMap()
        }
        fun tr(value: String?): String? = value?.let { translatedMap[it] ?: it }
        val anyTranslated = translatedMap.values.any { it != null }
        return content.copy(
            dateLabel = tr(content.dateLabel) ?: content.dateLabel,
            rashiLine = tr(content.rashiLine) ?: content.rashiLine,
            sections = content.sections.map { it.copy(body = tr(it.body) ?: it.body) },
            tarotCard = tr(content.tarotCard),
            tarotBody = tr(content.tarotBody),
            tarotCareer = tr(content.tarotCareer),
            tarotLove = tr(content.tarotLove),
            tarotHealth = tr(content.tarotHealth),
            luckyColour = tr(content.luckyColour),
            translated = anyTranslated
        )
    }

    private suspend fun translateText(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return null
        val key = "$targetLanguage|${sha256(trimmed)}"
        readTranslationCache()[key]?.let { return it }
        val translated = translateViaGoogle(trimmed) ?: translateViaMyMemory(trimmed)
        if (translated != null) {
            saveTranslation(key, translated)
        }
        return translated
    }

    private suspend fun translateViaGoogle(text: String): String? {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=$targetLanguage&dt=t&q=$encoded"
        repeat(2) { attempt ->
            try {
                val body = httpGet(url)
                val array = JSONArray(body)
                val segments = array.optJSONArray(0) ?: return null
                val out = StringBuilder()
                for (i in 0 until segments.length()) {
                    val segment = segments.optJSONArray(i) ?: continue
                    val piece = segment.optString(0, "")
                    if (piece.isNotEmpty()) out.append(piece)
                }
                val result = out.toString().trim()
                if (result.isNotEmpty()) return result
            } catch (e: Exception) {
                Log.w(TAG, "Google translate attempt ${attempt + 1} failed", e)
                if (attempt == 0) delay(700)
            }
        }
        return null
    }

    private suspend fun translateViaMyMemory(text: String): String? {
        if (text.length > 450) return null
        return try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=en|$targetLanguage"
            val body = httpGet(url)
            val result = JSONObject(body).optJSONObject("responseData")?.optString("translatedText").orEmpty()
            result.takeIf { it.isNotBlank() && !it.startsWith("MYMEMORY WARNING", ignoreCase = true) }
        } catch (e: Exception) {
            Log.w(TAG, "MyMemory translate failed", e)
            null
        }
    }

    private suspend fun readTranslationCache(): Map<String, String> = translationMutex.withLock {
        runCatching {
            if (!translationFile.exists()) return@runCatching emptyMap()
            val text = translationFile.readText(Charsets.UTF_8)
            if (text.isBlank()) return@runCatching emptyMap()
            json.decodeFromString(TranslationCache.serializer(), text).entries
        }.getOrDefault(emptyMap())
    }

    private suspend fun saveTranslation(key: String, value: String) = translationMutex.withLock {
        runCatching {
            val current = if (translationFile.exists()) {
                runCatching { json.decodeFromString(TranslationCache.serializer(), translationFile.readText(Charsets.UTF_8)).entries }
                    .getOrDefault(emptyMap())
            } else {
                emptyMap()
            }
            val updated = current.toMutableMap()
            updated[key] = value
            // Keep the translation cache bounded (newest 400 entries).
            val trimmed = updated.entries.toList().takeLast(400).associate { it.key to it.value }
            translationFile.writeText(json.encodeToString(TranslationCache(trimmed)), Charsets.UTF_8)
        }.onFailure { Log.w(TAG, "Could not write translation cache", it) }
    }

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    private companion object {
        const val TAG = "Horoscope"
        const val BASE_URL = "https://kexhost.com/api/astro/"
    }
}

class HoroscopeException(val kind: HoroscopeError) : Exception("Horoscope error: $kind")
