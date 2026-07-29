package com.siteflow.atlas.core.presentation.components.state


import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.presentation.design.AppTypography
import com.siteflow.atlas.core.presentation.design.appColors

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    // Explicit theme colours — AppTypography.TitleMedium sets no color, so on the
    // dark background the title would otherwise render (near-)invisible.
    val colors = MaterialTheme.appColors
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = AppTypography.TitleMedium,
            color = colors.primaryText,
            textAlign = TextAlign.Center,
        )
        if (description.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = description,
                style = AppTypography.BodySecondary,
                color = colors.secondaryText,
                textAlign = TextAlign.Center,
            )
        }
    }
}
