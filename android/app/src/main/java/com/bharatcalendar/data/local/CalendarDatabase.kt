package com.bharatcalendar.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DayEntity::class,
        FestivalEntity::class,
        SourceEntity::class,
        MetadataEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class CalendarDatabase : RoomDatabase() {

    abstract fun calendarDao(): CalendarDao

    companion object {
        private const val DATABASE_NAME = "calendar.db"

        fun build(context: Context): CalendarDatabase =
            Room.databaseBuilder(context, CalendarDatabase::class.java, DATABASE_NAME)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
