package com.siteflow.atlas.approver.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.approver.domain.ApproverDashboardViewModel
import com.siteflow.atlas.approver.domain.model.ApproverDashboard
import com.siteflow.atlas.budget.domain.model.BrandAllocation
import com.siteflow.atlas.budget.domain.model.BudgetRag
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.pill.StatusTone
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import org.koin.compose.koinInject

/**
 * Shared dashboard for the L1/L2 approver roles (Brand Manager, Category Lead),
 * sourced from the role-aware `/dashboard`: an approval-backlog KPI, the FY
 * budget totals, a per-brand RAG breakdown, and quick-nav "View" cards. Mirrors
 * the web `/dashboard/brand` & `/category-dashboard` pages; [title] differentiates.
 */
@Composable
fun ApproverDashboardScreen(
    title: String,
    modifier: Modifier = Modifier,
    onOpenApprovals: () -> Unit = {},
    onOpenPurchaseRequests: () -> Unit = {},
    onOpenPurchaseOrders: () -> Unit = {},
    onOpenBudget: () -> Unit = {},
    viewModel: ApproverDashboardViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.dashboard != null,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        state.dashboard?.let {
            DashboardContent(title, it, onOpenApprovals, onOpenPurchaseRequests, onOpenPurchaseOrders, onOpenBudget)
        }
    }
}

@Composable
private fun DashboardContent(
    title: String,
    dash: ApproverDashboard,
    onOpenApprovals: () -> Unit,
    onOpenPurchaseRequests: () -> Unit,
    onOpenPurchaseOrders: () -> Unit,
    onOpenBudget: () -> Unit,
) {
    val colors = MaterialTheme.appColors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(AppDimens.spaceXl),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceXl),
    ) {
        Text(text = title, color = colors.primaryText, fontSize = AppDimens.fontH1, fontWeight = FontWeight.SemiBold)

        NavCard(
            label = AppStrings.BM_DASH_APPROVAL_PENDING,
            valueText = dash.pendingApprovals.toString(),
            highlight = dash.pendingApprovals > 0,
            onClick = onOpenApprovals,
        )

        SectionHeader(title = AppStrings.BM_DASH_BUDGET)
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg), modifier = Modifier.fillMaxWidth()) {
            StatCard(AppStrings.BM_DASH_SANCTIONED, dash.sanctioned, Modifier.weight(1f))
            StatCard(AppStrings.BM_DASH_COMMITTED, dash.committed, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceLg), modifier = Modifier.fillMaxWidth()) {
            StatCard(AppStrings.BM_DASH_ACTUALS, dash.actuals, Modifier.weight(1f))
            StatCard(AppStrings.BM_DASH_AVAILABLE, dash.available, Modifier.weight(1f))
        }

        SectionHeader(title = AppStrings.BM_DASH_BRANDS)
        if (dash.brands.isEmpty()) {
            Text(text = AppStrings.BM_DASH_NO_BRANDS, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
                dash.brands.forEach { BrandRagCard(it) }
            }
        }

        SectionHeader(title = AppStrings.BM_DASH_VIEW)
        Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
            NavCard(label = AppStrings.BM_DASH_PURCHASE_REQUESTS, valueText = AppStrings.BM_DASH_VIEW, onClick = onOpenPurchaseRequests)
            NavCard(label = AppStrings.BM_DASH_PURCHASE_ORDERS, valueText = AppStrings.BM_DASH_VIEW, onClick = onOpenPurchaseOrders)
            NavCard(label = AppStrings.BM_DASH_BUDGET_WALLET, valueText = AppStrings.BM_DASH_VIEW, onClick = onOpenBudget)
        }
    }
}

@Composable
private fun NavCard(label: String, valueText: String, onClick: () -> Unit, highlight: Boolean = false) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (highlight) {
                Box(modifier = Modifier.size(AppDimens.spaceMd).clip(CircleShape).background(colors.warning))
                Spacer(Modifier.size(AppDimens.spaceMd))
            }
            Text(text = label, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text(text = valueText, color = if (highlight) colors.warning else colors.secondaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(AppDimens.iconMd))
        }
    }
}

@Composable
private fun StatCard(label: String, amount: Long, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = modifier) {
        Text(text = label, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(text = CurrencyUtils.formatInr(amount), color = colors.primaryText, fontSize = AppDimens.fontXl, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun BrandRagCard(brand: BrandAllocation) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = brand.name, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            StatusPill(text = ragLabel(brand.rag), tone = ragTone(brand.rag))
        }
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(
            text = "${AppStrings.BM_DASH_COMMITTED} ${CurrencyUtils.formatInr(brand.committed)} / " +
                "${CurrencyUtils.formatInr(brand.sanctioned)} · ${(brand.committedFraction * 100).toInt()}%",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
    }
}

private fun ragLabel(rag: BudgetRag): String = when (rag) {
    BudgetRag.OnTrack -> AppStrings.BM_RAG_ON_TRACK
    BudgetRag.Watch -> AppStrings.BM_RAG_WATCH
    BudgetRag.AtRisk -> AppStrings.BM_RAG_AT_RISK
}

private fun ragTone(rag: BudgetRag): StatusTone = when (rag) {
    BudgetRag.OnTrack -> StatusTone.Success
    BudgetRag.Watch -> StatusTone.Warning
    BudgetRag.AtRisk -> StatusTone.Danger
}
