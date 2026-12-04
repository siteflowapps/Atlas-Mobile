package com.siteflow.atlas.budget.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.progress.ProgressSegment
import com.siteflow.atlas.core.presentation.components.progress.SegmentedProgressBar
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors

/** Compact budget summary for the Home screen — hero "available" + committed/actuals bar. */
@Composable
fun BudgetSpendCard(
    wallet: BudgetWallet,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors

    AtlasCard(modifier = modifier) {
        Text(
            text = AppStrings.DASH_SPEND_TITLE,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
            fontWeight = FontWeight.Medium,
            letterSpacing = AppDimens.ls_80,
        )
        Spacer(Modifier.height(AppDimens.spaceMd))
        Text(
            text = CurrencyUtils.formatInr(wallet.available),
            color = colors.primaryText,
            fontSize = AppDimens.fontHero,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = AppDimens.ls_neg72,
        )
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(
            text = "${AppStrings.DASH_AVAILABLE} · ${AppStrings.DASH_SANCTIONED} ${CurrencyUtils.formatInr(wallet.sanctioned)}",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )

        Spacer(Modifier.height(AppDimens.spaceXl))
        SegmentedProgressBar(
            segments = listOf(
                ProgressSegment(colors.brandPrimary, wallet.committedFraction),
                ProgressSegment(colors.success, wallet.actualsFraction),
            ),
            trackColor = colors.screenBackground,
        )

        Spacer(Modifier.height(AppDimens.spaceLg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Legend(colors.brandPrimary, AppStrings.DASH_LEGEND_COMMITTED, CurrencyUtils.formatInr(wallet.committed))
            Legend(colors.success, AppStrings.DASH_LEGEND_ACTUALS, CurrencyUtils.formatInr(wallet.actuals))
            Legend(colors.secondaryText, AppStrings.DASH_LEGEND_AVAILABLE, CurrencyUtils.formatInr(wallet.available))
        }
    }
}

@Composable
private fun Legend(color: Color, label: String, value: String) {
    val colors = MaterialTheme.appColors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(AppDimens.spaceMd).clip(CircleShape).background(color),
        )
        Spacer(Modifier.width(AppDimens.spaceXs))
        Column {
            Text(text = label, color = colors.secondaryText, fontSize = AppDimens.fontSm)
            Text(text = value, color = colors.primaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
        }
    }
}
