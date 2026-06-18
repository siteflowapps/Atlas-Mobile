package com.siteflow.atlas.core.presentation.components.textfield

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

private val FieldShape = RoundedCornerShape(AppDimens.radiusMd)  // 12dp
private val GlowShape  = RoundedCornerShape(15.dp)               // 12 + 3dp glow

@Composable
fun AtlasTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    errorMessage: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.appColors
    val isError = errorMessage != null

    var isFocused by remember { mutableStateOf(false) }

    // ── Derived colours per state ──────────────────────────
    val borderColor = when {
        isError   -> colors.error
        isFocused -> colors.inputBorderActive
        else      -> colors.inputBorder
    }
    val backgroundColor = when {
        isFocused -> colors.brandPrimary.copy(alpha = 0.04f)
        else      -> colors.cardBackground
    }
    val glowColor = when {
        isError   -> colors.error.copy(alpha = 0.08f)
        isFocused -> colors.brandPrimary.copy(alpha = 0.12f)
        else      -> Color.Transparent
    }
    val textColor = when {
        isError && value.isEmpty() -> colors.error
        else                       -> colors.primaryText
    }
    val placeholderColor = when {
        isError -> colors.error
        else    -> colors.hintText
    }

    val textStyle = TextStyle(
        color = textColor,
        fontSize = AppDimens.fontLg,
        fontWeight = FontWeight.Normal,
    )

    Column(modifier = modifier) {

        // ── Label ──────────────────────────────────────────
        if (label != null) {
            Text(
                text = label,
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
                fontWeight = FontWeight.Normal,
            )
            Spacer(modifier = Modifier.height(AppDimens.spaceSm))
        }

        // ── Glow ring + Field ──────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(glowColor, GlowShape)
                .padding(AppDimens.dimen_3),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .background(backgroundColor, FieldShape)
                    .border(1.dp, borderColor, FieldShape),
                textStyle = textStyle,
                singleLine = singleLine,
                enabled = enabled,
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                cursorBrush = SolidColor(colors.brandPrimary),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .height(AppDimens.dimen_48)  // 48dp per Figma
                            .padding(horizontal = AppDimens.spaceXl),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (leadingIcon != null) {
                            leadingIcon()
                            Spacer(modifier = Modifier.width(AppDimens.spaceMd))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = placeholderColor,
                                    fontSize = AppDimens.fontLg,
                                    fontWeight = FontWeight.Normal,
                                )
                            }
                            innerTextField()
                        }
                        if (trailingIcon != null) {
                            Spacer(modifier = Modifier.width(AppDimens.spaceMd))
                            trailingIcon()
                        }
                    }
                },
            )
        }

        // ── Error message ──────────────────────────────────
        if (isError && errorMessage != null) {
            Spacer(modifier = Modifier.height(AppDimens.spaceXs))
            Text(
                text = errorMessage,
                color = colors.error,
                fontSize = AppDimens.fontMd,
                fontWeight = FontWeight.Normal,
            )
        }
    }
}
