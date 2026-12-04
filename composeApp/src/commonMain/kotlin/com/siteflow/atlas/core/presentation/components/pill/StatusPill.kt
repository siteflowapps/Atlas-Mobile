package com.siteflow.atlas.core.presentation.components.pill

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/** Semantic colour family for a [StatusPill]. */
enum class StatusTone { Warning, Info, Success, Danger, Neutral }

/**
 * Small rounded status chip — translucent tinted background with a solid label.
 * Reused for PR/PO statuses (Pending L1, Clarification, Released, …) and counts.
 */
@Composable
fun StatusPill(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors
    val toneColor: Color = when (tone) {
        StatusTone.Warning -> colors.warning
        StatusTone.Info    -> colors.info
        StatusTone.Success -> colors.success
        StatusTone.Danger  -> colors.error
        StatusTone.Neutral -> colors.secondaryText
    }

    Text(
        text = text,
        color = toneColor,
        fontSize = AppDimens.fontMd,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(toneColor.copy(alpha = 0.15f), RoundedCornerShape(AppDimens.radiusFull))
            .padding(horizontal = AppDimens.spaceMd, vertical = AppDimens.spaceXxs),
    )
}
