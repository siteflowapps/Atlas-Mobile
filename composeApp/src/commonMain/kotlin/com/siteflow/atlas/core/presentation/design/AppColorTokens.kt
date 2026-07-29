package com.siteflow.atlas.core.presentation.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColorTokens(
    // ── Backgrounds ──────────────────────────────────────
    val screenBackground: Color,
    val cardBackground: Color,
    val inputBackground: Color,

    // ── Text ─────────────────────────────────────────────
    val primaryText: Color,
    val secondaryText: Color,
    val hintText: Color,
    val linkText: Color,

    // ── Brand / Actions ───────────────────────────────────
    val brandPrimary: Color,
    val brandPrimaryContainer: Color,
    val onBrandPrimary: Color,

    // ── Borders & Dividers ────────────────────────────────
    val divider: Color,
    val inputBorder: Color,
    val inputBorderFocused: Color,   // field focused border
    val inputBorderActive: Color,    // field focused ring/border colour

    // ── Button specific ───────────────────────────────────
    val buttonSecondaryText: Color,
    val buttonSecondaryBorder: Color,
    val disabledBackground: Color,
    val disabledText: Color,

    // ── States ────────────────────────────────────────────
    val success: Color,
    val error: Color,
    val warning: Color,
    val info: Color,

    // ── Accent & Icons ────────────────────────────────────
    val accent: Color,
    val iconContainer: Color,
    val iconTint: Color,
)

// ── Light (Day) — from Figma "Light Mirror" section ──────
val LightAppColors = AppColorTokens(
    screenBackground      = Color(0xFFF5F7FB),   // Figma Bg
    cardBackground        = Color(0xFFFFFFFF),   // Figma Surface
    inputBackground       = Color(0xFFFFFFFF),

    primaryText           = Color(0xFF0B1220),   // Figma Text Pri
    secondaryText         = Color(0xFF54607A),   // Figma Text Sec
    hintText              = Color(0xFF9CA3AF),
    linkText              = Color(0xFF4A90E2),   // brand unchanged

    brandPrimary          = Color(0xFF4A90E2),   // brand unchanged
    brandPrimaryContainer = Color(0xFFEBF3FC),
    onBrandPrimary        = Color.White,

    divider               = Color(0xFFE5E9F2),   // Figma Hairline
    inputBorder           = Color(0xFFE5E9F2),
    inputBorderFocused    = Color(0xFF4A90E2),
    inputBorderActive     = Color(0xFF4A90E2),   // brand blue for focus ring

    buttonSecondaryText   = Color(0xFF0B1220),   // dark text on light bg
    buttonSecondaryBorder = Color(0xFFE5E9F2),
    disabledBackground    = Color(0xFFE5E9F2),
    disabledText          = Color(0xFF9CA3AF),

    success               = Color(0xFF16A34A),
    error                 = Color(0xFFDC2626),
    warning               = Color(0xFFD97706),   // amber (light)
    info                  = Color(0xFF2563EB),   // blue (light)

    accent                = Color(0xFF4A90E2),
    iconContainer         = Color(0xFF4A90E2),
    iconTint              = Color(0xFF54607A),
)

// ── Dark (Default) — from Figma dark palette ─────────────
val DarkAppColors = AppColorTokens(
    screenBackground      = AppColors.darkBackground,  // #0B1220
    cardBackground        = AppColors.darkSurface,     // #131C2E
    inputBackground       = AppColors.darkElevated,    // #1A2540

    primaryText           = AppColors.brandIceWhite,   // #EAEEF4
    secondaryText         = AppColors.brandSteel,      // #6B7A99
    hintText              = AppColors.brandSteel,      // #6B7A99
    linkText              = AppColors.brandPrimary,    // #4A90E2

    brandPrimary          = AppColors.brandPrimary,    // #4A90E2
    brandPrimaryContainer = AppColors.darkElevated,    // #1A2540
    onBrandPrimary        = AppColors.brandIceWhite,   // #EAEEF4

    divider               = AppColors.darkHairline,    // #1F2A40
    inputBorder           = AppColors.darkHairline,    // #1F2A40
    inputBorderFocused    = AppColors.brandPlatinum,   // #C9D0DC
    inputBorderActive     = AppColors.brandPlatinum,   // #C9D0DC

    buttonSecondaryText   = AppColors.brandIceWhite,   // #EAEEF4
    buttonSecondaryBorder = AppColors.brandPlatinum,   // #C9D0DC
    disabledBackground    = AppColors.darkElevated,    // #1A2540
    disabledText          = AppColors.darkSlate,       // #3A4663

    success               = AppColors.statusMint,      // #6FD9B0
    error                 = AppColors.statusCoral,     // #E26A6A
    warning               = AppColors.statusAmber,     // #E4B96B
    info                  = AppColors.statusSapBlue,   // #2EA8E3

    accent                = AppColors.brandPrimary,    // #4A90E2
    iconContainer         = AppColors.darkElevated,    // #1A2540
    iconTint              = AppColors.brandPlatinum,   // #C9D0DC
)

val LocalAppColors = compositionLocalOf { LightAppColors }

val MaterialTheme.appColors: AppColorTokens
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current
