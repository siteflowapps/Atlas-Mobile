package com.siteflow.atlas.core.presentation.components.appbar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/**
 * App top bar used on the home surface: brand wordmark (with accent dot) on the
 * left, a notification bell (optional unread dot) and a circular avatar chip on
 * the right. All sizing/colour comes from the design tokens.
 */
@Composable
fun AtlasTopBar(
    avatarInitials: String,
    modifier: Modifier = Modifier,
    brand: String = AppStrings.APP_NAME,
    hasUnread: Boolean = false,
    onBellClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {},
) {
    val colors = MaterialTheme.appColors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.cardBackground)
            .height(AppDimens.topBarHeight)
            .padding(horizontal = AppDimens.spaceXl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // ── Brand wordmark with accent dot ─────────────────
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = brand,
                color = colors.primaryText,
                fontSize = AppDimens.font20,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = AppDimens.ls_neg72,
            )
            Box(
                modifier = Modifier
                    .padding(start = AppDimens.spaceXxs, top = AppDimens.spaceXs)
                    .size(AppDimens.dimen_3)
                    .clip(CircleShape)
                    .background(colors.accent),
            )
        }

        // ── Actions: bell + avatar ─────────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
        ) {
            Box(
                modifier = Modifier
                    .size(AppDimens.iconContainerSm)
                    .clip(RoundedCornerShape(AppDimens.radiusSm))
                    .clickable(onClick = onBellClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = AppStrings.NAV_HOME,
                    tint = colors.iconTint,
                    modifier = Modifier.size(AppDimens.iconSm),
                )
                if (hasUnread) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = AppDimens.spaceMd, end = AppDimens.spaceMd)
                            .size(AppDimens.spaceMd)
                            .clip(CircleShape)
                            .background(colors.warning)
                            .border(AppDimens.spaceXxs, colors.cardBackground, CircleShape),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(AppDimens.avatarSm)
                    .clip(CircleShape)
                    .background(colors.brandPrimary)
                    .clickable(onClick = onAvatarClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = avatarInitials,
                    color = colors.onBrandPrimary,
                    fontSize = AppDimens.fontMd,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
