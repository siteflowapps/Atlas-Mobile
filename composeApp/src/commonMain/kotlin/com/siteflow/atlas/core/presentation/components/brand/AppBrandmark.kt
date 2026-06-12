package com.siteflow.atlas.core.presentation.components.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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

@Composable
fun AppBrandmark(
    modifier: Modifier = Modifier,
    appName: String = AppStrings.APP_NAME,
    subtitle: String = AppStrings.APP_SUBTITLE,
) {
    val colors = MaterialTheme.appColors

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Space for the accent dot above
            Spacer(modifier = Modifier.height(AppDimens.dimen_6))

            // App name
            Text(
                text = appName,
                color = colors.primaryText,
                fontSize = AppDimens.fontTitle,
                fontWeight = FontWeight.Medium,
                letterSpacing = AppDimens.ls_neg72,
            )

            Spacer(modifier = Modifier.height(AppDimens.spaceXl))

            // Divider
            Box(
                modifier = Modifier
                    .width(AppDimens.dividerWidthSm)
                    .height(AppDimens.dividerThickness)
                    .background(colors.divider),
            )

            Spacer(modifier = Modifier.height(AppDimens.spaceLg))

            // Subtitle
            Text(
                text = subtitle,
                color = colors.secondaryText,
                fontSize = AppDimens.fontXs,
                fontWeight = FontWeight.Normal,
                letterSpacing = AppDimens.ls_80,
            )
        }

        // Accent dot centred above the app name
        Box(
            modifier = Modifier
                .size(AppDimens.dimen_3)
                .clip(CircleShape)
                .background(colors.accent),
        )
    }
}
