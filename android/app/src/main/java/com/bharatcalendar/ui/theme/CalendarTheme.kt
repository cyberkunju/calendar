package com.bharatcalendar.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.bharatcalendar.model.RegionConfig
import com.bharatcalendar.model.TextSizeOption
import com.bharatcalendar.model.ThemeMode

/** Calendar roles that Material 3 does not model. */
@Immutable
data class CalendarAccents(
    /** Sunday, holiday and festival text. */
    val red: Color,
    /** The filled marker behind today's date. */
    val redFill: Color,
    val onRedFill: Color,
    val rule: Color,
    val ruleStrong: Color,
    /** Quiet fill for the weekday row. */
    val subtle: Color,
    /** Header band: red by day, charcoal at night. */
    val masthead: Color,
    val onMasthead: Color,
    /** Hairline that separates the night header from the page. */
    val mastheadRule: Color
)

val LocalCalendarAccents = staticCompositionLocalOf {
    CalendarAccents(
        red = Color.Unspecified,
        redFill = Color.Unspecified,
        onRedFill = Color.Unspecified,
        rule = Color.Unspecified,
        ruleStrong = Color.Unspecified,
        subtle = Color.Unspecified,
        masthead = Color.Unspecified,
        onMasthead = Color.Unspecified,
        mastheadRule = Color.Unspecified
    )
}

@Composable
fun CalendarTheme(
    regionConfig: RegionConfig,
    themeMode: ThemeMode,
    textSize: TextSizeOption,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = remember(
        regionConfig.accentArgb,
        darkTheme
    ) {
        buildCalendarColorScheme(regionConfig, darkTheme)
    }
    val accents = remember(colorScheme, darkTheme) {
        val brandRed = Color(regionConfig.accentArgb)
        CalendarAccents(
            red = colorScheme.primary,
            redFill = brandRed,
            onRedFill = Color.White,
            rule = colorScheme.outlineVariant,
            ruleStrong = colorScheme.outline,
            subtle = colorScheme.surfaceContainer,
            masthead = if (darkTheme) colorScheme.surface else brandRed,
            onMasthead = if (darkTheme) colorScheme.onSurface else Color.White,
            mastheadRule = if (darkTheme) colorScheme.outlineVariant else brandRed
        )
    }

    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity, textSize) {
        Density(baseDensity.density, baseDensity.fontScale * textSize.scale)
    }

    ApplySystemBarAppearance(darkTheme = darkTheme)

    CompositionLocalProvider(
        LocalDensity provides scaledDensity,
        LocalCalendarAccents provides accents
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalendarTypography,
            shapes = CalendarShapes,
            content = content
        )
    }
}

@Composable
private fun ApplySystemBarAppearance(darkTheme: Boolean) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    val activity = remember(view) { view.context.findActivity() } ?: return
    SideEffect {
        val window = activity.window
        val controller = WindowCompat.getInsetsController(window, view)
        // The header is red or charcoal, so status-bar icons are always light.
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = !darkTheme
        // Every screen paints its own background behind the system buttons. The
        // automatic scrim only washed out the red masthead corner in landscape.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            @Suppress("DEPRECATION")
            window.navigationBarColor = (
                if (darkTheme) CalendarPalette.Night else CalendarPalette.Paper
                ).toArgb()
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
