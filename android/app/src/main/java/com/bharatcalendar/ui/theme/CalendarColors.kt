package com.bharatcalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import com.bharatcalendar.model.RegionConfig

/**
 * The colours of a printed wall calendar: white paper, black ink and one red.
 *
 * Every grey is neutral. Red has one job: it marks Sundays, holidays, festivals
 * and today, and fills the light theme's header. Selection is drawn in ink.
 * The night theme is neutral charcoal with red only in small areas.
 */
object CalendarPalette {
    val Paper = Color(0xFFFFFFFF)
    val PaperSubtle = Color(0xFFF4F4F4)
    val Ink = Color(0xFF141414)
    val InkMuted = Color(0xFF555555)
    val Line = Color(0xFFD9D9D9)
    val LineStrong = Color(0xFF8C8C8C)

    val Night = Color(0xFF121212)
    val NightSubtle = Color(0xFF1E1E1E)
    val NightInk = Color(0xFFE8E8E8)
    val NightInkMuted = Color(0xFFADADAD)
    val NightLine = Color(0xFF303030)
    val NightLineStrong = Color(0xFF6C6C6C)
}

private const val BodyTextContrast = 4.5f

/** Builds the one scheme every regional app uses, around its red. */
fun buildCalendarColorScheme(regionConfig: RegionConfig, darkTheme: Boolean): ColorScheme {
    val red = Color(regionConfig.accentArgb)
    return if (darkTheme) darkScheme(red) else lightScheme(red)
}

private fun lightScheme(red: Color): ColorScheme {
    val paper = CalendarPalette.Paper
    val subtle = CalendarPalette.PaperSubtle
    val ink = CalendarPalette.Ink
    val primary = readableOn(red, paper, false)
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = subtle,
        onPrimaryContainer = ink,
        inversePrimary = primary,
        secondary = ink,
        onSecondary = paper,
        secondaryContainer = subtle,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = paper,
        tertiaryContainer = subtle,
        onTertiaryContainer = ink,
        background = paper,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceVariant = subtle,
        onSurfaceVariant = CalendarPalette.InkMuted,
        surfaceTint = paper,
        inverseSurface = ink,
        inverseOnSurface = paper,
        error = primary,
        onError = Color.White,
        errorContainer = subtle,
        onErrorContainer = ink,
        outline = CalendarPalette.LineStrong,
        outlineVariant = CalendarPalette.Line,
        scrim = Color.Black,
        surfaceBright = paper,
        surfaceDim = subtle,
        surfaceContainerLowest = paper,
        surfaceContainerLow = paper,
        surfaceContainer = subtle,
        surfaceContainerHigh = subtle,
        surfaceContainerHighest = subtle
    )
}

private fun darkScheme(red: Color): ColorScheme {
    val night = CalendarPalette.Night
    val subtle = CalendarPalette.NightSubtle
    val ink = CalendarPalette.NightInk
    // Same hue at full brightness. Mixing white in instead would turn it salmon.
    val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(red.toArgb(), it) }
    val primary = readableOn(Color.hsv(hsv[0], 0.72f, 1f), night, true)
    return darkColorScheme(
        primary = primary,
        onPrimary = night,
        primaryContainer = subtle,
        onPrimaryContainer = ink,
        inversePrimary = red,
        secondary = ink,
        onSecondary = night,
        secondaryContainer = subtle,
        onSecondaryContainer = ink,
        tertiary = ink,
        onTertiary = night,
        tertiaryContainer = subtle,
        onTertiaryContainer = ink,
        background = night,
        onBackground = ink,
        surface = night,
        onSurface = ink,
        surfaceVariant = subtle,
        onSurfaceVariant = CalendarPalette.NightInkMuted,
        surfaceTint = night,
        inverseSurface = CalendarPalette.Paper,
        inverseOnSurface = CalendarPalette.Ink,
        error = primary,
        onError = night,
        errorContainer = subtle,
        onErrorContainer = ink,
        outline = CalendarPalette.NightLineStrong,
        outlineVariant = CalendarPalette.NightLine,
        scrim = Color.Black,
        surfaceBright = subtle,
        surfaceDim = night,
        surfaceContainerLowest = night,
        surfaceContainerLow = subtle, // sheets sit a step above the page
        surfaceContainer = subtle,
        surfaceContainerHigh = subtle,
        surfaceContainerHighest = subtle
    )
}

internal fun readableOn(
    color: Color,
    background: Color,
    darkBackground: Boolean,
    minimumContrast: Float = BodyTextContrast
): Color {
    val target = if (darkBackground) Color.White else Color.Black
    var candidate = color
    var step = 0
    while (contrastRatio(candidate, background) < minimumContrast && step < 24) {
        candidate = lerp(candidate, target, 0.10f)
        step++
    }
    return candidate
}

internal fun contrastRatio(foreground: Color, background: Color): Float {
    val first = foreground.luminance() + 0.05f
    val second = background.luminance() + 0.05f
    return if (first > second) first / second else second / first
}
