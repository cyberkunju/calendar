package com.bharatcalendar.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * One civil day with its regional traditional-date representation.
 *
 * This is both the Room row and the JSON DTO consumed from the versioned seed, so the
 * pipeline contract and the runtime schema cannot silently drift apart.
 */
@Serializable
@Entity(
    tableName = "day",
    indices = [Index(value = ["date"], unique = true)]
)
data class DayEntity(
    @PrimaryKey val epochDay: Long,
    val date: String,
    val gregorianYear: Int,
    val gregorianMonth: Int,
    val gregorianDay: Int,
    val weekdayIso: Int,
    val traditionalYear: Int,
    val traditionalYearLabelNative: String,
    val traditionalMonthIndex: Int,
    val traditionalMonthNative: String,
    val traditionalMonthEnglish: String,
    val traditionalDay: Int,
    val traditionalDateNative: String,
    val traditionalDateEnglish: String,
    val pakshaNative: String? = null,
    val pakshaEnglish: String? = null,
    val tithiIndex: Int? = null,
    val tithiNative: String? = null,
    val tithiEnglish: String? = null,
    val nakshatraIndex: Int? = null,
    val nakshatraNative: String? = null,
    val nakshatraEnglish: String? = null,
    val sunrise: String? = null,
    val sunset: String? = null,
    val rahukalamStart: String? = null,
    val rahukalamEnd: String? = null,
    val gulikakalamStart: String? = null,
    val gulikakalamEnd: String? = null,
    val yamagandamStart: String? = null,
    val yamagandamEnd: String? = null,
    val isHoliday: Boolean = false,
    val isFestival: Boolean = false,
    val festivalCount: Int = 0,
    val primaryFestivalNative: String? = null,
    val primaryFestivalEnglish: String? = null,
    val dataStatus: String = "calculated"
)

@Serializable
@Entity(
    tableName = "festival",
    indices = [Index(value = ["epochDay"]), Index(value = ["sourceId"])]
)
data class FestivalEntity(
    @PrimaryKey val id: String,
    val epochDay: Long,
    val date: String,
    val nameNative: String,
    val nameEnglish: String,
    val category: String,
    val isPublicHoliday: Boolean = false,
    val descriptionNative: String? = null,
    val descriptionEnglish: String? = null,
    val sourceId: String,
    val verificationStatus: String = "calculated",
    /** Primary-label rank from the pipeline (regional major > national > other). */
    val priority: Int = 0,
    /** Rule that produced this date (provenance; kept for auditability). */
    val ruleId: String = "",
    /** Conflict note for review-needed rows (research record, not shown to readers). */
    val notes: String? = null,
    /** The other date some sources give (ISO), for review-needed rows. */
    val altDate: String? = null
)

@Serializable
@Entity(tableName = "source")
data class SourceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val publisher: String,
    val url: String,
    val accessedOn: String,
    val notes: String? = null
)

@Entity(tableName = "metadata")
data class MetadataEntity(
    @PrimaryKey val key: String,
    @ColumnInfo(name = "value") val value: String
)
