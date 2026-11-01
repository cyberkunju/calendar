package com.bharatcalendar.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector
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
    val icon: ImageVector
)

val PrimaryDestinations: List<CalendarDestination> = listOf(
    CalendarDestination(CalendarRoutes.CALENDAR, Icons.Outlined.CalendarMonth),
    CalendarDestination(CalendarRoutes.TODAY, Icons.Outlined.Today),
    CalendarDestination(CalendarRoutes.FESTIVALS, Icons.Outlined.Celebration)
)

/** Label for a bottom destination in the active language mode. */
fun destinationLabel(route: String, strings: AppStrings): Copy = when (route) {
    CalendarRoutes.TODAY -> strings.copy.navToday
    CalendarRoutes.FESTIVALS -> strings.copy.navFestivals
    else -> strings.copy.navCalendar
}
