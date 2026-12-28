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

/** Print roles that Material 3 does not model. */
@Immutable
data class CalendarAccents(
    val festivalDot: Color,
    val favourite: Color,
    val holidayMarker: Color,
    val paper: Color,
    val rule: Color,
    val ruleStrong: Color,
    val red: Color,
    val holidayWash: Color,
    val festivalText: Color,
    val sunday: Color,
    /** Solid masthead / section-band fill. Deep maroon in dark mode, vermilion in light. */
    val masthead: Color,
    /** Text and icons drawn on [masthead]. */
    val onMasthead: Color,
    /** Thin rule under the masthead. */
    val mastheadRule: Color
)

val LocalCalendarAccents = staticCompositionLocalOf {
    CalendarAccents(
        festivalDot = Color.Unspecified,
        favourite = Color.Unspecified,
        holidayMarker = Color.Unspecified,
        paper = Color.Unspecified,
        rule = Color.Unspecified,
        ruleStrong = Color.Unspecified,
        red = Color.Unspecified,
        holidayWash = Color.Unspecified,
        festivalText = Color.Unspecified,
        sunday = Color.Unspecified,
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
        regionConfig.accentSecondaryArgb,
        darkTheme
    ) {
        buildCalendarColorScheme(regionConfig, darkTheme)
    }
    val accents = remember(colorScheme, darkTheme) {
        CalendarAccents(
            festivalDot = colorScheme.primary,
            favourite = colorScheme.secondary,
            holidayMarker = colorScheme.primary,
            paper = colorScheme.background,
            rule = colorScheme.outlineVariant,
            ruleStrong = colorScheme.outline,
            red = colorScheme.primary,
            holidayWash = if (darkTheme) CalendarPalette.NightHolidayWash else CalendarPalette.HolidayWash,
            festivalText = colorScheme.primary,
            sunday = colorScheme.primary,
            // In dark mode the scheme's primary is a light salmon for text on
            // charcoal. Filled surfaces (masthead, section bands, selected cell)
            // must stay deep maroon with light ink, so they use their own pair.
            masthead = if (darkTheme) CalendarPalette.NightVermilionDeep else colorScheme.primary,
            onMasthead = if (darkTheme) CalendarPalette.NightInk else colorScheme.onPrimary,
            mastheadRule = if (darkTheme) CalendarPalette.NightOchre else CalendarPalette.Ochre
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
        // The masthead is always vermilion, so status-bar icons are always light.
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
