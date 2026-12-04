package com.siteflow.atlas.dashboard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.common.SectionHeader
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.dashboard.domain.model.DashboardSummary

/**
 * "My PRs" card — headline Open/Total counts plus a per-status breakdown
 * (one row per non-zero status: [StatusPill] + count).
 */
@Composable
fun PrStatusCard(
    summary: DashboardSummary,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColors
    val buckets = summary.nonZeroPrCounts

    Column(modifier = modifier) {
        SectionHeader(title = AppStrings.DASH_PRS_TITLE, count = summary.openPrs)
        Spacer(Modifier.height(AppDimens.spaceLg))
        AtlasCard(modifier = Modifier.fillMaxWidth()) {

            // Headline Open / Total
            Row(verticalAlignment = Alignment.Bottom) {
                Metric(value = summary.openPrs, label = AppStrings.DASH_PRS_OPEN, emphasised = true)
                Spacer(Modifier.width(AppDimens.spaceXxl))
                Metric(value = summary.totalPrs, label = AppStrings.DASH_PRS_TOTAL, emphasised = false)
            }

            if (buckets.isEmpty()) {
                Spacer(Modifier.height(AppDimens.spaceLg))
                Text(
                    text = AppStrings.DASH_EMPTY_PRS,
                    color = colors.secondaryText,
                    fontSize = AppDimens.fontMd,
                )
            } else {
                Spacer(Modifier.height(AppDimens.spaceXl))
                Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
                    buckets.forEach { bucket ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            StatusPill(text = bucket.status.label, tone = bucket.status.tone)
                            Text(
                                text = bucket.count.toString(),
                                color = colors.primaryText,
                                fontSize = AppDimens.fontLg,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Metric(value: Int, label: String, emphasised: Boolean) {
    val colors = MaterialTheme.appColors
    Row(verticalAlignment = Alignment.Bottom) {
        Text(
            text = value.toString(),
            color = if (emphasised) colors.brandPrimary else colors.primaryText,
            fontSize = AppDimens.fontHero,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.width(AppDimens.spaceSm))
        Text(
            text = label,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
            modifier = Modifier.height(AppDimens.spaceXxl),
        )
    }
}
