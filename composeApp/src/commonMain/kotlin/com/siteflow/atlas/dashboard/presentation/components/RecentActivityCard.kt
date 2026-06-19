package com.siteflow.atlas.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.notifications.domain.model.ActivityTone
import com.siteflow.atlas.notifications.domain.model.AppNotification

/** Home "Recent Activity" — in-app notifications as a tone-dot timeline. */
@Composable
fun RecentActivityCard(
    items: List<AppNotification>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors

    Column(modifier = modifier) {
        SectionHeader(title = AppStrings.DASH_RECENT_ACTIVITY)
        Spacer(Modifier.height(AppDimens.spaceLg))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .padding(top = AppDimens.spaceXs)
                            .size(AppDimens.spaceLg)
                            .clip(CircleShape)
                            .background(item.tone.toColor()),
                    )
                    Spacer(Modifier.width(AppDimens.spaceLg))
                    Text(
                        text = item.title,
                        color = colors.primaryText,
                        fontSize = AppDimens.fontLg,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(AppDimens.spaceMd))
                    Text(
                        text = DateUtils.isoToDisplayDate(item.at),
                        color = colors.secondaryText,
                        fontSize = AppDimens.fontMd,
                    )
                }
                if (index != items.lastIndex) Spacer(Modifier.height(AppDimens.spaceXl))
            }
        }
    }
}

@Composable
private fun ActivityTone.toColor(): Color {
    val colors = MaterialTheme.appColors
    return when (this) {
        ActivityTone.Success -> colors.success
        ActivityTone.Warning -> colors.warning
        ActivityTone.Info    -> colors.info
        ActivityTone.Danger  -> colors.error
        ActivityTone.Neutral -> colors.secondaryText
    }
}
