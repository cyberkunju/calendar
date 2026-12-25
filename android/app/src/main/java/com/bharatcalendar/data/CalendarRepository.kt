package com.bharatcalendar.data

import android.content.Context
import android.database.sqlite.SQLiteException
import android.util.Log
import com.bharatcalendar.data.local.CalendarDao
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.data.local.SourceEntity
import com.bharatcalendar.data.seed.CalendarSeeder
import com.bharatcalendar.model.DatasetInfo
import com.bharatcalendar.model.DayDetails
import com.bharatcalendar.model.MonthData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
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
 * before giving up. User data (settings, favourites) lives in DataStore and is not
 * touched by this recovery.
 */
class CalendarRepository(
    private val context: Context,
    private val regionId: String,
    private val datasetId: String? = null
) {
    private var database: CalendarDatabase = CalendarDatabase.build(context)
    private var dao: CalendarDao = database.calendarDao()
    private var seeder: CalendarSeeder = CalendarSeeder(context, database, dao, regionId, datasetId)

    suspend fun ensureSeeded(): DatasetInfo = withRecovery { seeder.seedIfNeeded() }

    suspend fun datasetInfo(): DatasetInfo = withRecovery { seeder.seedIfNeeded() }

    fun observeMonth(month: YearMonth): Flow<MonthData> = flow {
        withRecovery { seeder.seedIfNeeded() }
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        emitAll(
            combine(
                dao.observeDays(start, end),
                dao.observeFestivals(start, end)
            ) { days, festivals -> MonthData(days, festivals) }
        )
    }.flowOn(Dispatchers.IO)

    fun observeDay(date: LocalDate): Flow<DayDetails> = flow {
        withRecovery { seeder.seedIfNeeded() }
        emitAll(
            combine(
                dao.observeDay(date.toEpochDay()),
                dao.observeFestivalsForDay(date.toEpochDay())
            ) { day, festivals -> DayDetails(day, festivals) }
        )
    }.flowOn(Dispatchers.IO)

    fun observeAllFestivals(): Flow<List<FestivalEntity>> = flow {
        withRecovery { seeder.seedIfNeeded() }
        emitAll(dao.observeAllFestivals())
    }.flowOn(Dispatchers.IO)

    fun searchFestivals(query: String): Flow<List<FestivalEntity>> = flow {
        withRecovery { seeder.seedIfNeeded() }
        emitAll(dao.searchFestivals(query.trim()))
    }.flowOn(Dispatchers.IO)

    suspend fun details(date: LocalDate): DayDetails = withRecovery {
        DayDetails(
            day = dao.getDay(date.toEpochDay()),
            festivals = dao.getFestivalsForDay(date.toEpochDay())
        )
    }

    suspend fun source(sourceId: String): SourceEntity? = withRecovery { dao.getSource(sourceId) }

    /**
     * Closes the derived database, deletes its files and rebuilds + re-seeds from
     * the bundled asset. Only published content lives here; user data is in DataStore.
     */
    suspend fun resetAndReseed(): DatasetInfo {
        runCatching { database.close() }
        context.deleteDatabase(DATABASE_NAME)
        database = CalendarDatabase.build(context)
        dao = database.calendarDao()
        seeder = CalendarSeeder(context, database, dao, regionId, datasetId)
        return seeder.seedIfNeeded()
    }

    private suspend fun <T> withRecovery(block: suspend () -> T): T = try {
        block()
    } catch (e: SQLiteException) {
        Log.e(TAG, "Calendar database corrupt; rebuilding from bundled seed", e)
        resetAndReseed()
        block()
    }

    private companion object {
        const val TAG = "IndiaCalendar"
        const val DATABASE_NAME = "calendar.db"
    }
}
