package com.bharatcalendar.data

import android.content.Context
import android.database.sqlite.SQLiteException
import android.util.Log
import com.bharatcalendar.data.local.CalendarDao
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.data.local.SourceEntity
import com.bharatcalendar.data.seed.CalendarSeeder
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.DayDetails
import com.bharatcalendar.model.MonthData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.time.YearMonth

/**
 * Read-only source of truth for published calendar content.
 *
 * Every read waits for the one-time seed import, then observes Room. No network,
 * no background refresh, no user-visible loading spinner after first install.
 *
 * The Room database is derived content: if SQLite reports corruption the repository
 * closes it, deletes the files and rebuilds + re-seeds from the bundled asset once
 * before giving up. Recovery is serialized through [recoveryMutex] against an
 * immutable [DbHolder] snapshot so concurrent collectors cannot race a rebuild.
 * User data (settings, favourites) lives in DataStore and is untouched.
 */
class CalendarRepository(
    private val context: Context,
    private val regionId: String,
    private val datasetId: String? = null
) {
    private data class DbHolder(
        val database: CalendarDatabase,
        val dao: CalendarDao,
        val seeder: CalendarSeeder
    )

    private val recoveryMutex = Mutex()

    @Volatile
    private var holder: DbHolder = createHolder()

    private fun createHolder(): DbHolder {
        val db = CalendarDatabase.build(context)
        val dao = db.calendarDao()
        val seeder = CalendarSeeder(context, db, dao, regionId, datasetId)
        return DbHolder(db, dao, seeder)
    }

    suspend fun ensureSeeded(): DatasetInfo = withRecovery { it.seeder.seedIfNeeded() }

    suspend fun datasetInfo(): DatasetInfo = withRecovery { it.seeder.seedIfNeeded() }

    fun observeMonth(month: YearMonth): Flow<MonthData> = flow {
        val active = ensureReadyHolder()
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        emitAll(
            combine(
                active.dao.observeDays(start, end),
                active.dao.observeFestivals(start, end)
            ) { days, festivals -> MonthData(days, festivals) }
        )
    }.flowOn(Dispatchers.IO)

    fun observeDay(date: LocalDate): Flow<DayDetails> = flow {
        val active = ensureReadyHolder()
        emitAll(
            combine(
                active.dao.observeDay(date.toEpochDay()),
                active.dao.observeFestivalsForDay(date.toEpochDay())
            ) { day, festivals -> DayDetails(day, festivals) }
        )
    }.flowOn(Dispatchers.IO)

    fun observeAllFestivals(): Flow<List<FestivalEntity>> = flow {
        val active = ensureReadyHolder()
        emitAll(active.dao.observeAllFestivals())
    }.flowOn(Dispatchers.IO)

    fun observeAllSources(): Flow<List<SourceEntity>> = flow {
        val active = ensureReadyHolder()
        emitAll(active.dao.observeAllSources())
    }.flowOn(Dispatchers.IO)

    fun searchFestivals(query: String): Flow<List<FestivalEntity>> = flow {
        val active = ensureReadyHolder()
        emitAll(active.dao.searchFestivals(query.trim()))
    }.flowOn(Dispatchers.IO)

    suspend fun details(date: LocalDate): DayDetails = withRecovery { active ->
        DayDetails(
            day = active.dao.getDay(date.toEpochDay()),
            festivals = active.dao.getFestivalsForDay(date.toEpochDay())
        )
    }

    suspend fun source(sourceId: String): SourceEntity? = withRecovery { active ->
        active.dao.getSource(sourceId)
    }

    /**
     * Closes the derived database, deletes its files and rebuilds + re-seeds from
     * the bundled asset. Only published content lives here; user data is in DataStore.
     */
    suspend fun resetAndReseed(): DatasetInfo = recoveryMutex.withLock {
        val old = holder
        val fresh = rebuildLocked(old)
        fresh.seeder.seedIfNeeded()
    }

    private suspend fun rebuildLocked(failed: DbHolder): DbHolder {
        // Another coroutine already replaced the failed instance while we waited.
        if (holder !== failed) return holder
        runCatching { failed.database.close() }
        context.deleteDatabase(DATABASE_NAME)
        val fresh = createHolder()
        holder = fresh
        return fresh
    }

    private suspend fun ensureReadyHolder(): DbHolder {
        val current = holder
        return try {
            current.seeder.seedIfNeeded()
            current
        } catch (e: CancellationException) {
            throw e
        } catch (e: SQLiteException) {
            Log.e(TAG, "Calendar database corrupt; rebuilding from bundled seed", e)
            val rebuilt = recoveryMutex.withLock { rebuildLocked(current) }
            rebuilt.seeder.seedIfNeeded()
            rebuilt
        }
    }

    private suspend fun <T> withRecovery(block: suspend (DbHolder) -> T): T {
        val current = holder
        return try {
            block(current)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SQLiteException) {
            Log.e(TAG, "Calendar database corrupt; rebuilding from bundled seed", e)
            val rebuilt = recoveryMutex.withLock {
                val fresh = rebuildLocked(current)
                fresh.seeder.seedIfNeeded()
                fresh
            }
            block(rebuilt)
        }
    }

    private companion object {
        const val TAG = "IndiaCalendar"
        const val DATABASE_NAME = "calendar.db"
    }
}
