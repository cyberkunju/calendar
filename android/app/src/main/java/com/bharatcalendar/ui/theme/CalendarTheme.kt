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

/** Palette roles that Material 3 does not model, such as the festival dot. */
@Immutable
data class CalendarAccents(
    val festivalDot: Color,
    val favourite: Color,
    val holidayMarker: Color,
    val paper: Color
)

val LocalCalendarAccents = staticCompositionLocalOf {
    CalendarAccents(
        festivalDot = Color.Unspecified,
        favourite = Color.Unspecified,
        holidayMarker = Color.Unspecified,
        paper = Color.Unspecified
    )
}

/**
 * Applies the printed-calendar theme, the user's text-size preference and the
 * status/navigation-bar icon appearance.
 *
 * System bars are driven by the *app* theme, not the system theme: if the user picks
 * dark inside a light system (or the reverse), the bar icons are updated from a
 * [SideEffect] so they stay readable. Pre-Android-10 devices also get a navigation bar
 * colour that matches the app paper, because those versions cannot be fully
 * edge-to-edge.
 */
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
        val background = colorScheme.background
        CalendarAccents(
            festivalDot = readableOn(
                color = if (darkTheme) {
                    mix(colorScheme.secondary, Color.White, 0.10f)
                } else {
                    mix(colorScheme.secondary, Color.Black, 0.08f)
                },
                background = background,
                darkBackground = darkTheme,
                minimumContrast = 3f
            ),
            favourite = colorScheme.secondary,
            holidayMarker = colorScheme.primary,
            paper = background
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
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // API 26-28 cannot render a transparent navigation bar; match the paper
            // so the themed icons always sit on the app's own background.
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

private fun mix(start: Color, stop: Color, fraction: Float): Color =
    androidx.compose.ui.graphics.lerp(start, stop, fraction.coerceIn(0f, 1f))
