package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.navigation.CalendarRoutes

/**
 * Header of every screen but the month page: red by day, charcoal at night. The
 * colour extends behind the status bar.
 */
@Composable
fun CalendarTopBar(
    currentRoute: String,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val accents = com.bharatcalendar.ui.theme.LocalCalendarAccents.current
    val isSettingsRoute = currentRoute == CalendarRoutes.SETTINGS
    val title = when (currentRoute) {
        CalendarRoutes.TODAY -> strings.copy.navToday
        CalendarRoutes.FESTIVALS -> strings.copy.navFestivals
        CalendarRoutes.HOROSCOPE -> strings.copy.horoscopeTitle
        CalendarRoutes.SETTINGS -> strings.copy.settings
        else -> strings.copy.appTitle
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(accents.masthead)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                // In landscape the system buttons sit at the side; keep the
                // gear and back arrow clear of them and of camera cutouts.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                .heightIn(min = 56.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSettingsRoute) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_back),
                        contentDescription = strings.text(strings.copy.back),
                        tint = accents.onMasthead
                    )
                }
            } else {
                Spacer(Modifier.size(12.dp))
            }
            Text(
                text = strings.text(title),
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = strings.headingFont),
                color = accents.onMasthead,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (isSettingsRoute) {
                Spacer(Modifier.size(48.dp))
            } else {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_settings),
                        contentDescription = strings.text(strings.copy.settings),
                        tint = accents.onMasthead,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accents.mastheadRule)
        )
    }
}


