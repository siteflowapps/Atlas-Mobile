package com.siteflow.atlas.core.presentation.components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/**
 * Standard surface card: [cardBackground] fill, hairline [divider] border and
 * [radiusLg] corners. When [accentColor] is set a coloured strip is painted on
 * the left edge (used by the clarification PR card). [contentPadding] defaults
 * to [AppDimens.dimen_20].
 */
@Composable
fun AtlasCard(
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    contentPadding: Dp = AppDimens.dimen_20,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.appColors
    val shape = RoundedCornerShape(AppDimens.radiusLg)

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.cardBackground, shape)
            .border(AppDimens.dividerThickness, colors.divider, shape),
    ) {
        if (accentColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(AppDimens.dimen_3)
                    .background(accentColor),
            )
        }
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}
