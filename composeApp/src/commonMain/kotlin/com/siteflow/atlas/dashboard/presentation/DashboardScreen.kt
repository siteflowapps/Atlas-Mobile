package com.siteflow.atlas.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.siteflow.atlas.budget.presentation.BudgetSpendCard
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.dashboard.domain.DashboardAction
import com.siteflow.atlas.dashboard.domain.DashboardState
import com.siteflow.atlas.dashboard.domain.DashboardViewModel
import com.siteflow.atlas.dashboard.presentation.components.JobsSummaryCard
import com.siteflow.atlas.dashboard.presentation.components.PrStatusCard
import com.siteflow.atlas.dashboard.presentation.components.QuickActionsRow
import com.siteflow.atlas.dashboard.presentation.components.RecentActivityCard
import org.koin.compose.koinInject

/**
 * ME (Marketing Executive) home dashboard. Aggregates live data from
 * `/dashboard`, `/budget/wallet` and `/notifications/in-app`.
 */
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinInject(),
    onRaisePr: () -> Unit = {},
    onSubmitInvoice: () -> Unit = {},
) {
    val state by viewModel.state.collectAsState()

    // Fetch on every entry to the Home tab (the VM persists across tab switches,
    // so this — not VM init — is what makes re-selecting the tab refresh the data).
    LaunchedEffect(Unit) { viewModel.onAction(DashboardAction.Refresh) }

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.summary != null,
        onRetry = { viewModel.onAction(DashboardAction.Refresh) },
        modifier = modifier,
    ) {
        DashboardContent(state = state, onRaisePr = onRaisePr, onSubmitInvoice = onSubmitInvoice)
    }
}

@Composable
private fun DashboardContent(
    state: DashboardState,
    onRaisePr: () -> Unit,
    onSubmitInvoice: () -> Unit,
) {
    val colors = MaterialTheme.appColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceXl),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceXl),
    ) {
        state.wallet?.let { BudgetSpendCard(wallet = it, modifier = Modifier.fillMaxWidth()) }

        QuickActionsRow(onRaisePr = onRaisePr, onSubmitInvoice = onSubmitInvoice)

        state.summary?.let { summary ->
            JobsSummaryCard(summary = summary, modifier = Modifier.fillMaxWidth())
            PrStatusCard(summary = summary, modifier = Modifier.fillMaxWidth())
        }

        if (state.recentActivity.isNotEmpty()) {
            RecentActivityCard(items = state.recentActivity, modifier = Modifier.fillMaxWidth())
        }
    }
}
