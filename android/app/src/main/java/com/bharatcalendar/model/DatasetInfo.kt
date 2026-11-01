package com.bharatcalendar.model

import androidx.compose.runtime.Immutable
import com.bharatcalendar.data.local.MetadataEntity

@Immutable
data class DatasetInfo(
    val datasetId: String,
    val region: String,
    val calendarNameNative: String,
    val calendarNameEnglish: String,
    val verification: String,
    val coverageStart: String,
    val coverageEnd: String,
    val generatedAt: String,
    val referenceLocationName: String,
    val referenceLocationLat: Double,
    val referenceLocationLon: Double,
    val dayCount: Int,
    val festivalCount: Int
) {
    companion object {
        fun fromMetadata(metadata: List<MetadataEntity>): DatasetInfo {
            val values = metadata.associate { it.key to it.value }
            fun required(key: String): String =
                values[key] ?: error("Missing calendar metadata key '$key'")
            return DatasetInfo(
                datasetId = required("dataset_id"),
                region = required("region"),
                calendarNameNative = required("calendar_name_native"),
                calendarNameEnglish = required("calendar_name_english"),
                verification = required("verification"),
                coverageStart = required("coverage_start"),
                coverageEnd = required("coverage_end"),
                generatedAt = required("generated_at"),
                referenceLocationName = required("reference_location_name"),
                referenceLocationLat = required("reference_location_lat").toDouble(),
                referenceLocationLon = required("reference_location_lon").toDouble(),
                dayCount = required("day_count").toInt(),
                festivalCount = required("festival_count").toInt()
            )
        }
    }
}

data class DayDetails(
    val day: com.bharatcalendar.data.local.DayEntity?,
    val festivals: List<com.bharatcalendar.data.local.FestivalEntity>
)

data class MonthData(
    val days: List<com.bharatcalendar.data.local.DayEntity>,
    val festivals: List<com.bharatcalendar.data.local.FestivalEntity>
)
