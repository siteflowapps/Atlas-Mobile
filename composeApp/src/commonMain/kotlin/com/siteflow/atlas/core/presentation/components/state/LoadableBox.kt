package com.siteflow.atlas.core.presentation.components.state

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/**
 * Standard loading / error / content gate for a data-backed screen.
 * Shows a spinner while [isLoading] and [hasContent] is false, an error +
 * retry when [error] is set and there's no content, otherwise [content].
 */
@Composable
fun LoadableBox(
    isLoading: Boolean,
    error: String?,
    hasContent: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.appColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isLoading && !hasContent -> CircularProgressIndicator(color = colors.brandPrimary)

            error != null && !hasContent -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceXl),
                modifier = Modifier.padding(AppDimens.spaceXxl),
            ) {
                Text(
                    text = error,
                    color = colors.error,
                    fontSize = AppDimens.fontLg,
                    textAlign = TextAlign.Center,
                )
                AtlasButton(
                    text = AppStrings.BTN_RETRY,
                    onClick = onRetry,
                    variant = AtlasButtonVariant.Secondary,
                )
            }

            else -> content()
        }
    }
}
