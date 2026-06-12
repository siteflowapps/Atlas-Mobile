package com.siteflow.atlas.core.presentation.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.presentation.design.AppColors
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

enum class AtlasButtonVariant { Primary, Secondary, Ghost, Destructive }

private val ButtonShape = RoundedCornerShape(AppDimens.dimen_14)

@Composable
fun AtlasButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: AtlasButtonVariant = AtlasButtonVariant.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    val colors = MaterialTheme.appColors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // ── Visual properties per variant / state ─────────────
    val backgroundColor: Color
    val contentColor: Color
    val borderColor: Color?
    val showInnerHighlight: Boolean

    if (!enabled) {
        backgroundColor    = colors.disabledBackground
        contentColor       = colors.disabledText
        borderColor        = null
        showInnerHighlight = false
    } else {
        when (variant) {
            AtlasButtonVariant.Primary -> {
                // pressed colour is brand-specific, not surface-derived — keep via AppColors
                backgroundColor    = if (isPressed) AppColors.brandPressed else colors.brandPrimary
                contentColor       = colors.onBrandPrimary
                borderColor        = null
                showInnerHighlight = true
            }
            AtlasButtonVariant.Secondary -> {
                backgroundColor    = Color.Transparent
                contentColor       = colors.buttonSecondaryText
                borderColor        = colors.buttonSecondaryBorder
                showInnerHighlight = false
            }
            AtlasButtonVariant.Ghost -> {
                backgroundColor    = Color.Transparent
                contentColor       = colors.primaryText
                borderColor        = null
                showInnerHighlight = false
            }
            AtlasButtonVariant.Destructive -> {
                backgroundColor    = colors.error.copy(alpha = 0.12f)
                contentColor       = colors.error
                borderColor        = colors.error
                showInnerHighlight = false
            }
        }
    }

    // ── Inner top highlight (Primary only) ────────────────
    val highlightModifier = if (showInnerHighlight) {
        Modifier.drawWithContent {
            drawContent()
            drawLine(
                color = Color.White.copy(alpha = if (isPressed) 0.04f else 0.08f),
                start = Offset(AppDimens.dimen_14.toPx(), 0f),
                end   = Offset(size.width - AppDimens.dimen_14.toPx(), 0f),
                strokeWidth = 1.dp.toPx(),
            )
        }
    } else Modifier

    // ── Ghost handled separately (has underline) ──────────
    if (variant == AtlasButtonVariant.Ghost && enabled) {
        GhostButton(
            text = text,
            contentColor = contentColor,
            accentColor = colors.accent,
            onClick = onClick,
            modifier = modifier,
            interactionSource = interactionSource,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
        )
        return
    }

    // ── Standard button ───────────────────────────────────
    var baseModifier = modifier
        .defaultMinSize(minWidth = 120.dp)
        .height(AppDimens.dimen_48)
        .clip(ButtonShape)
        .background(backgroundColor, ButtonShape)
        .then(highlightModifier)

    if (borderColor != null) {
        baseModifier = baseModifier.border(1.dp, borderColor, ButtonShape)
    }

    baseModifier = baseModifier.clickable(
        interactionSource = interactionSource,
        indication = ripple(),
        enabled = enabled && !loading,
        onClick = onClick,
    )

    Box(
        modifier = baseModifier.padding(horizontal = AppDimens.spaceXl),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(AppDimens.iconSm),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(Modifier.width(AppDimens.spaceMd))
                }
                Text(
                    text = text,
                    color = contentColor,
                    fontSize = AppDimens.fontBtn,
                    fontWeight = FontWeight.Medium,
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(AppDimens.spaceMd))
                    trailingIcon()
                }
            }
        }
    }
}

// ── Ghost variant ─────────────────────────────────────────
@Composable
private fun GhostButton(
    text: String,
    contentColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier,
    interactionSource: MutableInteractionSource,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
) {
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = 64.dp)
            .height(AppDimens.dimen_48)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                enabled = true,
                onClick = onClick,
            )
            .padding(horizontal = AppDimens.spaceMd),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(AppDimens.spaceMd))
            }
            Text(
                text = text,
                color = contentColor,
                fontSize = AppDimens.fontBtn,
                fontWeight = FontWeight.Medium,
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(AppDimens.spaceMd))
                trailingIcon()
            }
        }
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(accentColor),
        )
    }
}
