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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bharatcalendar.R
import com.bharatcalendar.ui.copy.LocalAppStrings
import com.bharatcalendar.ui.navigation.CalendarRoutes

/**
 * Vermilion masthead, like the top of a printed calendar. The colour extends behind
 * the status bar; the title stays white, never UI-accent-coloured text on paper.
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
    val eyebrow = when (currentRoute) {
        CalendarRoutes.CALENDAR -> strings.copy.appTitle.english
        else -> strings.copy.appTitle.native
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
                .heightIn(min = 48.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSettingsRoute) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = strings.text(strings.copy.back),
                        tint = accents.onMasthead
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_topbar_logo),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = strings.text(title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = strings.headingFont,
                        fontSize = 17.sp,
                        lineHeight = 21.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = accents.onMasthead,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                // The eyebrow is the English brand line under a native title. In
                // English mode it would repeat the title, and at very large font
                // scales it would be clipped by the masthead rule.
                val showEyebrow = currentRoute == CalendarRoutes.CALENDAR &&
                    !eyebrow.equals(strings.text(title), ignoreCase = true) &&
                    LocalDensity.current.fontScale < 1.5f
                if (showEyebrow) {
                    Text(
                        text = eyebrow.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.5.sp,
                            fontSize = 11.sp,
                            lineHeight = 13.sp
                        ),
                        color = accents.onMasthead,
                        maxLines = 1
                    )
                }
            }
            if (isSettingsRoute) {
                Spacer(Modifier.size(48.dp))
            } else {
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_topbar_settings),
                        contentDescription = strings.text(strings.copy.settings),
                        tint = Color.Unspecified,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(accents.mastheadRule)
        )
    }
}


