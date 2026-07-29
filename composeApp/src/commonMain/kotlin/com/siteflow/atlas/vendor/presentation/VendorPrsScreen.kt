package com.siteflow.atlas.vendor.presentation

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.chip.AtlasFilterChipRow
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.EndOfListIndicator
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.state.LoadingMoreIndicator
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.prs.domain.PrListViewModel
import com.siteflow.atlas.vendor.domain.VendorPrFilter
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/**
 * Vendor PRs — the signed-in vendor's purchase requests, reusing [PrListViewModel]
 * against `/prs?queue=mine`. Statuses are reframed for the vendor and grouped into
 * filter buckets (client-side over loaded pages).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorPrsScreen(
    modifier: Modifier = Modifier,
    onOpenPr: (String) -> Unit = {},
    viewModel: PrListViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    var filter by remember { mutableStateOf(VendorPrFilter.ALL) }

    // No server-side status filter — fetch the vendor's PRs and bucket locally.
    LaunchedEffect(Unit) { viewModel.start(null) }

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
        val visiblePrs = state.prs.filter { filter.matches(it.status) }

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
                text = AppStrings.VENDOR_PRS_TITLE,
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

            AtlasFilterChipRow(
                labels = VendorPrFilter.entries.map { it.label },
                selectedIndex = VendorPrFilter.entries.indexOf(filter),
                onSelect = { filter = VendorPrFilter.entries[it] },
            )

            if (visiblePrs.isEmpty()) {
                EmptyState(title = AppStrings.VENDOR_PRS_EMPTY, description = "")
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
                        items(visiblePrs, key = { it.id }) { pr ->
                            VendorPrCard(
                                pr = pr,
                                onClick = { onOpenPr(pr.ref) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }

                        item(key = "loading_more") {
                            if (state.isLoadingMore) LoadingMoreIndicator()
                        }

                        item(key = "end_of_list") {
                            if (state.isLastPage && !state.isLoadingMore && filter == VendorPrFilter.ALL) {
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
