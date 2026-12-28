package com.bharatcalendar.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {

    @Query("SELECT COUNT(*) FROM day")
    suspend fun dayCount(): Int

    @Query("SELECT * FROM day WHERE epochDay = :epochDay LIMIT 1")
    fun observeDay(epochDay: Long): Flow<DayEntity?>

    @Query("SELECT * FROM day WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getDay(epochDay: Long): DayEntity?

    @Query(
        """
        SELECT * FROM day
        WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY epochDay
        """
    )
    fun observeDays(startEpochDay: Long, endEpochDay: Long): Flow<List<DayEntity>>

    @Query(
        """
        SELECT * FROM festival
        WHERE epochDay BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY epochDay, priority DESC, isPublicHoliday DESC, nameEnglish
        """
    )
    fun observeFestivals(startEpochDay: Long, endEpochDay: Long): Flow<List<FestivalEntity>>

    @Query("SELECT * FROM festival WHERE epochDay = :epochDay ORDER BY priority DESC, isPublicHoliday DESC, nameEnglish")
    fun observeFestivalsForDay(epochDay: Long): Flow<List<FestivalEntity>>

    @Query("SELECT * FROM festival WHERE epochDay = :epochDay ORDER BY priority DESC, isPublicHoliday DESC, nameEnglish")
    suspend fun getFestivalsForDay(epochDay: Long): List<FestivalEntity>

    @Query("SELECT * FROM festival ORDER BY epochDay, priority DESC, isPublicHoliday DESC, nameEnglish")
    fun observeAllFestivals(): Flow<List<FestivalEntity>>

    @Query(
        """
        SELECT * FROM festival
        WHERE (
            :query = ''
            OR nameNative LIKE '%' || :query || '%'
            OR nameEnglish LIKE '%' || :query || '%'
        )
        ORDER BY epochDay, priority DESC, isPublicHoliday DESC, nameEnglish
        """
    )
    fun searchFestivals(query: String): Flow<List<FestivalEntity>>

    @Query("SELECT * FROM festival WHERE id = :id LIMIT 1")
    suspend fun getFestival(id: String): FestivalEntity?

    @Query("SELECT * FROM source WHERE id = :id LIMIT 1")
    suspend fun getSource(id: String): SourceEntity?

    @Query("SELECT * FROM source ORDER BY publisher, title")
    fun observeAllSources(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM metadata")
    suspend fun getMetadata(): List<MetadataEntity>

    @Query("SELECT COUNT(*) FROM festival")
    suspend fun festivalCount(): Int

    @Query("SELECT MIN(epochDay) FROM day")
    suspend fun firstEpochDay(): Long?

    @Query("SELECT MAX(epochDay) FROM day")
    suspend fun lastEpochDay(): Long?

    @Query("SELECT COUNT(DISTINCT epochDay) FROM day")
    suspend fun distinctDayCount(): Int

    @Query("SELECT COUNT(*) FROM festival WHERE epochDay NOT IN (SELECT epochDay FROM day)")
    suspend fun orphanFestivalCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDays(days: List<DayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFestivals(festivals: List<FestivalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSources(sources: List<SourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMetadata(metadata: List<MetadataEntity>)

    @Query("DELETE FROM day")
    suspend fun deleteDays()

    @Query("DELETE FROM festival")
    suspend fun deleteFestivals()

    @Query("DELETE FROM source")
    suspend fun deleteSources()

    @Query("DELETE FROM metadata")
    suspend fun deleteMetadata()

    @Transaction
    suspend fun replaceCalendar(
        days: List<DayEntity>,
        festivals: List<FestivalEntity>,
        sources: List<SourceEntity>,
        metadata: List<MetadataEntity>
    ) {
        deleteDays()
        deleteFestivals()
        deleteSources()
        deleteMetadata()
        insertDays(days)
        insertFestivals(festivals)
        insertSources(sources)
        insertMetadata(metadata)
    }
}
