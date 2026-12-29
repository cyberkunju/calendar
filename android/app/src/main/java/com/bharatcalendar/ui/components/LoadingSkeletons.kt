package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.LocalAppStrings

/**
 * Loading takes a moment at most, so the placeholder is just a few still lines
 * where text will appear.
 */
@Composable
private fun LoadingLines(modifier: Modifier) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .semantics {
                contentDescription = strings.text(strings.copy.loadingCalendar)
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        repeat(5) { SkeletonLine(widthFraction = if (it % 2 == 0) 0.9f else 0.6f, height = 16.dp) }
    }
}

@Composable
fun SkeletonLine(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    widthFraction: Float = 1f
) {
    Box(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceContainer)
    )
}

@Composable
fun CalendarSkeleton(modifier: Modifier = Modifier) = LoadingLines(modifier)

@Composable
fun ListSkeleton(modifier: Modifier = Modifier) = LoadingLines(modifier)

@Composable
fun TodaySkeleton(modifier: Modifier = Modifier) = LoadingLines(modifier)
