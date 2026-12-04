package com.siteflow.atlas.prs.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.prs.domain.model.PrSummary

/** Reusable PR row card — used by My PRs, PO Tracker and the Home recent-PRs list. */
@Composable
fun PrCard(
    pr: PrSummary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.appColors

    AtlasCard(modifier = modifier.clickable { onClick() }) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = pr.ref,
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
                fontWeight = FontWeight.Medium,
            )
            StatusPill(text = pr.status.label, tone = pr.status.tone)
        }

        Spacer(Modifier.height(AppDimens.spaceMd))
        Text(
            text = pr.jobName,
            color = colors.primaryText,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            text = "${pr.brand} · ${pr.activityLabel}",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )

        Spacer(Modifier.height(AppDimens.spaceLg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = CurrencyUtils.formatInr(pr.amount),
                color = colors.primaryText,
                fontSize = AppDimens.font20,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = DateUtils.isoToDisplayDate(pr.submittedAt),
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
            )
        }
    }
}
