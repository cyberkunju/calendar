package com.bharatcalendar.ui.util

import android.content.Context
import android.content.Intent

/**
 * Opens the Android Sharesheet with plain text. Offline app: no links, no network.
 * Failures (rare: no share target) are swallowed so the UI never crashes.
 */
fun sharePlainText(context: Context, text: String, chooserTitle: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, chooserTitle)
    if (context !is android.app.Activity) {
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
}
