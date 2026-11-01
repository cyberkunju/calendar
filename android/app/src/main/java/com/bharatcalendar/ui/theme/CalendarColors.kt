package com.bharatcalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.bharatcalendar.model.RegionConfig

/**
 * Print-almanac palette.
 *
 * The product is a paper calendar, not a dashboard: warm stock, black ink, one
 * vermilion accent and a restrained ochre secondary. All colour is flat; there are
 * no gradients, glass surfaces or decorative tints. Text roles are contrast-checked
 * by [readableOn], so regional accent changes cannot create unreadable text.
 */
object CalendarPalette {
    // Paper / ink
    val Paper = Color(0xFFF7F0E2)
    val PaperWhite = Color(0xFFFFFCF5)
    val PaperTint = Color(0xFFF0E7D7)
    val PaperDeep = Color(0xFFE6DBC8)
    val PaperEdge = Color(0xFFD7CAB4)

    val Ink = Color(0xFF1A1511)
    val InkMuted = Color(0xFF55483A)
    val InkFaint = Color(0xFF736553)
    val Outline = Color(0xFF8E7F6A)
    val Line = Color(0xFFCBBFA9)
    val LineStrong = Color(0xFF8E7F6A)

    val Vermilion = Color(0xFFB3261E)
    val VermilionDark = Color(0xFF8B1C17)
    val Ochre = Color(0xFF9C6A10)
    val SaffronInk = Color(0xFF7E5409)
    val OchreSoft = Color(0xFFE9D6AE)

    // Editorial fills
    val HolidayWash = Color(0xFFF3E1DC)
    val TodayWash = Color(0xFFF6EEDC)

    // Night edition: still paper and ink, just under a dark lamp.
    val Night = Color(0xFF14110E)
    val NightPaper = Color(0xFF1C1814)
    val NightPaperHigh = Color(0xFF26211B)
    val NightPaperHighest = Color(0xFF312A23)
    val NightInk = Color(0xFFF1E7D7)
    val NightInkMuted = Color(0xFFC7BAA7)
    val NightInkFaint = Color(0xFFA99B87)
    val NightLine = Color(0xFF4B4136)
    val NightLineStrong = Color(0xFF7A6B58)
    val NightVermilion = Color(0xFFF06A5E)
    val NightVermilionDeep = Color(0xFF3B1E1A)
    val NightOchre = Color(0xFFE0B45F)
    val NightHolidayWash = Color(0xFF2D1D1A)
    val NightTodayWash = Color(0xFF2C271E)

    val ErrorLight = Color(0xFF9A2B24)
    val ErrorDark = Color(0xFFF2B8B5)
    val ErrorContainerLight = Color(0xFFF7E2DF)
    val ErrorContainerDark = Color(0xFF4A211C)
}

private const val BodyTextContrast = 4.5f
private const val GraphicContrast = 3.0f

/** Builds the one scheme used by both regional products, with a regional accent. */
fun buildCalendarColorScheme(regionConfig: RegionConfig, darkTheme: Boolean): ColorScheme {
    val accent = Color(regionConfig.accentArgb)
    val secondary = Color(regionConfig.accentSecondaryArgb)
    return if (darkTheme) darkScheme(accent, secondary) else lightScheme(accent, secondary)
}

private fun lightScheme(accent: Color, accentSecondary: Color): ColorScheme {
    val paper = CalendarPalette.Paper
    val primary = readableOn(accent, paper, false)
    val secondary = readableOn(accentSecondary, paper, false)
    val container = CalendarPalette.PaperTint
    return lightColorScheme(
        primary = primary,
        onPrimary = readableOn(Color.White, primary, false),
        primaryContainer = CalendarPalette.HolidayWash,
        onPrimaryContainer = readableOn(CalendarPalette.VermilionDark, CalendarPalette.HolidayWash, false),
        inversePrimary = lerp(primary, Color.White, 0.55f),
        secondary = secondary,
        onSecondary = readableOn(Color.White, secondary, false),
        secondaryContainer = CalendarPalette.OchreSoft,
        onSecondaryContainer = readableOn(CalendarPalette.Ink, CalendarPalette.OchreSoft, false),
        tertiary = readableOn(CalendarPalette.Ochre, paper, false),
        onTertiary = readableOn(Color.White, CalendarPalette.Ochre, false),
        tertiaryContainer = CalendarPalette.PaperDeep,
        onTertiaryContainer = readableOn(CalendarPalette.Ink, CalendarPalette.PaperDeep, false),
        background = paper,
        onBackground = CalendarPalette.Ink,
        surface = paper,
        onSurface = CalendarPalette.Ink,
        surfaceVariant = CalendarPalette.PaperTint,
        onSurfaceVariant = readableOn(CalendarPalette.InkMuted, CalendarPalette.PaperTint, false),
        surfaceTint = primary,
        inverseSurface = CalendarPalette.NightPaper,
        inverseOnSurface = CalendarPalette.NightInk,
        error = CalendarPalette.ErrorLight,
        onError = Color.White,
        errorContainer = CalendarPalette.ErrorContainerLight,
        onErrorContainer = readableOn(CalendarPalette.ErrorLight, CalendarPalette.ErrorContainerLight, false),
        outline = readableOn(CalendarPalette.Outline, paper, false, GraphicContrast),
        outlineVariant = CalendarPalette.Line,
        scrim = Color.Black,
        surfaceBright = CalendarPalette.PaperWhite,
        surfaceDim = CalendarPalette.PaperDeep,
        surfaceContainerLowest = CalendarPalette.PaperWhite,
        surfaceContainerLow = CalendarPalette.PaperTint,
        surfaceContainer = container,
        surfaceContainerHigh = CalendarPalette.PaperDeep,
        surfaceContainerHighest = CalendarPalette.PaperEdge
    )
}

private fun darkScheme(accent: Color, accentSecondary: Color): ColorScheme {
    val night = CalendarPalette.Night
    val primary = readableOn(lerp(accent, Color.White, 0.55f), night, true)
    val secondary = readableOn(lerp(accentSecondary, Color.White, 0.55f), night, true)
    return darkColorScheme(
        primary = primary,
        onPrimary = readableOn(CalendarPalette.Night, primary, false),
        primaryContainer = CalendarPalette.NightVermilionDeep,
        onPrimaryContainer = readableOn(CalendarPalette.NightInk, CalendarPalette.NightVermilionDeep, true),
        inversePrimary = lerp(accent, Color.Black, 0.20f),
        secondary = secondary,
        onSecondary = readableOn(CalendarPalette.Night, secondary, false),
        secondaryContainer = CalendarPalette.NightPaperHigh,
        onSecondaryContainer = readableOn(CalendarPalette.NightInk, CalendarPalette.NightPaperHigh, true),
        tertiary = readableOn(CalendarPalette.NightOchre, night, true),
        onTertiary = readableOn(CalendarPalette.Night, CalendarPalette.NightOchre, false),
        tertiaryContainer = CalendarPalette.NightPaperHighest,
        onTertiaryContainer = readableOn(CalendarPalette.NightInk, CalendarPalette.NightPaperHighest, true),
        background = night,
        onBackground = CalendarPalette.NightInk,
        surface = night,
        onSurface = CalendarPalette.NightInk,
        surfaceVariant = CalendarPalette.NightPaperHigh,
        onSurfaceVariant = readableOn(CalendarPalette.NightInkMuted, CalendarPalette.NightPaperHigh, true),
        surfaceTint = primary,
        inverseSurface = CalendarPalette.Paper,
        inverseOnSurface = CalendarPalette.Ink,
        error = CalendarPalette.ErrorDark,
        onError = readableOn(CalendarPalette.Night, CalendarPalette.ErrorDark, false),
        errorContainer = CalendarPalette.ErrorContainerDark,
        onErrorContainer = readableOn(CalendarPalette.ErrorDark, CalendarPalette.ErrorContainerDark, true),
        outline = readableOn(CalendarPalette.NightLineStrong, night, true, GraphicContrast),
        outlineVariant = CalendarPalette.NightLine,
        scrim = Color.Black,
        surfaceBright = CalendarPalette.NightPaperHigh,
        surfaceDim = CalendarPalette.Night,
        surfaceContainerLowest = CalendarPalette.Night,
        surfaceContainerLow = CalendarPalette.NightPaper,
        surfaceContainer = CalendarPalette.NightPaperHigh,
        surfaceContainerHigh = CalendarPalette.NightPaperHighest,
        surfaceContainerHighest = CalendarPalette.NightPaperHighest
    )
}

private fun mix(start: Color, stop: Color, fraction: Float): Color =
    lerp(start, stop, fraction.coerceIn(0f, 1f))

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
