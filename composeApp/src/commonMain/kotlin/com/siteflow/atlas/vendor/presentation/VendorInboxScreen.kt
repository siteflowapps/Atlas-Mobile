package com.siteflow.atlas.vendor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import com.siteflow.atlas.core.presentation.components.chip.AtlasFilterChipRow
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.pill.StatusTone
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.EndOfListIndicator
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.state.LoadingMoreIndicator
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.presentation.JobCard
import com.siteflow.atlas.vendor.domain.VendorInboxFilter
import com.siteflow.atlas.vendor.domain.VendorInboxViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/** Human label for each filter bucket. */
private fun VendorInboxFilter.label(): String = when (this) {
    VendorInboxFilter.ALL -> AppStrings.VENDOR_FILTER_ALL
    VendorInboxFilter.AWAITING -> AppStrings.VENDOR_FILTER_AWAITING
    VendorInboxFilter.SUBMITTED -> AppStrings.VENDOR_FILTER_SUBMITTED
    VendorInboxFilter.CONVERTED -> AppStrings.VENDOR_FILTER_CONVERTED
    VendorInboxFilter.CANCELLED -> AppStrings.VENDOR_FILTER_CANCELLED
}

/**
 * Vendor Inbox — the jobs sent to the signed-in vendor, backed by `/api/v1/jobs`.
 * Status filter chips + "N awaiting your quote" summary, pull-to-refresh and
 * infinite scroll. Mirrors [com.siteflow.atlas.jobs.presentation.JobsScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorInboxScreen(
    modifier: Modifier = Modifier,
    onOpenJob: (String) -> Unit = {},
    viewModel: VendorInboxViewModel = koinInject(),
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
        val visibleJobs = state.visibleJobs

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
            Row(
                modifier = Modifier.fillMaxWidth().padding(
                    start = AppDimens.spaceXl,
                    end = AppDimens.spaceXl,
                    top = AppDimens.spaceXl,
                    bottom = AppDimens.spaceLg,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = AppStrings.VENDOR_INBOX_TITLE,
                    color = colors.primaryText,
                    fontSize = AppDimens.fontH1,
                    fontWeight = FontWeight.SemiBold,
                )
                if (state.awaitingCount > 0) {
                    StatusPill(
                        text = "${state.awaitingCount}${AppStrings.VENDOR_AWAITING_SUFFIX}",
                        tone = StatusTone.Warning,
                    )
                }
            }

            AtlasFilterChipRow(
                labels = VendorInboxFilter.entries.map { it.label() },
                selectedIndex = VendorInboxFilter.entries.indexOf(state.filter),
                onSelect = { viewModel.setFilter(VendorInboxFilter.entries[it]) },
            )

            if (visibleJobs.isEmpty()) {
                EmptyState(title = AppStrings.VENDOR_INBOX_EMPTY, description = "")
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
                            top = AppDimens.spaceLg,
                            bottom = AppDimens.spaceXl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
                    ) {
                        items(visibleJobs, key = { it.id }) { job ->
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
                            if (state.isLastPage && !state.isLoadingMore && state.filter == VendorInboxFilter.ALL) {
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

