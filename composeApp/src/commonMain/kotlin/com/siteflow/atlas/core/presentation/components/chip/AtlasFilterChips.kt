package com.siteflow.atlas.core.presentation.components.chip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/**
 * Horizontally-scrollable row of single-select filter chips. Highlights
 * [selectedIndex] with the brand colour. Used by the vendor inbox and PR list.
 */
@Composable
fun AtlasFilterChipRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl),
        horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceSm),
    ) {
        labels.forEachIndexed { index, label ->
            AtlasFilterChip(
                label = label,
                isSelected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
    }
}

@Composable
fun AtlasFilterChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors
    val shape = RoundedCornerShape(AppDimens.radiusLg)
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) colors.brandPrimary else colors.cardBackground)
            .border(
                width = AppDimens.dividerThickness,
                color = if (isSelected) colors.brandPrimary else colors.inputBorder,
                shape = shape,
            )
            .clickable { onClick() }
            .padding(horizontal = AppDimens.spaceLg, vertical = AppDimens.spaceSm),
    ) {
        Text(
            text = label,
            color = if (isSelected) colors.primaryText else colors.secondaryText,
            fontSize = AppDimens.fontMd,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}
