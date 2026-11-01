package com.bharatcalendar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.bharatcalendar.model.RegionConfig

/**
 * The warm, printed-calendar palette from the design contract.
 *
 * Both regional flavours share the same paper/ink neutrals; only the accent comes
 * from [RegionConfig]. All text-bearing roles are checked against the WCAG 4.5:1
 * contrast target when the scheme is built (see [readableOn]), so a region accent can
 * never silently ship low-contrast text.
 */
object CalendarPalette {
    val Paper = Color(0xFFFBF7EF)
    val PaperWhite = Color(0xFFFFFDF8)
    val PaperTint = Color(0xFFF4EEE2)
    val PaperDeep = Color(0xFFECE3D2)
    val PaperEdge = Color(0xFFE1D7C3)

    val Ink = Color(0xFF201C16)
    val InkMuted = Color(0xFF5A5142)
    val InkFaint = Color(0xFF6E6555)
    val Outline = Color(0xFF8A8172)
    val OutlineSoft = Color(0xFFD8CEBB)

    val Night = Color(0xFF151412)
    val NightSurface = Color(0xFF1E1C19)
    val NightSurfaceHigh = Color(0xFF272420)
    val NightSurfaceHighest = Color(0xFF312D27)

    val NightInk = Color(0xFFEDE6DA)
    val NightInkMuted = Color(0xFFC6BDAE)
    val NightInkFaint = Color(0xFFA89F8F)
    val NightOutline = Color(0xFF8F877A)
    val NightOutlineSoft = Color(0xFF48433B)

    val ErrorLight = Color(0xFF9A2B24)
    val ErrorDark = Color(0xFFF2B8B5)
    val ErrorContainerLight = Color(0xFFF7E2DF)
    val ErrorContainerDark = Color(0xFF4A211C)
}

/** Ratio used by the printed-calendar palette for every text colour. */
private const val BodyTextContrast = 4.5f

/** Non-text contrast for rings, dots and outlines. */
private const val GraphicContrast = 3.0f

/**
 * Builds the Material 3 scheme for a region.
 *
 * The accent roles are derived from [RegionConfig.accentArgb] instead of being hard
 * coded per flavour, so Malayalam teal and Gujarati indigo both get correct
 * containers, inverse colours and dark-theme tints.
 */
fun buildCalendarColorScheme(regionConfig: RegionConfig, darkTheme: Boolean): ColorScheme {
    val accent = Color(regionConfig.accentArgb)
    val accentSecondary = Color(regionConfig.accentSecondaryArgb)
    return if (darkTheme) darkScheme(accent, accentSecondary) else lightScheme(accent, accentSecondary)
}

private fun lightScheme(accent: Color, accentSecondary: Color): ColorScheme {
    val paper = CalendarPalette.Paper
    val primaryContainer = mix(paper, accent, 0.16f)
    val secondaryContainer = mix(paper, accentSecondary, 0.20f)
    val tertiaryContainer = mix(paper, mix(accent, accentSecondary, 0.45f), 0.18f)
    val error = readableOn(CalendarPalette.ErrorLight, paper, darkBackground = false)
    val errorContainer = CalendarPalette.ErrorContainerLight
    return lightColorScheme(
        primary = accent,
        onPrimary = readableOn(Color.White, accent, darkBackground = false),
        primaryContainer = primaryContainer,
        onPrimaryContainer = readableOn(mix(accent, Color.Black, 0.25f), primaryContainer, false),
        inversePrimary = mix(accent, Color.White, 0.55f),
        secondary = readableOn(accentSecondary, paper, false),
        onSecondary = readableOn(Color.White, readableOn(accentSecondary, paper, false), false),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = readableOn(mix(accentSecondary, Color.Black, 0.35f), secondaryContainer, false),
        tertiary = readableOn(mix(accentSecondary, accent, 0.35f), paper, false),
        onTertiary = readableOn(Color.White, mix(accentSecondary, accent, 0.35f), false),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = readableOn(mix(mix(accentSecondary, accent, 0.35f), Color.Black, 0.35f), tertiaryContainer, false),
        background = paper,
        onBackground = CalendarPalette.Ink,
        surface = paper,
        onSurface = CalendarPalette.Ink,
        surfaceVariant = CalendarPalette.PaperTint,
        onSurfaceVariant = CalendarPalette.InkMuted,
        surfaceTint = accent,
        inverseSurface = CalendarPalette.Night,
        inverseOnSurface = CalendarPalette.NightInk,
        error = error,
        onError = readableOn(Color.White, error, false),
        errorContainer = errorContainer,
        onErrorContainer = readableOn(mix(CalendarPalette.ErrorLight, Color.Black, 0.35f), errorContainer, false),
        outline = readableOn(CalendarPalette.Outline, paper, false, GraphicContrast),
        outlineVariant = CalendarPalette.OutlineSoft,
        scrim = Color.Black,
        surfaceBright = mix(paper, Color.White, 0.45f),
        surfaceDim = mix(paper, CalendarPalette.Ink, 0.10f),
        surfaceContainerLowest = CalendarPalette.PaperWhite,
        surfaceContainerLow = mix(paper, Color.White, 0.30f),
        surfaceContainer = CalendarPalette.PaperTint,
        surfaceContainerHigh = CalendarPalette.PaperDeep,
        surfaceContainerHighest = CalendarPalette.PaperEdge
    )
}

private fun darkScheme(accent: Color, accentSecondary: Color): ColorScheme {
    val night = CalendarPalette.Night
    val primary = readableOn(mix(accent, Color.White, 0.55f), night, darkBackground = true)
    val primaryContainer = mix(CalendarPalette.NightSurface, accent, 0.36f)
    val secondary = readableOn(mix(accentSecondary, Color.White, 0.55f), night, true)
    val secondaryContainer = mix(CalendarPalette.NightSurface, accentSecondary, 0.26f)
    val tertiaryContainer = mix(CalendarPalette.NightSurface, mix(accent, accentSecondary, 0.45f), 0.30f)
    val error = readableOn(CalendarPalette.ErrorDark, night, true)
    val errorContainer = CalendarPalette.ErrorContainerDark
    return darkColorScheme(
        primary = primary,
        onPrimary = readableOn(mix(accent, Color.Black, 0.72f), primary, false),
        primaryContainer = primaryContainer,
        onPrimaryContainer = readableOn(mix(accent, Color.White, 0.80f), primaryContainer, true),
        inversePrimary = mix(accent, Color.Black, 0.15f),
        secondary = secondary,
        onSecondary = readableOn(mix(accentSecondary, Color.Black, 0.72f), secondary, false),
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = readableOn(mix(accentSecondary, Color.White, 0.82f), secondaryContainer, true),
        tertiary = readableOn(mix(accentSecondary, Color.White, 0.60f), night, true),
        onTertiary = readableOn(mix(accentSecondary, Color.Black, 0.72f), night, false),
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = readableOn(mix(mix(accentSecondary, accent, 0.35f), Color.White, 0.85f), tertiaryContainer, true),
        background = night,
        onBackground = CalendarPalette.NightInk,
        surface = night,
        onSurface = CalendarPalette.NightInk,
        surfaceVariant = CalendarPalette.NightSurfaceHigh,
        onSurfaceVariant = CalendarPalette.NightInkMuted,
        surfaceTint = primary,
        inverseSurface = CalendarPalette.Paper,
        inverseOnSurface = CalendarPalette.Ink,
        error = error,
        onError = readableOn(mix(CalendarPalette.ErrorDark, Color.Black, 0.80f), error, false),
        errorContainer = errorContainer,
        onErrorContainer = readableOn(mix(CalendarPalette.ErrorLight, Color.White, 0.55f), errorContainer, true),
        outline = readableOn(CalendarPalette.NightOutline, night, true, GraphicContrast),
        outlineVariant = CalendarPalette.NightOutlineSoft,
        scrim = Color.Black,
        surfaceBright = mix(night, Color.White, 0.10f),
        surfaceDim = mix(night, Color.Black, 0.30f),
        surfaceContainerLowest = mix(night, Color.Black, 0.35f),
        surfaceContainerLow = mix(night, Color.White, 0.025f),
        surfaceContainer = CalendarPalette.NightSurface,
        surfaceContainerHigh = CalendarPalette.NightSurfaceHigh,
        surfaceContainerHighest = CalendarPalette.NightSurfaceHighest
    )
}

private fun mix(start: Color, stop: Color, fraction: Float): Color = lerp(start, stop, fraction.coerceIn(0f, 1f))

/**
 * Nudges [color] towards black/white until it is readable on [background].
 *
 * The palette is generated rather than hand-tuned because each product flavour brings
 * its own accent; this keeps every scheme at or above [minimumContrast].
 */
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
