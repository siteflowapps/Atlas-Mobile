package com.siteflow.atlas.core.presentation.components.state

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/** Spinner row shown at the bottom of a list while the next page is loading. */
@Composable
fun LoadingMoreIndicator(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppDimens.spaceXl),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(AppDimens.iconSm),
            color = MaterialTheme.appColors.brandPrimary,
            strokeWidth = 2.dp,
        )
    }
}

/** Caption shown once the user has scrolled to the end of a fully-loaded list. */
@Composable
fun EndOfListIndicator(itemCount: Int, modifier: Modifier = Modifier) {
    Text(
        text = AppStrings.LIST_END_PREFIX + itemCount + AppStrings.LIST_END_SUFFIX,
        color = MaterialTheme.appColors.secondaryText,
        fontSize = AppDimens.fontMd,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppDimens.spaceXl),
    )
}
