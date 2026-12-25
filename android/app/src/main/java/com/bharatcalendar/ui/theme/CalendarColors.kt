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
    // Clean white stock, black ink, one red accent. No cream/beige tints: the page
    // is a crisp modern calendar sheet, not aged paper.
    val Paper = Color(0xFFFFFFFF)
    val PaperWhite = Color(0xFFFFFFFF)
    val PaperTint = Color(0xFFF6F5F3)
    val PaperDeep = Color(0xFFEFEDE9)
    val PaperEdge = Color(0xFFE4E1DB)

    val Ink = Color(0xFF161616)
    val InkMuted = Color(0xFF5A5A5A)
    val InkFaint = Color(0xFF767676)
    val Outline = Color(0xFF8A8A8A)
    val Line = Color(0xFFE6E3DE)
    val LineStrong = Color(0xFFB8B2AA)

    val Vermilion = Color(0xFFC62828)
    val VermilionDark = Color(0xFF8E1B16)
    val Ochre = Color(0xFFC9973B)
    val SaffronInk = Color(0xFF7E5409)
    val OchreSoft = Color(0xFFF3E7C8)

    // Editorial fills
    val HolidayWash = Color(0xFFFDECEA)
    val TodayWash = Color(0xFFFFF3E0)

    // Night edition: near-black, warm ink, red accent.
    val Night = Color(0xFF0E0E0F)
    val NightPaper = Color(0xFF161617)
    val NightPaperHigh = Color(0xFF1E1E20)
    val NightPaperHighest = Color(0xFF27272A)
    val NightInk = Color(0xFFF3F1ED)
    val NightInkMuted = Color(0xFFB9B5AE)
    val NightInkFaint = Color(0xFF8F8B84)
    val NightLine = Color(0xFF2E2E31)
    val NightLineStrong = Color(0xFF55555A)
    val NightVermilion = Color(0xFFFF6B5E)
    val NightVermilionDeep = Color(0xFF4A1512)
    val NightOchre = Color(0xFFE0B45F)
    val NightHolidayWash = Color(0xFF2A1614)
    val NightTodayWash = Color(0xFF2A2018)

    val ErrorLight = Color(0xFFB3261E)
    val ErrorDark = Color(0xFFF2B8B5)
    val ErrorContainerLight = Color(0xFFFCE8E6)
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
