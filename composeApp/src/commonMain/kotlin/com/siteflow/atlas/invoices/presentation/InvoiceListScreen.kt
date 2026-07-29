package com.siteflow.atlas.invoices.presentation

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
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.state.EmptyState
import com.siteflow.atlas.core.presentation.components.state.EndOfListIndicator
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.state.LoadingMoreIndicator
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.invoices.domain.InvoiceListViewModel
import com.siteflow.atlas.invoices.domain.model.InvoiceListItem
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.koinInject

/** Brand Manager invoice tracking list — paginated, pull-to-refresh, read-only. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceListScreen(
    modifier: Modifier = Modifier,
    onOpenInvoice: (String) -> Unit = {},
    viewModel: InvoiceListViewModel = koinInject(),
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
                text = AppStrings.INVOICES_TITLE,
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

            if (state.items.isEmpty()) {
                EmptyState(title = AppStrings.INVOICES_EMPTY, description = AppStrings.INVOICES_EMPTY_SUB)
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
                        items(state.items, key = { it.id }) { inv ->
                            InvoiceCard(inv = inv, onClick = { onOpenInvoice(inv.id) })
                        }
                        item(key = "loading_more") {
                            if (state.isLoadingMore) LoadingMoreIndicator()
                        }
                        item(key = "end_of_list") {
                            if (state.isLastPage && !state.isLoadingMore && state.items.isNotEmpty()) {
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

@Composable
private fun InvoiceCard(inv: InvoiceListItem, onClick: () -> Unit) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = inv.invoiceNumber, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
            StatusPill(text = invoiceStatusLabel(inv.status), tone = invoiceStatusTone(inv.status))
        }
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(
            text = "${CurrencyUtils.formatInr(inv.amount)} · ${inv.percentComplete}% · ${inv.prRef}",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
        val sub = listOfNotNull(inv.vendor.ifBlank { null }, inv.brand.ifBlank { null }).joinToString(" · ")
        if (sub.isNotBlank()) {
            Text(text = sub, color = colors.secondaryText, fontSize = AppDimens.fontSm)
        }
        inv.submittedAt.takeIf { it.isNotBlank() }?.let {
            Text(text = DateUtils.isoToDisplayDate(it), color = colors.secondaryText, fontSize = AppDimens.fontSm)
        }
    }
}
