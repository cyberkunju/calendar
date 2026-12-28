package com.bharatcalendar.ui.components

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.ParentDataModifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Dialogs and bottom sheets live in their own window, which resets the density to
 * the system value and silently drops the in-app "Large / Extra large" setting.
 * Capture `LocalDensity.current` outside the window and re-apply it inside.
 */
@Composable
fun KeepTextScale(density: Density, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDensity provides density, content = content)
}

/**
 * One line that shrinks to fit instead of breaking a word in the middle
 * ("ഉത്സവങ്ങ / ൾ") or cutting it off.
 */
@Composable
fun FitText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    minFontSize: TextUnit = 8.sp
) {
    val maxFontSize = if (style.fontSize == TextUnit.Unspecified) 14.sp else style.fontSize
    BasicText(
        text = text,
        modifier = modifier,
        style = style.copy(color = color, textAlign = textAlign, lineHeight = 1.45.em),
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        autoSize = TextAutoSize.StepBased(
            minFontSize = minFontSize,
            maxFontSize = maxFontSize,
            stepSize = 0.5.sp
        )
    )
}

private data class FitPriority(val value: Int) : ParentDataModifier {
    override fun Density.modifyParentData(parentData: Any?): Any = this@FitPriority
}

/**
 * Lower numbers claim space first inside a [FitColumn]. Children sharing a number
 * are alternatives for one slot: the first that fits is shown (for example the
 * two-line name, then the one-line name, then a dot).
 */
fun Modifier.fitPriority(value: Int): Modifier = then(FitPriority(value))

/**
 * A horizontally centred column that places only the children that fit its height,
 * in declaration order, so a line of text is never sliced through the middle.
 */
@Composable
fun FitColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0, maxHeight = Constraints.Infinity)
        val placeables = measurables.map { it.measure(loose) }
        val keep = BooleanArray(placeables.size)
        var used = 0
        val filled = HashSet<Int>()
        measurables.indices
            .sortedBy { (measurables[it].parentData as? FitPriority)?.value ?: 0 }
            .forEach { index ->
                val slot = (measurables[index].parentData as? FitPriority)?.value
                if (slot != null && slot in filled) return@forEach
                if (used + placeables[index].height <= constraints.maxHeight) {
                    keep[index] = true
                    used += placeables[index].height
                    if (slot != null) filled += slot
                }
            }
        val width = if (constraints.hasBoundedWidth) {
            constraints.maxWidth
        } else {
            placeables.maxOfOrNull { it.width } ?: 0
        }
        layout(width, used.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            var y = 0
            placeables.forEachIndexed { index, placeable ->
                if (keep[index]) {
                    placeable.placeRelative((width - placeable.width) / 2, y)
                    y += placeable.height
                }
            }
        }
    }
}
