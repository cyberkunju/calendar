package com.bharatcalendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.bharatcalendar.ui.CalendarViewModel
import com.bharatcalendar.ui.IndiaCalendarApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    private val calendarViewModel: CalendarViewModel by viewModels { CalendarViewModel.Factory }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openRequestedDay(intent)
    }

    private fun openRequestedDay(intent: Intent?) {
        OpenDay.epochDay(intent)?.let {
            calendarViewModel.openFromOutside(LocalDate.ofEpochDay(it))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity keeps its own state; only a fresh start follows the intent.
        if (savedInstanceState == null) openRequestedDay(intent)
        enableEdgeToEdge()
        val regionConfig = (application as BharatCalendarApplication).container.regionConfig

        setContent {
            val lifecycleOwner = LocalLifecycleOwner.current
            val context = LocalContext.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        calendarViewModel.refreshToday()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            // While the app is in the foreground, "today" must roll over at midnight
            // and follow manual date / timezone changes without a pause/resume.
            DisposableEffect(lifecycleOwner, context) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(receiverContext: Context?, intent: Intent?) {
                        calendarViewModel.refreshToday()
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_DATE_CHANGED)
                    addAction(Intent.ACTION_TIME_CHANGED)
                    addAction(Intent.ACTION_TIMEZONE_CHANGED)
                }
                ContextCompat.registerReceiver(
                    context,
                    receiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
                val ticker = scope.launch {
                    while (isActive) {
                        val now = LocalDateTime.now()
                        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
                        val waitMs = Duration.between(now, nextMidnight).toMillis().coerceAtLeast(1_000L)
                        delay(waitMs)
                        calendarViewModel.refreshToday()
                    }
                }
                onDispose {
                    ticker.cancel()
                    scope.cancel()
                    runCatching { context.unregisterReceiver(receiver) }
                }
            }

            IndiaCalendarApp(
                viewModel = calendarViewModel,
                regionConfig = regionConfig
            )
        }
    }
}
