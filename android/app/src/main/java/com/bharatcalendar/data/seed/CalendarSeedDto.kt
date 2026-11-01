package com.bharatcalendar.data.seed

import com.bharatcalendar.data.local.DayEntity
import com.bharatcalendar.data.local.FestivalEntity
import com.bharatcalendar.data.local.SourceEntity
import kotlinx.serialization.Serializable

@Serializable
data class CalendarSeedDto(
    val schemaVersion: Int,
    val datasetId: String,
    val region: String,
    val locale: String,
    val timezone: String,
    val referenceLocation: ReferenceLocationDto,
    val calendarNameNative: String,
    val calendarNameEnglish: String,
    val coverage: CoverageDto,
    val generatedAt: String,
    val generatorVersion: String,
    val verification: String,
    val days: List<DayEntity>,
    val festivals: List<FestivalEntity> = emptyList(),
    val sources: List<SourceEntity> = emptyList()
)

@Serializable
data class ReferenceLocationDto(
    val name: String,
    val lat: Double,
    val lon: Double,
    val elevationM: Double = 0.0
)

@Serializable
data class CoverageDto(
    val start: String,
    val end: String
)
