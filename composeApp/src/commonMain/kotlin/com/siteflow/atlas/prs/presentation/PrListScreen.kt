package com.siteflow.atlas.prs.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.prs.domain.PrListViewModel
import com.siteflow.atlas.prs.domain.model.PrSummary
import org.koin.compose.koinInject

/**
 * PR list screen. [poOnly] filters to PO-lifecycle statuses so the same screen
 * serves both the "My PRs" and "PO Tracker" tabs.
 */
@Composable
fun PrListScreen(
    modifier: Modifier = Modifier,
    poOnly: Boolean = false,
    viewModel: PrListViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val title = if (poOnly) AppStrings.PO_TRACKER_TITLE else AppStrings.PRS_TITLE
    val emptyMsg = if (poOnly) AppStrings.PO_TRACKER_EMPTY else AppStrings.PRS_EMPTY

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.prs != null,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        val all = state.prs.orEmpty()
        val prs = if (poOnly) all.filter { it.status.isPoStage } else all
        PrList(title = title, emptyMessage = emptyMsg, prs = prs)
    }
}

@Composable
private fun PrList(title: String, emptyMessage: String, prs: List<PrSummary>) {
    val colors = MaterialTheme.appColors

    Column(modifier = Modifier.fillMaxSize().background(colors.screenBackground)) {
        Text(
            text = title,
            color = colors.primaryText,
            fontSize = AppDimens.fontH1,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(
                start = AppDimens.spaceXl,
                end = AppDimens.spaceXl,
                top = AppDimens.spaceXl,
                bottom = AppDimens.spaceLg,
            ),
        )

        if (prs.isEmpty()) {
            EmptyState(title = emptyMessage, description = "")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = AppDimens.spaceXl,
                    end = AppDimens.spaceXl,
                    bottom = AppDimens.spaceXl,
                ),
                verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
            ) {
                items(prs, key = { it.ref }) { pr ->
                    PrCard(pr = pr, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
