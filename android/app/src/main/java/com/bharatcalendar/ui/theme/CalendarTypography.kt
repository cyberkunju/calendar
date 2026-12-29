package com.bharatcalendar.ui.theme

import android.graphics.Typeface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Heavy narrow figures, as printed on Indian wall calendars. */
val NumeralFont: FontFamily =
    FontFamily(Typeface.create("sans-serif-condensed", Typeface.BOLD))

private fun style(size: TextUnit, line: TextUnit, weight: FontWeight = FontWeight.Normal) = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = weight,
    fontSize = size,
    lineHeight = line,
    letterSpacing = 0.sp
)

/**
 * A short scale: 13 for notes, 16 for reading, 20 and 24 for headings. Month
 * cells add 12, and dates use [NumeralFont] at 28, 44 and 72. Screens pick a
 * role instead of inventing sizes.
 */
val CalendarTypography: Typography = Typography(
    displayLarge = style(72.sp, 80.sp, FontWeight.Bold).copy(fontFamily = NumeralFont),
    displayMedium = style(44.sp, 50.sp, FontWeight.Bold).copy(fontFamily = NumeralFont),
    displaySmall = style(28.sp, 34.sp, FontWeight.Bold).copy(fontFamily = NumeralFont),
    headlineLarge = style(24.sp, 32.sp, FontWeight.Bold),
    headlineMedium = style(24.sp, 32.sp, FontWeight.Bold),
    headlineSmall = style(20.sp, 28.sp, FontWeight.Bold),
    titleLarge = style(20.sp, 28.sp, FontWeight.Bold),
    titleMedium = style(16.sp, 24.sp, FontWeight.Bold),
    titleSmall = style(16.sp, 24.sp, FontWeight.SemiBold),
    bodyLarge = style(16.sp, 24.sp),
    bodyMedium = style(16.sp, 24.sp),
    bodySmall = style(13.sp, 18.sp),
    labelLarge = style(16.sp, 22.sp, FontWeight.SemiBold),
    labelMedium = style(13.sp, 18.sp, FontWeight.Medium),
    labelSmall = style(13.sp, 18.sp, FontWeight.Medium)
)

/** Tables are square; controls and sheets are slightly rounded. */
val CalendarShapes: Shapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(16.dp)
)
