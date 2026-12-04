package com.siteflow.atlas.negotiation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.negotiation.domain.NegotiationJobsViewModel
import org.koin.compose.koinInject

/**
 * Procurement-negotiation queue — the jobs awaiting negotiation (`/negotiations`,
 * hydrated per ref). Tapping a job opens the shared job detail. Read-only list,
 * matching the web negotiation dashboard.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegotiationJobsScreen(
    modifier: Modifier = Modifier,
    onOpenJob: (String) -> Unit = {},
    viewModel: NegotiationJobsViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.hasLoadedOnce,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        val colors = MaterialTheme.appColors
        val pullState = rememberPullToRefreshState()

        Column(modifier = Modifier.fillMaxSize().background(colors.screenBackground)) {
            Text(
                text = AppStrings.NEG_JOBS_TITLE,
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

            if (state.jobs.isEmpty()) {
                EmptyState(title = AppStrings.NEG_JOBS_EMPTY, description = AppStrings.NEG_JOBS_EMPTY_SUB)
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pullToRefresh(
                            isRefreshing = state.isRefreshing,
                            state = pullState,
                            onRefresh = viewModel::refresh,
                        ),
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = AppDimens.spaceXl,
                            end = AppDimens.spaceXl,
                            bottom = AppDimens.spaceXl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                    ) {
                        items(state.jobs, key = { it.ref }) { job ->
                            NegotiationJobCard(job = job, onClick = { onOpenJob(job.ref) })
                        }
                    }
                    PullToRefreshDefaults.Indicator(
                        state = pullState,
                        isRefreshing = state.isRefreshing,
                        modifier = Modifier.align(Alignment.TopCenter),
                    )
                }
            }
        }
    }
}

@Composable
private fun NegotiationJobCard(job: JobDetail, onClick: () -> Unit) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(job.ref, color = colors.secondaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
            StatusPill(text = job.status.label, tone = job.status.tone)
        }
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(job.jobName, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
        val sub = listOfNotNull(job.vendorName?.ifBlank { null }, job.brandCategory.ifBlank { null }).joinToString(" · ")
        if (sub.isNotBlank()) {
            Spacer(Modifier.height(AppDimens.spaceXxs))
            Text(sub, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        }
        job.quotedAmount?.let {
            Spacer(Modifier.height(AppDimens.spaceXs))
            Text(CurrencyUtils.formatInr(it), color = colors.success, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
        }
    }
}
