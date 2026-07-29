package com.siteflow.atlas.core.presentation.components.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/** A single coloured slice of a [SegmentedProgressBar]. */
data class ProgressSegment(val color: Color, val fraction: Float)

/**
 * Horizontal stacked bar. Segments are laid out by weight; any remaining space
 * shows the track colour. Used by the spend summary and PR progress rows.
 */
@Composable
fun SegmentedProgressBar(
    segments: List<ProgressSegment>,
    modifier: Modifier = Modifier,
    height: Dp = AppDimens.dimen_6,
    trackColor: Color = MaterialTheme.appColors.screenBackground,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(AppDimens.radiusFull))
            .background(trackColor),
    ) {
        segments.forEach { segment ->
            if (segment.fraction > 0f) {
                Box(
                    modifier = Modifier
                        .weight(segment.fraction)
                        .fillMaxHeight()
                        .background(segment.color),
                )
            }
        }
    }
}
