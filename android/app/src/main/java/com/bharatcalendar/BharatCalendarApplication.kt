package com.bharatcalendar

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BharatCalendarApplication : Application() {

    lateinit var container: AppContainer
        private set

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Warm the seed import while the system splash is still on screen. The UI
        // observes Room and will update when the transaction commits; if this fails,
        // the view model surfaces a recoverable error instead of crashing.
        applicationScope.launch(Dispatchers.IO) {
            runCatching { container.calendarRepository.ensureSeeded() }
                .onFailure { Log.e("IndiaCalendar", "Calendar seed import failed", it) }
        }
    }
}
