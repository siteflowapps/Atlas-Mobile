package com.siteflow.atlas.prs.presentation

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.EndOfListIndicator
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.state.LoadingMoreIndicator
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.prs.domain.PrListViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/**
 * Paginated, pull-to-refresh PR list. By default [poOnly] picks the server-side
 * status filter (PO-lifecycle vs the user's open PRs) and the title/empty copy,
 * so the same screen serves both the "My PRs" and "PO Tracker" tabs.
 *
 * Callers that need a different feed (e.g. the Brand Manager approval queue) can
 * override [queue], [statusFilter], [title] and [emptyMessage] directly; any
 * override that is left null falls back to the [poOnly]-derived default.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrListScreen(
    modifier: Modifier = Modifier,
    poOnly: Boolean = false,
    queue: String = AppConstants.QueryParam.QUEUE_MINE,
    statusFilter: String? = null,
    title: String? = null,
    emptyMessage: String? = null,
    emptyDescription: String = "",
    onOpenPr: (String) -> Unit = {},
    viewModel: PrListViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val resolvedTitle = title ?: if (poOnly) AppStrings.PO_TRACKER_TITLE else AppStrings.PRS_TITLE
    val emptyMsg = emptyMessage ?: if (poOnly) AppStrings.PO_TRACKER_EMPTY else AppStrings.PRS_EMPTY
    val resolvedStatus = statusFilter ?: if (poOnly) PrStatus.PO_TRACKER_FILTER else PrStatus.MY_PRS_FILTER

    LaunchedEffect(Unit) { viewModel.start(status = resolvedStatus, queue = queue) }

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

        // Infinite scroll: load the next page when within 3 items of the bottom.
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
                text = resolvedTitle,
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

            if (state.prs.isEmpty()) {
                EmptyState(title = emptyMsg, description = emptyDescription)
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
                        items(state.prs, key = { it.id }) { pr ->
                            PrCard(
                                pr = pr,
                                onClick = { onOpenPr(pr.ref) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item(key = "loading_more") {
                            if (state.isLoadingMore) LoadingMoreIndicator()
                        }

                        item(key = "end_of_list") {
                            if (state.isLastPage && !state.isLoadingMore && state.prs.isNotEmpty()) {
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
