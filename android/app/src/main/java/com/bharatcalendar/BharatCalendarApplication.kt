package com.bharatcalendar

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import com.bharatcalendar.news.News
import com.bharatcalendar.reminders.Reminders
import com.bharatcalendar.widget.CalendarWidgets
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class BharatCalendarApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        News.schedule(this)

        // Warm the seed import while the system splash is still on screen. The UI
        // observes Room and will update when the transaction commits; if this fails,
        // the view model surfaces a recoverable error instead of crashing.
        applicationScope.launch(Dispatchers.IO) {
            runCatching { container.calendarRepository.ensureSeeded() }
                .onFailure { Log.e("IndiaCalendar", "Calendar seed import failed", it) }
        }
        // Reminders and widgets follow every change the user makes, and each start.
        applicationScope.launch(Dispatchers.IO) {
            container.settingsRepository.settings
                .distinctUntilChanged()
                .collect {
                    runCatching {
                        Reminders.sync(this@BharatCalendarApplication)
                        CalendarWidgets.updateAll(this@BharatCalendarApplication)
                    }.onFailure { Log.e("IndiaCalendar", "Reminder or widget refresh failed", it) }
                }
        }
    }
}
