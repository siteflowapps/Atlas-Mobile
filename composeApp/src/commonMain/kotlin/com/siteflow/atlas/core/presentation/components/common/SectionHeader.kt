package com.siteflow.atlas.core.presentation.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/**
 * Section title with an optional trailing count badge (e.g. "My Open Items  3").
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val colors = MaterialTheme.appColors

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceMd),
    ) {
        Text(
            text = title,
            color = colors.primaryText,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.SemiBold,
        )
        if (count != null) {
            Box(
                modifier = Modifier
                    .background(colors.brandPrimary.copy(alpha = 0.15f), RoundedCornerShape(AppDimens.radiusFull))
                    .padding(horizontal = AppDimens.spaceMd, vertical = AppDimens.spaceXxs),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    color = colors.brandPrimary,
                    fontSize = AppDimens.fontMd,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
