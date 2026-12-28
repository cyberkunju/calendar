package com.bharatcalendar.data.horoscope

import android.content.Context
import android.util.Log
import com.bharatcalendar.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.util.concurrent.ConcurrentHashMap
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
 *   MyMemory as a fallback) and cached on disk in a batched, LRU-bounded map,
 *   so each reading is translated once.
 * - Raw responses are cached for 3 hours (daily: until the IST date changes) and
 *   6 hours for monthly/yearly. Fresh cache hits are marked `offline = false`;
 *   only stale-cache fallbacks after a fetch failure set `offline = true`.
 * - Long strings are split into <=450-character chunks at sentence/word edges so
 *   GET query strings never exceed server limits.
 */
class HoroscopeRepository internal constructor(
    cacheDir: File,
    private val targetLanguage: String,
    private val httpGetFn: (String) -> String,
    private val nowMs: () -> Long = { System.currentTimeMillis() },
    private val retryDelayMs: Long = 700L,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    constructor(context: Context, regionId: String) : this(
        cacheDir = context.applicationContext.filesDir,
        targetLanguage = if (regionId == "gujarati") "gu" else "ml",
        httpGetFn = { url -> defaultHttpGet(url, "BharatCalendar/${BuildConfig.VERSION_NAME} (Android)") }
    )

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }
    private val cacheFile = File(cacheDir, "horoscope-cache.json")
    private val translationFile = File(cacheDir, "horoscope-translations.json")
    private val cacheMutex = Mutex()
    private val translationMutex = Mutex()

    private var memoryCache: LinkedHashMap<String, CacheEntry>? = null
    private var memoryTranslations: LinkedHashMap<String, String>? = null

    /**
     * Blocking socket calls ignore coroutine cancellation. They run here so a caller
     * that moves on (another rashi tapped) stops waiting at once; the request itself
     * finishes in the background and still fills the cache.
     */
    private val requestScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private suspend fun httpGet(url: String): String = requestScope.async { httpGetFn(url) }.await()

    // ------------------------------------------------------------------ fetch

    suspend fun fetch(
        sign: RashiSign,
        period: HoroscopePeriod,
        forceRefresh: Boolean = false
    ): Result<HoroscopeFetch> = withContext(ioDispatcher) {
        val key = "${period.apiKey}:${sign.apiKey}"
        val cached = getCacheEntry(key)
        if (!forceRefresh && cached != null && isFresh(cached, period)) {
            val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
            if (parsed != null) {
                return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = false))
            }
        }
        try {
            val raw = requestScope.async {
                val body = httpGetFn("$BASE_URL?period=${period.apiKey}&sign=${sign.apiKey}")
                val parsed = json.decodeFromString(HoroscopeRaw.serializer(), body)
                if (parsed.sign.isBlank() || parsed.period.isBlank()) {
                    null
                } else {
                    saveCacheEntry(key, body)
                    parsed
                }
            }.await()
            if (raw == null) {
                return@withContext Result.failure(HoroscopeException(HoroscopeError.PARSE))
            }
            Result.success(HoroscopeFetch(raw, fromCache = false, offline = false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: HoroscopeException) {
            if (cached != null) {
                val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
                if (parsed != null) {
                    return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = true))
                }
            }
            Result.failure(e)
        } catch (e: Exception) {
            runCatching { Log.w(TAG, "Horoscope fetch failed", e) }
            if (cached != null) {
                val parsed = runCatching { json.decodeFromString(HoroscopeRaw.serializer(), cached.payload) }.getOrNull()
                if (parsed != null) {
                    return@withContext Result.success(HoroscopeFetch(parsed, fromCache = true, offline = true))
                }
            }
            Result.failure(HoroscopeException(HoroscopeError.NETWORK))
        }
    }

    private fun isFresh(entry: CacheEntry, period: HoroscopePeriod): Boolean {
        val now = nowMs()
        val age = now - entry.savedAt
        if (age < 0) return false
        val saved = istDate(entry.savedAt)
        val current = istDate(now)
        return when (period) {
            HoroscopePeriod.DAILY ->
                age < TimeUnit.HOURS.toMillis(3) && saved == current
            HoroscopePeriod.MONTHLY ->
                age < TimeUnit.HOURS.toMillis(6) &&
                    saved.year == current.year && saved.month == current.month
            HoroscopePeriod.YEARLY ->
                age < TimeUnit.HOURS.toMillis(6) && saved.year == current.year
        }
    }

    private fun istDate(millis: Long) =
        Instant.ofEpochMilli(millis).atZone(ZoneId.of("Asia/Kolkata")).toLocalDate()

    // ------------------------------------------------------------------ cache

    private fun loadCacheLocked(): LinkedHashMap<String, CacheEntry> {
        memoryCache?.let { return it }
        val loaded = runCatching {
            if (!cacheFile.exists()) return@runCatching emptyMap()
            val text = cacheFile.readText(Charsets.UTF_8)
            if (text.isBlank()) return@runCatching emptyMap()
            json.decodeFromString<Map<String, CacheEntry>>(text)
        }.getOrDefault(emptyMap())
        return LinkedHashMap(loaded).also { memoryCache = it }
    }

    private suspend fun getCacheEntry(key: String): CacheEntry? = cacheMutex.withLock {
        loadCacheLocked()[key]
    }

    private suspend fun saveCacheEntry(key: String, payload: String) = cacheMutex.withLock {
        val map = loadCacheLocked()
        map.remove(key)
        map[key] = CacheEntry(nowMs(), payload)
        val trimmed = map.entries
            .sortedByDescending { it.value.savedAt }
            .take(MAX_CACHE_ENTRIES)
        val next = LinkedHashMap<String, CacheEntry>()
        trimmed.forEach { next[it.key] = it.value }
        memoryCache = next
        writeAtomically(cacheFile, json.encodeToString<Map<String, CacheEntry>>(next))
    }

    // ------------------------------------------------------------ translation

    /**
     * The "Mesha Rashi · Ruled By Mars" line is fixed per sign, so it is written here
     * in the app language instead of being machine-translated (which produced
     * "table sign" for Mesha).
     */
    fun localizeFixedText(content: HoroscopeContent): HoroscopeContent =
        content.copy(rashiLine = content.sign.nativeRashiLine(targetLanguage))

    /**
     * Translates the reading into the app language. English mode returns the
     * content unchanged. Sections that fail to translate stay in English; disk
     * writes are batched once per call.
     */
    suspend fun translateContent(content: HoroscopeContent, languageIsEnglish: Boolean): HoroscopeContent {
        if (languageIsEnglish) return content.copy(translated = true, partialTranslation = false)
        val texts = buildList {
            add(content.dateLabel)
            content.sections.forEach { add(it.body) }
            content.tarotCard?.let { add(it) }
            content.tarotBody?.let { add(it) }
            content.tarotCareer?.let { add(it) }
            content.tarotLove?.let { add(it) }
            content.tarotHealth?.let { add(it) }
            content.luckyColour?.let { add(it) }
        }.filter { it.isNotBlank() }.distinct()
        if (texts.isEmpty()) {
            return localizeFixedText(content).copy(translated = true, partialTranslation = false)
        }

        val cacheHits = HashMap<String, String>()
        translationMutex.withLock {
            val map = loadTranslationsLocked()
            texts.forEach { text ->
                val trimmed = text.trim()
                val key = cacheKey(trimmed)
                val hit = map[key]
                if (hit != null) {
                    // Refresh LRU order on read.
                    map.remove(key)
                    map[key] = hit
                    cacheHits[text] = hit
                }
            }
        }

        val pending = texts.filterNot { it in cacheHits }
        val semaphore = Semaphore(4)
        val fetched = ConcurrentHashMap<String, String>()
        try {
            coroutineScope {
                pending.map { text ->
                    async(ioDispatcher) {
                        semaphore.withPermit {
                            translateLongText(text.trim())?.let { fetched[text] = it }
                        }
                    }
                }.awaitAll()
            }
        } finally {
            // Keep what was already translated even if the reader switched away.
            if (fetched.isNotEmpty()) {
                withContext(NonCancellable) {
                    saveTranslationsBatch(fetched.entries.associate { cacheKey(it.key.trim()) to it.value })
                }
            }
        }

        val resolved: Map<String, String?> = texts.associateWith { cacheHits[it] ?: fetched[it] }
        fun tr(value: String?): String? = value?.let { resolved[it] ?: it }
        val successCount = resolved.values.count { it != null }
        val allTranslated = successCount == texts.size
        val partial = successCount in 1 until texts.size

        return localizeFixedText(content).copy(
            dateLabel = tr(content.dateLabel) ?: content.dateLabel,
            sections = content.sections.map { it.copy(body = tr(it.body) ?: it.body) },
            tarotCard = tr(content.tarotCard),
            tarotBody = tr(content.tarotBody),
            tarotCareer = tr(content.tarotCareer),
            tarotLove = tr(content.tarotLove),
            tarotHealth = tr(content.tarotHealth),
            luckyColour = tr(content.luckyColour),
            translated = allTranslated,
            partialTranslation = partial
        )
    }

    private suspend fun translateLongText(text: String): String? {
        val chunks = splitForTranslation(text, MAX_CHUNK_CHARS)
        if (chunks.isEmpty()) return null
        val translatedChunks = ArrayList<String>(chunks.size)
        for (chunk in chunks) {
            val piece = translateViaGoogle(chunk) ?: translateViaMyMemory(chunk) ?: return null
            translatedChunks.add(piece)
        }
        return translatedChunks.joinToString(" ").trim().takeIf { it.isNotEmpty() }
    }

    private suspend fun translateViaGoogle(text: String): String? {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=$targetLanguage&dt=t&q=$encoded"
        repeat(2) { attempt ->
            try {
                val body = httpGet(url)
                val segments = json.parseToJsonElement(body).jsonArray.firstOrNull() as? JsonArray ?: return null
                val out = StringBuilder()
                for (element in segments) {
                    val segment = element as? JsonArray ?: continue
                    val piece = segment.firstOrNull()?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (piece.isNotEmpty()) out.append(piece)
                }
                val result = out.toString().trim()
                if (result.isNotEmpty()) return result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                runCatching { Log.w(TAG, "Google translate attempt ${attempt + 1} failed", e) }
                if (attempt == 0 && retryDelayMs > 0) delay(retryDelayMs)
            }
        }
        return null
    }

    private suspend fun translateViaMyMemory(text: String): String? {
        if (text.length > MAX_CHUNK_CHARS) return null
        return try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=en|$targetLanguage"
            val body = httpGet(url)
            val result = json.parseToJsonElement(body)
                .jsonObject["responseData"]
                ?.jsonObject?.get("translatedText")
                ?.jsonPrimitive?.contentOrNull
                .orEmpty()
            result.takeIf { it.isNotBlank() && !it.startsWith("MYMEMORY WARNING", ignoreCase = true) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            runCatching { Log.w(TAG, "MyMemory translate failed", e) }
            null
        }
    }

    private fun loadTranslationsLocked(): LinkedHashMap<String, String> {
        memoryTranslations?.let { return it }
        val loaded = runCatching {
            if (!translationFile.exists()) return@runCatching emptyMap()
            val text = translationFile.readText(Charsets.UTF_8)
            if (text.isBlank()) return@runCatching emptyMap()
            json.decodeFromString(TranslationCache.serializer(), text).entries
        }.getOrDefault(emptyMap())
        return LinkedHashMap(loaded).also { memoryTranslations = it }
    }

    private suspend fun saveTranslationsBatch(additions: Map<String, String>) = translationMutex.withLock {
        val map = loadTranslationsLocked()
        additions.forEach { (key, value) ->
            map.remove(key)
            map[key] = value
        }
        while (map.size > MAX_TRANSLATION_ENTRIES) {
            val oldest = map.entries.first().key
            map.remove(oldest)
        }
        writeAtomically(translationFile, json.encodeToString(TranslationCache(map)))
    }

    private fun writeAtomically(target: File, content: String) {
        runCatching {
            target.parentFile?.mkdirs()
            val tmp = File(target.parentFile, "${target.name}.tmp")
            tmp.writeText(content, Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.writeText(content, Charsets.UTF_8)
                tmp.delete()
            }
        }.onFailure { runCatching { Log.w(TAG, "Could not write ${target.name}", it) } }
    }

    private fun cacheKey(text: String): String = "$targetLanguage|${sha256(text)}"

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(24)
    }

    internal companion object {
        const val TAG = "Horoscope"
        const val BASE_URL = "https://kexhost.com/api/astro/"
        const val MAX_CACHE_ENTRIES = 36
        const val MAX_TRANSLATION_ENTRIES = 400
        const val MAX_CHUNK_CHARS = 450

        /**
         * Splits long paragraphs on sentence boundaries (falling back to spaces, then
         * hard cuts) so every chunk fits within [maxChars].
         */
        fun splitForTranslation(text: String, maxChars: Int = MAX_CHUNK_CHARS): List<String> {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return emptyList()
            if (trimmed.length <= maxChars) return listOf(trimmed)
            val sentences = trimmed.split(Regex("(?<=[.!?।])\\s+"))
            val out = mutableListOf<String>()
            val current = StringBuilder()
            fun flush() {
                if (current.isNotEmpty()) {
                    out.add(current.toString().trim())
                    current.setLength(0)
                }
            }
            for (sentence in sentences) {
                val part = sentence.trim()
                if (part.isEmpty()) continue
                if (part.length > maxChars) {
                    flush()
                    var start = 0
                    while (start < part.length) {
                        val end = (start + maxChars).coerceAtMost(part.length)
                        val cut = if (end < part.length) {
                            val space = part.lastIndexOf(' ', end)
                            if (space > start) space else end
                        } else {
                            end
                        }
                        out.add(part.substring(start, cut).trim())
                        start = if (cut < part.length && part[cut] == ' ') cut + 1 else cut
                    }
                    continue
                }
                if (current.isNotEmpty() && current.length + 1 + part.length > maxChars) {
                    flush()
                }
                if (current.isNotEmpty()) current.append(' ')
                current.append(part)
            }
            flush()
            return out.filter { it.isNotEmpty() }
        }

        private fun defaultHttpGet(url: String, userAgent: String): String {
            val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 25_000
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", userAgent)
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
    }
}

class HoroscopeException(val kind: HoroscopeError) : Exception("Horoscope error: $kind")
