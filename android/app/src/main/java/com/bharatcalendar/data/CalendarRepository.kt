package com.bharatcalendar.data

import android.content.Context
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
 */
class CalendarRepository(
    context: Context,
    private val database: CalendarDatabase,
    private val dao: CalendarDao,
    regionId: String,
    datasetId: String? = null
) {
    private val seeder = CalendarSeeder(context, database, dao, regionId, datasetId)

    suspend fun ensureSeeded(): DatasetInfo = seeder.seedIfNeeded()

    suspend fun datasetInfo(): DatasetInfo = seeder.seedIfNeeded()

    fun observeMonth(month: YearMonth): Flow<MonthData> = flow {
        seeder.seedIfNeeded()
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
        seeder.seedIfNeeded()
        emitAll(
            combine(
                dao.observeDay(date.toEpochDay()),
                dao.observeFestivalsForDay(date.toEpochDay())
            ) { day, festivals -> DayDetails(day, festivals) }
        )
    }.flowOn(Dispatchers.IO)

    fun observeAllFestivals(): Flow<List<FestivalEntity>> = flow {
        seeder.seedIfNeeded()
        emitAll(dao.observeAllFestivals())
    }.flowOn(Dispatchers.IO)

    fun searchFestivals(query: String): Flow<List<FestivalEntity>> = flow {
        seeder.seedIfNeeded()
        emitAll(dao.searchFestivals(query.trim()))
    }.flowOn(Dispatchers.IO)

    suspend fun details(date: LocalDate): DayDetails = DayDetails(
        day = dao.getDay(date.toEpochDay()),
        festivals = dao.getFestivalsForDay(date.toEpochDay())
    )

    suspend fun source(sourceId: String): SourceEntity? = dao.getSource(sourceId)
}
