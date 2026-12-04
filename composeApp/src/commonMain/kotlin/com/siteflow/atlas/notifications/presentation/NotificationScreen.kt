package com.siteflow.atlas.notifications.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.notifications.domain.NotificationViewModel
import com.siteflow.atlas.notifications.domain.model.ActivityTone
import com.siteflow.atlas.notifications.domain.model.AppNotification
import org.koin.compose.koinInject

/** In-app notification feed. Title is provided by the caller's back bar. */
@Composable
fun NotificationScreen(
    modifier: Modifier = Modifier,
    viewModel: NotificationViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val colors = MaterialTheme.appColors

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.hasLoadedOnce,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize().background(colors.screenBackground)) {
            if (state.items.isEmpty()) {
                EmptyState(title = AppStrings.NOTIFICATIONS_EMPTY, description = AppStrings.NOTIFICATIONS_EMPTY_SUB)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppDimens.spaceXl),
                    verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                ) {
                    items(state.items, key = { it.id }) { NotificationRow(it) }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(item: AppNotification) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .padding(top = AppDimens.spaceXs)
                    .size(AppDimens.spaceMd)
                    .clip(CircleShape)
                    .background(toneColor(item.tone)),
            )
            Spacer(Modifier.size(AppDimens.spaceLg))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = colors.primaryText,
                    fontSize = AppDimens.fontLg,
                    fontWeight = if (item.isRead) FontWeight.Normal else FontWeight.SemiBold,
                )
                if (item.at.isNotBlank()) {
                    Spacer(Modifier.height(AppDimens.spaceXxs))
                    Text(
                        text = DateUtils.isoToDisplayDate(item.at),
                        color = colors.secondaryText,
                        fontSize = AppDimens.fontSm,
                    )
                }
            }
            if (!item.isRead) {
                Box(
                    modifier = Modifier
                        .padding(top = AppDimens.spaceXs)
                        .size(AppDimens.spaceSm)
                        .clip(CircleShape)
                        .background(colors.brandPrimary),
                )
            }
        }
    }
}

@Composable
private fun toneColor(tone: ActivityTone): Color {
    val colors = MaterialTheme.appColors
    return when (tone) {
        ActivityTone.Success -> colors.success
        ActivityTone.Warning -> colors.warning
        ActivityTone.Info -> colors.info
        ActivityTone.Danger -> colors.error
        ActivityTone.Neutral -> colors.secondaryText
    }
}
