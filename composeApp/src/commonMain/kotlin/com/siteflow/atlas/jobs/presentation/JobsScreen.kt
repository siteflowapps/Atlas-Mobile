package com.siteflow.atlas.jobs.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.EndOfListIndicator
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.state.LoadingMoreIndicator
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.domain.JobListViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/**
 * Jobs tab — paginated, pull-to-refresh list backed by `/api/v1/jobs`.
 * Mirrors [com.siteflow.atlas.prs.presentation.PrListScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    modifier: Modifier = Modifier,
    onOpenJob: (String) -> Unit = {},
    viewModel: JobListViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.start() }

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.hasLoadedOnce,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        val colors = MaterialTheme.appColors
        val pullState = rememberPullToRefreshState()
        val listState = rememberLazyListState()

        LaunchedEffect(listState) {
            snapshotFlow {
                val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                val total = listState.layoutInfo.totalItemsCount
                total > 0 && last >= total - 3
            }.distinctUntilChanged().collect { nearBottom ->
                if (nearBottom) viewModel.loadNextPage()
            }
        }

        Column(modifier = Modifier.fillMaxSize().background(colors.screenBackground)) {
            Text(
                text = AppStrings.JOBS_TITLE,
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
                EmptyState(title = AppStrings.JOBS_EMPTY, description = "")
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
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = AppDimens.spaceXl,
                            end = AppDimens.spaceXl,
                            bottom = AppDimens.spaceXl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                    ) {
                        items(state.jobs, key = { it.id }) { job ->
                            JobCard(
                                job = job,
                                onClick = { onOpenJob(job.ref) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item(key = "loading_more") {
                            if (state.isLoadingMore) LoadingMoreIndicator()
                        }

                        item(key = "end_of_list") {
                            if (state.isLastPage && !state.isLoadingMore && state.jobs.isNotEmpty()) {
                                EndOfListIndicator(itemCount = state.totalElements)
                            }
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
