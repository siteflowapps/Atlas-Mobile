package com.siteflow.atlas.dashboard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.dashboard.domain.model.DashboardSummary

/** "My Jobs" card — three job rollup counts from the dashboard summary. */
@Composable
fun JobsSummaryCard(
    summary: DashboardSummary,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        SectionHeader(title = AppStrings.DASH_JOBS_TITLE)
        Spacer(Modifier.height(AppDimens.spaceLg))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Stat(value = summary.jobsAwaitingVendor, label = AppStrings.DASH_JOBS_AWAITING_VENDOR)
                VerticalDivider()
                Stat(value = summary.jobsReadyToReview, label = AppStrings.DASH_JOBS_READY_REVIEW)
                VerticalDivider()
                Stat(value = summary.jobsConverted, label = AppStrings.DASH_JOBS_CONVERTED)
            }
        }
    }
}

@Composable
private fun RowScope.Stat(value: Int, label: String) {
    val colors = MaterialTheme.appColors
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value.toString(),
            color = colors.primaryText,
            fontSize = AppDimens.font28,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(
            text = label,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun VerticalDivider() {
    val colors = MaterialTheme.appColors
    Box(
        modifier = Modifier
            .width(AppDimens.dividerThickness)
            .height(AppDimens.space40)
            .background(colors.divider),
    )
}
