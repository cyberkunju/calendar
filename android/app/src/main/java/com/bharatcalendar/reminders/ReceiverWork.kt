package com.bharatcalendar.reminders

import android.content.BroadcastReceiver
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Keeps a receiver alive while a short piece of suspending work finishes. */
fun BroadcastReceiver.runAsync(block: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
            withTimeoutOrNull(8_000) { block() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("IndiaCalendar", "Background calendar work failed", e)
        } finally {
            pending?.finish()
        }
    }
}
