package com.siteflow.atlas.core.presentation.components.state


import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.presentation.design.AppTypography

@Composable
fun EmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = AppTypography.TitleMedium)
        Spacer(Modifier.height(8.dp))
        Text(text = description, style = AppTypography.BodySecondary)
    }
}
