package com.siteflow.atlas.budget.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.budget.domain.BudgetViewModel
import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.budget.domain.model.MonthBudget
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import org.koin.compose.koinInject

@Composable
fun BudgetScreen(
    modifier: Modifier = Modifier,
    viewModel: BudgetViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.wallet != null,
        onRetry = viewModel::load,
        modifier = modifier,
    ) {
        state.wallet?.let { BudgetContent(it) }
    }
}

@Composable
private fun BudgetContent(wallet: BudgetWallet) {
    val colors = MaterialTheme.appColors

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.screenBackground)
            .verticalScroll(rememberScrollState())
            .padding(AppDimens.spaceXl),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceXl),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = AppStrings.BUDGET_TITLE,
                color = colors.primaryText,
                fontSize = AppDimens.fontH1,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${AppStrings.BUDGET_FY} ${wallet.fy}",
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
            )
        }

        BudgetSpendCard(wallet = wallet, modifier = Modifier.fillMaxWidth())

        SectionHeader(title = AppStrings.BUDGET_MONTHLY)
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            wallet.months.forEachIndexed { index, month ->
                MonthRow(month)
                if (index != wallet.months.lastIndex) {
                    Spacer(Modifier.height(AppDimens.spaceLg))
                    RowDivider()
                    Spacer(Modifier.height(AppDimens.spaceLg))
                }
            }
        }
    }
}

@Composable
private fun MonthRow(month: MonthBudget) {
    val colors = MaterialTheme.appColors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = month.month,
                color = colors.primaryText,
                fontSize = AppDimens.fontLg,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = CurrencyUtils.formatInr(month.available),
                color = if (month.available < 0) colors.error else colors.primaryText,
                fontSize = AppDimens.fontLg,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            text = "${AppStrings.BUDGET_SANCTIONED} ${CurrencyUtils.formatInr(month.sanctioned)} · " +
                "${AppStrings.BUDGET_COMMITTED} ${CurrencyUtils.formatInr(month.committed)}",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
    }
}

@Composable
private fun RowDivider() {
    val colors = MaterialTheme.appColors
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppDimens.dividerThickness)
            .background(colors.divider),
    )
}
