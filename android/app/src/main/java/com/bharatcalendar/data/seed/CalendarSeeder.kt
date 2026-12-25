package com.bharatcalendar.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.bharatcalendar.data.local.CalendarDao
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.data.local.MetadataEntity
import com.bharatcalendar.model.DatasetInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

/**
 * Loads the bundled, versioned seed exactly once and writes it into Room.
 *
 * The app ships JSON rather than a prepopulated SQLite file: Room owns the schema,
 * updates can be applied atomically, and there is no fragile identity-hash handshake
 * between the Python generator and Room.
 *
 * The Room database is derived content, so an existing database is only trusted
 * after an integrity check (metadata complete, dataset id current, day count and
 * coverage match, days contiguous and unique, festivals resolve to existing days).
 * A partial or stale database is replaced transactionally from the bundled asset.
 */
class CalendarSeeder(
    private val context: Context,
    private val database: CalendarDatabase,
    private val dao: CalendarDao,
    private val expectedRegion: String,
    private val expectedDatasetId: String? = null
) {
    private val mutex = Mutex()

    @Volatile
    private var cached: DatasetInfo? = null

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun seedIfNeeded(): DatasetInfo = mutex.withLock {
        cached?.let { return@withLock it }
        withContext(Dispatchers.IO) {
            if (dao.dayCount() > 0) {
                val existing = existingIfHealthy()
                if (existing != null) {
                    cached = existing
                    return@withContext existing
                }
            }

            val seed = readSeedFromAssets()
            validate(seed)
            val metadata = metadataFor(seed)
            database.withTransaction {
                dao.replaceCalendar(
                    days = seed.days,
                    festivals = seed.festivals,
                    sources = seed.sources,
                    metadata = metadata
                )
            }
            val info = DatasetInfo.fromMetadata(metadata)
            cached = info
            info
        }
    }

    /**
     * Returns the stored dataset only when it is complete and consistent with the
     * bundled build; otherwise null so the caller re-imports from assets.
     */
    private suspend fun existingIfHealthy(): DatasetInfo? {
        val metadata = dao.getMetadata()
        if (metadata.isEmpty()) return null
        val info = runCatching { DatasetInfo.fromMetadata(metadata) }.getOrNull() ?: return null
        if (expectedRegion.isNotEmpty() && info.region != expectedRegion) return null
        if (expectedDatasetId != null && info.datasetId != expectedDatasetId) return null
        if (dao.dayCount() != info.dayCount) return null
        if (dao.festivalCount() != info.festivalCount) return null
        val first = dao.firstEpochDay() ?: return null
        val last = dao.lastEpochDay() ?: return null
        val start = runCatching { LocalDate.parse(info.coverageStart).toEpochDay() }.getOrNull()
            ?: return null
        val end = runCatching { LocalDate.parse(info.coverageEnd).toEpochDay() }.getOrNull()
            ?: return null
        if (first != start || last != end) return null
        if (last - first + 1 != info.dayCount.toLong()) return null
        if (dao.distinctDayCount() != info.dayCount) return null
        if (dao.orphanFestivalCount() != 0) return null
        return info
    }

    private fun readSeedFromAssets(): CalendarSeedDto {
        val assetName = "calendar-2027.json"
        val text = try {
            context.assets.open(assetName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: Exception) {
            throw IllegalStateException(
                "Calendar data is missing from this build. Expected assets/$assetName. " +
                    "Run the Python pipeline before assembling the APK.",
                e
            )
        }
        return json.decodeFromString(CalendarSeedDto.serializer(), text)
    }

    private fun validate(seed: CalendarSeedDto) {
        check(seed.schemaVersion == 1) { "Unsupported seed schema ${seed.schemaVersion}" }
        check(seed.region == expectedRegion) {
            "Seed region '${seed.region}' does not match app region '$expectedRegion'"
        }
        check(expectedDatasetId == null || seed.datasetId == expectedDatasetId) {
            "Seed dataset '${seed.datasetId}' does not match build dataset '$expectedDatasetId'"
        }
        check(seed.days.isNotEmpty()) { "Seed contains no days" }
        val start = LocalDate.parse(seed.coverage.start)
        val end = LocalDate.parse(seed.coverage.end)
        check(!end.isBefore(start)) { "Coverage ends before it starts" }
        val expectedCount = end.toEpochDay() - start.toEpochDay() + 1
        check(seed.days.size.toLong() == expectedCount) {
            "Seed has ${seed.days.size} days but coverage requires $expectedCount"
        }
        check(seed.days.first().epochDay == start.toEpochDay()) { "Seed starts on the wrong day" }
        check(seed.days.last().epochDay == end.toEpochDay()) { "Seed ends on the wrong day" }
        // Contiguous, unique and internally consistent days.
        seed.days.forEachIndexed { index, day ->
            val expectedEpoch = start.toEpochDay() + index
            check(day.epochDay == expectedEpoch) {
                "Seed day ${day.date} is out of sequence (expected epoch $expectedEpoch)"
            }
            check(day.date == LocalDate.ofEpochDay(day.epochDay).toString()) {
                "Seed day ${day.date} does not match epoch ${day.epochDay}"
            }
            check(day.festivalCount >= 0) { "Seed day ${day.date} has a negative festival count" }
        }
        val dayEpochs = seed.days.mapTo(HashSet()) { it.epochDay }
        val festivalIds = HashSet<String>()
        val sourceIds = seed.sources.mapTo(HashSet()) { it.id }
        val perDay = HashMap<Long, Int>()
        seed.festivals.forEach { festival ->
            check(festivalIds.add(festival.id)) { "Duplicate festival id ${festival.id}" }
            check(festival.epochDay in dayEpochs) {
                "Festival ${festival.id} references a day outside the seed coverage"
            }
            check(festival.sourceId in sourceIds) {
                "Festival ${festival.id} references unknown source ${festival.sourceId}"
            }
            perDay.merge(festival.epochDay, 1, Int::plus)
        }
        seed.days.forEach { day ->
            check(day.festivalCount == (perDay[day.epochDay] ?: 0)) {
                "Seed day ${day.date} festivalCount ${day.festivalCount} != ${perDay[day.epochDay] ?: 0}"
            }
        }
    }

    private fun metadataFor(seed: CalendarSeedDto): List<MetadataEntity> = listOf(
        MetadataEntity("dataset_id", seed.datasetId),
        MetadataEntity("schema_version", seed.schemaVersion.toString()),
        MetadataEntity("region", seed.region),
        MetadataEntity("locale", seed.locale),
        MetadataEntity("timezone", seed.timezone),
        MetadataEntity("calendar_name_native", seed.calendarNameNative),
        MetadataEntity("calendar_name_english", seed.calendarNameEnglish),
        MetadataEntity("coverage_start", seed.coverage.start),
        MetadataEntity("coverage_end", seed.coverage.end),
        MetadataEntity("generated_at", seed.generatedAt),
        MetadataEntity("generator_version", seed.generatorVersion),
        MetadataEntity("verification", seed.verification),
        MetadataEntity("reference_location_name", seed.referenceLocation.name),
        MetadataEntity("reference_location_lat", seed.referenceLocation.lat.toString()),
        MetadataEntity("reference_location_lon", seed.referenceLocation.lon.toString()),
        MetadataEntity("day_count", seed.days.size.toString()),
        MetadataEntity("festival_count", seed.festivals.size.toString())
    )
}
