package com.bharatcalendar

import android.content.Context
import com.bharatcalendar.data.CalendarRepository
import com.bharatcalendar.data.SettingsRepository
import com.bharatcalendar.data.horoscope.HoroscopeRepository
import com.bharatcalendar.data.local.CalendarDatabase
import com.bharatcalendar.model.RegionConfig

/**
 * Small manual dependency container. No DI framework for an app this size.
 */
class AppContainer(context: Context) {

    private val applicationContext = context.applicationContext

    val calendarRepository: CalendarRepository by lazy {
        CalendarRepository(
            context = applicationContext,
            regionId = BuildConfig.REGION_ID,
            datasetId = BuildConfig.DATASET_ID
        )
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(applicationContext)
    }

    /** Online horoscope (kexhost API) + on-device translation cache. */
    val horoscopeRepository: HoroscopeRepository by lazy {
        HoroscopeRepository(applicationContext, BuildConfig.REGION_ID)
    }

    val regionConfig: RegionConfig = RegionConfig(
        id = BuildConfig.REGION_ID,
        uiLocale = BuildConfig.UI_LOCALE,
        accentArgb = parseColor(BuildConfig.ACCENT_HEX),
        accentSecondaryArgb = parseColor(BuildConfig.ACCENT_SECONDARY_HEX)
    )

    private fun parseColor(hex: String): Long {
        val cleaned = hex.removePrefix("#")
        return (0xFF000000L or cleaned.toLong(16))
    }
}
