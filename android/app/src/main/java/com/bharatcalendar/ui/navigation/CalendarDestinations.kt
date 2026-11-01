package com.bharatcalendar.ui.navigation

import androidx.annotation.DrawableRes
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.AppStrings
import com.bharatcalendar.ui.copy.Copy

/** Navigation Compose destinations. There are exactly three bottom destinations. */
object CalendarRoutes {
    const val CALENDAR = "calendar"
    const val TODAY = "today"
    const val FESTIVALS = "festivals"
    const val SETTINGS = "settings"

    val primaryRoutes = listOf(CALENDAR, TODAY, FESTIVALS)
}

data class CalendarDestination(
    val route: String,
    @param:DrawableRes val iconRes: Int
)

val PrimaryDestinations: List<CalendarDestination> = listOf(
    CalendarDestination(CalendarRoutes.CALENDAR, R.drawable.ic_nav_calendar),
    CalendarDestination(CalendarRoutes.TODAY, R.drawable.ic_nav_today),
    CalendarDestination(CalendarRoutes.FESTIVALS, R.drawable.ic_nav_festivals)
)

/** Label for a bottom destination in the active language mode. */
fun destinationLabel(route: String, strings: AppStrings): Copy = when (route) {
    CalendarRoutes.TODAY -> strings.copy.navToday
    CalendarRoutes.FESTIVALS -> strings.copy.navFestivals
    else -> strings.copy.navCalendar
}
