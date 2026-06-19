package com.siteflow.atlas.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

@Composable
fun QuickActionsRow(
    onRaisePr: () -> Unit,
    onSubmitInvoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
        QuickActionTile(
            icon = Icons.Outlined.Add,
            title = AppStrings.DASH_ACTION_RAISE_PR,
            subtitle = AppStrings.DASH_ACTION_RAISE_PR_SUB,
            filled = true,
            background = colors.brandPrimary,
            contentColor = colors.onBrandPrimary,
            subtitleColor = colors.onBrandPrimary.copy(alpha = 0.8f),
            onClick = onRaisePr,
            modifier = Modifier.weight(1f),
        )
        QuickActionTile(
            icon = Icons.Outlined.Description,
            title = AppStrings.DASH_ACTION_SUBMIT_INVOICE,
            subtitle = AppStrings.DASH_ACTION_SUBMIT_INVOICE_SUB,
            filled = false,
            background = colors.cardBackground,
            contentColor = colors.primaryText,
            subtitleColor = colors.secondaryText,
            onClick = onSubmitInvoice,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    filled: Boolean,
    background: Color,
    contentColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors
    val shape = RoundedCornerShape(AppDimens.radiusLg)

    Column(
        modifier = modifier
            .clip(shape)
            .background(background, shape)
            .then(
                if (!filled) Modifier.border(AppDimens.dividerThickness, colors.divider, shape)
                else Modifier,
            )
            .clickable(onClick = onClick)
            .padding(AppDimens.dimen_20),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = contentColor,
            modifier = Modifier.size(AppDimens.iconMd),
        )
        Spacer(Modifier.height(AppDimens.spaceLg))
        Text(
            text = title,
            color = contentColor,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            text = subtitle,
            color = subtitleColor,
            fontSize = AppDimens.fontMd,
        )
    }
}
