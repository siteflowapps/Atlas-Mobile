package com.siteflow.atlas.finance.presentation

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
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.finance.domain.FinanceDashboardViewModel
import com.siteflow.atlas.finance.domain.model.FinanceDashboard
import org.koin.compose.koinInject

/**
 * Landing dashboard for the FINANCE role, from the role-aware `/dashboard`: two
 * action KPIs (PRs awaiting L2 release, invoices to review) that jump into the
 * matching tab, and the FY budget totals. Mirrors the approver dashboard layout.
 */
@Composable
fun FinanceDashboardScreen(
    modifier: Modifier = Modifier,
    onOpenReleases: () -> Unit = {},
    onOpenInvoices: () -> Unit = {},
    viewModel: FinanceDashboardViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.dashboard != null,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        state.dashboard?.let { DashboardContent(it, onOpenReleases, onOpenInvoices) }
    }
}

@Composable
private fun DashboardContent(
    dash: FinanceDashboard,
    onOpenReleases: () -> Unit,
    onOpenInvoices: () -> Unit,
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
        Text(text = AppStrings.FIN_DASH_TITLE, color = colors.primaryText, fontSize = AppDimens.fontH1, fontWeight = FontWeight.SemiBold)

        NavCard(
            label = AppStrings.FIN_DASH_AWAITING_L2,
            valueText = dash.prsAwaitingL2Release.toString(),
            highlight = dash.prsAwaitingL2Release > 0,
            onClick = onOpenReleases,
        )
        NavCard(
            label = AppStrings.FIN_DASH_INVOICES_REVIEW,
            valueText = dash.invoicesToReview.toString(),
            highlight = dash.invoicesToReview > 0,
            onClick = onOpenInvoices,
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
