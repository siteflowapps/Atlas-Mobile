package com.siteflow.atlas.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.brand.AppBrandmark
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    appName: String = AppStrings.APP_NAME,
    onSplashComplete: () -> Unit,
) {
    val colors = MaterialTheme.appColors

    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "splash_alpha",
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(2400)
        onSplashComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground),
    ) {
        // Radial glow using accent colour from the active theme
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.accent.copy(alpha = 0.07f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = size.minDimension * 0.85f,
                ),
                radius = size.minDimension * 0.85f,
            )
        }

        // Centre: accent dot + app name + divider + subtitle
        AppBrandmark(
            appName = appName,
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(alpha),
        )

        // Version pinned to bottom
        Text(
            text = AppStrings.APP_VERSION,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = AppDimens.dimen_34)
                .alpha(alpha),
        )
    }
}
