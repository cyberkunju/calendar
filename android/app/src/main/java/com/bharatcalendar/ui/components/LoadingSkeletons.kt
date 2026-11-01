package com.bharatcalendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bharatcalendar.ui.copy.LocalAppStrings

/**
 * Static loading skeletons. Deliberately not animated: the design contract forbids
 * infinite motion, and a calm placeholder is less distracting than a spinner.
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
    )
}

@Composable
fun SkeletonLine(
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    widthFraction: Float = 1f
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height)
    )
}

@Composable
fun CalendarSkeleton(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                contentDescription = strings.text(strings.copy.loadingCalendar)
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(78.dp),
            shape = MaterialTheme.shapes.large
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            SkeletonLine(widthFraction = 0.35f, height = 26.dp)
            Spacer(Modifier.weight(1f))
            SkeletonBox(modifier = Modifier.size(44.dp))
            Spacer(Modifier.width(8.dp))
            SkeletonBox(modifier = Modifier.size(44.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(7) {
                SkeletonBox(modifier = Modifier.weight(1f).height(14.dp))
            }
        }
        repeat(5) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(7) {
                    SkeletonBox(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ListSkeleton(
    modifier: Modifier = Modifier,
    rows: Int = 6
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics {
                contentDescription = strings.text(strings.copy.loadingCalendar)
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rows) {
            SurfaceRowSkeleton()
        }
    }
}

@Composable
private fun SurfaceRowSkeleton() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        SkeletonBox(modifier = Modifier.size(52.dp), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkeletonLine(widthFraction = 0.55f, height = 16.dp)
            SkeletonLine(widthFraction = 0.35f, height = 12.dp)
        }
    }
}

@Composable
fun TodaySkeleton(modifier: Modifier = Modifier) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .semantics {
                contentDescription = strings.text(strings.copy.loadingCalendar)
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SkeletonLine(widthFraction = 0.30f, height = 20.dp)
        SkeletonLine(widthFraction = 0.45f, height = 88.dp)
        SkeletonLine(widthFraction = 0.60f, height = 20.dp)
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            shape = MaterialTheme.shapes.large
        )
        SkeletonBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp),
            shape = MaterialTheme.shapes.large
        )
    }
}
