package com.siteflow.atlas.core.presentation.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/** A single tab in [AtlasBottomBar]. */
data class AtlasBottomNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * Generic, tokenized bottom navigation bar. Renders [items] evenly, highlighting
 * [selectedIndex] with the brand colour and dispatching [onSelect] on tap.
 */
@Composable
fun AtlasBottomBar(
    items: List<AtlasBottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors

    Column(modifier = modifier.fillMaxWidth().background(colors.cardBackground)) {
        HorizontalDivider(color = colors.divider, thickness = AppDimens.dividerThickness)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimens.bottomBarHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                val tint = if (selected) colors.brandPrimary else colors.secondaryText

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onSelect(index) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tint,
                        modifier = Modifier.size(AppDimens.iconSm),
                    )
                    Spacer(Modifier.height(AppDimens.spaceXs))
                    Text(
                        text = item.label,
                        color = tint,
                        fontSize = AppDimens.fontXs,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}
