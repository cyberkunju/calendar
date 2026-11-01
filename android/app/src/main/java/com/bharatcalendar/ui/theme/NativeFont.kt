package com.bharatcalendar.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.bharatcalendar.R

/**
 * Region-specific print face, bundled as flavour resources with the same resource
 * name. Noto Serif Malayalam/Gujarati gives headings and labels the weight and
 * contrast of a printed almanac without forcing every body string into a serif.
 */
val NativeSerif: FontFamily = FontFamily(
    Font(R.font.noto_serif_native_regular, FontWeight.Normal),
    Font(R.font.noto_serif_native_bold, FontWeight.Bold)
)
