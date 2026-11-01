package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.navigation.CalendarRoutes

/**
 * Top app bar: regional calendar name on the month screen, the screen name elsewhere,
 * a Settings action on the three primary destinations and a Back arrow inside Settings.
 *
 * Built from primitives rather than Material's fixed-height TopAppBar so a two-line
 * title at extra-large text grows the bar instead of clipping. All icon-only buttons are
 * 48dp and carry content descriptions.
 */
@Composable
fun CalendarTopBar(
    currentRoute: String,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scheme = MaterialTheme.colorScheme
    val isSettingsRoute = currentRoute == CalendarRoutes.SETTINGS
    val title = when (currentRoute) {
        CalendarRoutes.TODAY -> strings.copy.navToday
        CalendarRoutes.FESTIVALS -> strings.copy.navFestivals
        CalendarRoutes.SETTINGS -> strings.copy.settings
        else -> strings.copy.appTitle
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(scheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .heightIn(min = 60.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSettingsRoute) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = strings.text(strings.copy.back),
                        tint = scheme.onBackground
                    )
                }
            } else {
                Spacer(Modifier.size(12.dp))
            }
            Text(
                text = strings.text(title),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (isSettingsRoute) {
                Spacer(Modifier.size(12.dp))
            } else {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = strings.text(strings.copy.settings),
                        tint = scheme.onBackground
                    )
                }
            }
        }
        HorizontalDivider(color = scheme.outlineVariant.copy(alpha = 0.55f))
    }
}
