package com.bharatcalendar.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.ui.copy.Copy
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.navigation.CalendarDestination
import com.bharatcalendar.ui.navigation.PrimaryDestinations
import com.bharatcalendar.ui.navigation.destinationLabel
import com.bharatcalendar.ui.theme.LocalCalendarAccents

/**
 * Footer navigation: four icons drawn in one style, with a soft pill behind the
 * open tab. Each item stays at least 62dp tall for touch.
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
            PrimaryDestinations.forEach { destination ->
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
    val contentColor = if (selected) accents.red else scheme.onSurfaceVariant
    Column(
        modifier = modifier
            .heightIn(min = 62.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current
            )
            .padding(horizontal = 2.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 32.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) accents.holidayWash else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = destination.iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(25.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        FitText(
            text = strings.text(label),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 13.sp,
                letterSpacing = 0.sp
            ),
            color = contentColor,
            modifier = Modifier.fillMaxWidth(),
            // Low enough for "ഉത്സവങ്ങൾ" to stay whole at 200 % system text.
            minFontSize = 6.sp
        )
        strings.secondary(label)?.let { english ->
            FitText(
                text = english,
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
