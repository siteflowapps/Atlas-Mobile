package com.siteflow.atlas.jobs.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.domain.model.JobSummary

/** Job row card — mirrors the web "My Jobs" row (ref, name/vendor, brand·activity, status, created). */
@Composable
fun JobCard(
    job: JobSummary,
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
                text = job.ref,
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
                fontWeight = FontWeight.Medium,
            )
            StatusPill(text = job.status.label, tone = job.status.tone)
        }

        Spacer(Modifier.height(AppDimens.spaceMd))
        Text(
            text = job.jobName,
            color = colors.primaryText,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.SemiBold,
        )
        if (job.brand.isNotBlank() || job.activityLabel.isNotBlank()) {
            Spacer(Modifier.height(AppDimens.spaceXxs))
            Text(
                text = listOf(job.brand, job.activityLabel).filter { it.isNotBlank() }.joinToString(" · "),
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
            )
        }

        Spacer(Modifier.height(AppDimens.spaceLg))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (job.vendor.isNotBlank()) {
                Text(text = job.vendor, color = colors.secondaryText, fontSize = AppDimens.fontSm)
            } else {
                Spacer(Modifier.height(AppDimens.spaceXs))
            }
            Text(
                text = DateUtils.isoToDisplayDate(job.createdAt),
                color = colors.secondaryText,
                fontSize = AppDimens.fontSm,
            )
        }

        Spacer(Modifier.height(AppDimens.spaceMd))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            Text(
                text = AppStrings.JOBS_VIEW_DETAIL,
                color = colors.brandPrimary,
                fontSize = AppDimens.fontSm,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(AppDimens.spaceXxs))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.brandPrimary,
                modifier = Modifier.size(AppDimens.iconSm),
            )
        }
    }
}
