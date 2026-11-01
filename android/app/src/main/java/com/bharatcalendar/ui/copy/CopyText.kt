package com.bharatcalendar.ui.copy

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/**
 * Renders a bilingual [Copy] according to the active language mode.
 *
 * - NATIVE: native line only.
 * - ENGLISH: English line only.
 * - BILINGUAL: native primary plus a smaller English secondary line, so the English
 *   never competes visually with the regional script.
 *
 * The container is a [Column] so callers can use it anywhere a label goes; text can
 * wrap and grow vertically, which keeps large text modes from clipping.
 */
@Composable
fun CopyText(
    value: Copy,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    secondaryStyle: TextStyle = MaterialTheme.typography.labelSmall,
    secondaryColor: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    heading: Boolean = false
) {
    val strings = LocalAppStrings.current
    val secondary = strings.secondary(value)
    val resolvedSecondaryColor =
        if (secondaryColor == Color.Unspecified) MaterialTheme.colorScheme.onSurfaceVariant else secondaryColor
    Column(modifier = modifier) {
        Text(
            text = strings.text(value),
            style = style,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = overflow,
            modifier = if (heading) Modifier.semantics { heading() } else Modifier
        )
        if (secondary != null) {
            Text(
                text = secondary,
                style = secondaryStyle,
                color = resolvedSecondaryColor,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow
            )
        }
    }
}
