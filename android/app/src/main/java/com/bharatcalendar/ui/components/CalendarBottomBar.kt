package com.bharatcalendar.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.navigation.CalendarDestination
import com.bharatcalendar.ui.navigation.PrimaryDestinations
import com.bharatcalendar.ui.navigation.destinationLabel
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/**
 * Footer navigation, styled like a printed section index rather than a floating pill
 * bar: flat paper, hairline rule, red top marker on the selected section.
 * Each item stays at least 56dp tall for touch.
 */
@Composable
fun CalendarBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    Column(modifier = Modifier.fillMaxWidth().background(scheme.surface)) {
        HorizontalDivider(color = accents.ruleStrong, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrimaryDestinations.forEachIndexed { index, destination ->
                if (index > 0) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(34.dp)
                            .background(accents.rule)
                    )
                }
                CalendarNavigationItem(
                    destination = destination,
                    selected = destination.route == currentRoute,
                    label = destinationLabel(destination.route, LocalAppStrings.current),
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect(destination.route) }
                )
            }
        }
    }
}

@Composable
private fun CalendarNavigationItem(
    destination: CalendarDestination,
    selected: Boolean,
    label: Copy,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val accents = LocalCalendarAccents.current
    val contentColor = if (selected) scheme.primary else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = 58.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = LocalIndication.current
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) accents.red else Color.Transparent)
        )
        Column(
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Illustrated, full-colour tab art (not a tinted glyph). Selection is
            // carried by the red top marker, the bold red label and full opacity.
            Image(
                painter = painterResource(id = destination.iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(27.dp)
                    .alpha(if (selected) 1f else 0.82f)
            )
            Spacer(Modifier.height(2.dp))
            val allowTwoLines = LocalDensity.current.fontScale >= 1.3f
            Text(
                text = strings.text(label),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = com.bharatcalendar.ui.theme.NativeSerif,
                    fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold
                    else androidx.compose.ui.text.font.FontWeight.Medium
                ),
                color = contentColor,
                textAlign = TextAlign.Center,
                maxLines = if (allowTwoLines) 2 else 1,
                overflow = TextOverflow.Ellipsis
            )
            val secondary = strings.secondary(label)
            if (secondary != null) {
                Text(
                    text = secondary,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
