package com.bharatcalendar.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/** An outlined button in ink, the one button style of the app. */
@Composable
fun QuietButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int? = null,
    chevron: Boolean = false,
    color: Color = MaterialTheme.colorScheme.onSurface,
    /** The main action of a form is filled with ink. */
    filled: Boolean = false,
    enabled: Boolean = true
) {
    val shape = MaterialTheme.shapes.medium
    val ink = if (filled) MaterialTheme.colorScheme.surface else color
    val outline = if (color == MaterialTheme.colorScheme.onSurface) {
        LocalCalendarAccents.current.ruleStrong
    } else {
        color
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .alpha(if (enabled) 1f else 0.4f)
            .background(if (filled) color else Color.Transparent)
            .border(1.dp, outline, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = ink, maxLines = 2)
        if (chevron) {
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = ink,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** One connected control for switching between a few views. */
@Composable
fun <T> Segmented(
    options: List<T>,
    selected: T,
    label: (T) -> Copy,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val shape = MaterialTheme.shapes.medium
    val bilingual = options.any { strings.secondary(label(it)) != null }
    val density = LocalDensity.current
    val height = (if (bilingual) 58.dp else 48.dp) * density.fontScale.coerceIn(1f, 1.6f)
    val labelStyle = MaterialTheme.typography.labelLarge
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Equal parts, unless a label would have to shrink: then share by label width.
        val needed = options.map {
            measurer.measure(strings.text(label(it)), labelStyle, maxLines = 1).size.width +
                with(density) { 12.dp.toPx() }
        }
        val fitsEqually = needed.all { it <= constraints.maxWidth / options.size }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(shape)
                .border(1.dp, accents.ruleStrong, shape)
                .selectableGroup()
        ) {
            options.forEachIndexed { index, option ->
                if (index > 0) {
                    Box(Modifier.width(1.dp).fillMaxHeight().background(accents.ruleStrong))
                }
                val isSelected = option == selected
                val ink = if (isSelected) scheme.surface else scheme.onSurface
                Column(
                    modifier = Modifier
                        .weight(if (fitsEqually) 1f else needed[index])
                        .fillMaxHeight()
                        .background(if (isSelected) scheme.onSurface else scheme.surface)
                        .selectable(selected = isSelected, role = Role.Tab) { onSelect(option) }
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FitText(
                        text = strings.text(label(option)),
                        style = labelStyle,
                        color = ink,
                        modifier = Modifier.fillMaxWidth(),
                        minFontSize = 10.sp
                    )
                    strings.secondary(label(option))?.let {
                        FitText(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = ink,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/** A ruled grid of choices, drawn like the month table. */
@Composable
fun <T> PickerGrid(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    cellHeight: Dp,
    modifier: Modifier = Modifier,
    content: @Composable (option: T, color: Color) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val height = cellHeight * LocalDensity.current.fontScale.coerceIn(1f, 1.5f)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, accents.ruleStrong)
            .selectableGroup()
    ) {
        options.chunked(3).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
            Row(Modifier.fillMaxWidth().height(height)) {
                row.forEachIndexed { index, option ->
                    if (index > 0) {
                        Box(Modifier.width(1.dp).fillMaxHeight().background(accents.ruleStrong))
                    }
                    val isSelected = option == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (isSelected) scheme.onSurface else Color.Transparent)
                            .selectable(selected = isSelected, role = Role.RadioButton) {
                                onSelect(option)
                            }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        content(option, if (isSelected) scheme.surface else scheme.onSurface)
                    }
                }
            }
        }
    }
}

/** Says in words that a day is a public holiday. */
@Composable
fun HolidayLabel(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Text(
        text = strings.text(strings.copy.publicHoliday),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        color = LocalCalendarAccents.current.red
    )
}
