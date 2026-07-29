package com.siteflow.atlas.core.presentation.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AppColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AppColors.blueFF,
    onPrimaryContainer = AppColors.blue8A,

    secondary = AppColors.Info,
    onSecondary = Color.White,
    secondaryContainer = AppColors.blueFE,
    onSecondaryContainer = AppColors.blueD8,

    tertiary = AppColors.Success,
    onTertiary = Color.White,
    tertiaryContainer = AppColors.greenE7,
    onTertiaryContainer = AppColors.green3D,

    error = AppColors.Danger,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),

    background = AppColors.ScreenBackground,
    onBackground = AppColors.TextPrimary,

    surface = AppColors.CardBackground,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.greyF6,
    onSurfaceVariant = AppColors.TextSecondary,

    outline = AppColors.Divider,
    outlineVariant = AppColors.greyEB,
    scrim = Color.Black,
)

private val DarkColorScheme = darkColorScheme(
    primary             = AppColors.brandPrimary,    // #4A90E2
    onPrimary           = AppColors.brandIceWhite,   // #EAEEF4
    primaryContainer    = AppColors.darkElevated,    // #1A2540
    onPrimaryContainer  = AppColors.brandIceWhite,   // #EAEEF4

    secondary           = AppColors.statusSapBlue,   // #2EA8E3
    onSecondary         = AppColors.brandIceWhite,   // #EAEEF4
    secondaryContainer  = AppColors.darkSurface,     // #131C2E
    onSecondaryContainer = AppColors.brandIceWhite,  // #EAEEF4

    tertiary            = AppColors.statusMint,      // #6FD9B0
    onTertiary          = AppColors.darkBackground,  // #0B1220
    tertiaryContainer   = AppColors.darkSurface,     // #131C2E
    onTertiaryContainer = AppColors.statusMint,      // #6FD9B0

    error               = AppColors.statusCoral,     // #E26A6A
    onError             = AppColors.darkBackground,  // #0B1220
    errorContainer      = AppColors.darkElevated,    // #1A2540
    onErrorContainer    = AppColors.statusCoral,     // #E26A6A

    background          = AppColors.darkBackground,  // #0B1220
    onBackground        = AppColors.brandIceWhite,   // #EAEEF4

    surface             = AppColors.darkSurface,     // #131C2E
    onSurface           = AppColors.brandIceWhite,   // #EAEEF4
    surfaceVariant      = AppColors.darkElevated,    // #1A2540
    onSurfaceVariant    = AppColors.brandSteel,      // #6B7A99

    outline             = AppColors.darkHairline,    // #1F2A40
    outlineVariant      = AppColors.darkSlate,       // #3A4663
    scrim               = AppColors.darkBackground,  // #0B1220
)

private val AppM3Typography = Typography(
    titleLarge = AppTypography.TitleLarge,
    titleMedium = AppTypography.TitleSemiLarge,
    titleSmall = AppTypography.TitleMedium,
    bodyLarge = AppTypography.BodyPrimary,
    bodyMedium = AppTypography.BodySecondary,
    bodySmall = AppTypography.Caption,
    labelLarge = AppTypography.Button,
    labelMedium = AppTypography.Caption,
    labelSmall = AppTypography.Caption,
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appColors = if (darkTheme) DarkAppColors else LightAppColors

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppM3Typography,
            content = content,
        )
    }
}