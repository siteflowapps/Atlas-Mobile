package com.siteflow.atlas.jobs.presentation

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.pill.StatusTone
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.domain.JobDetailViewModel
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.jobs.domain.model.JobFile
import com.siteflow.atlas.jobs.domain.model.JobStatus
import org.koin.compose.koinInject

/**
 * Job detail screen — all job fields + vendor submission with downloadable
 * attachments. Follows the web "Job detail" layout adapted to the mobile theme.
 */
@Composable
fun JobDetailScreen(
    jobRef: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JobDetailViewModel = koinInject(),
    /** When set (vendor portal), a "Submit quote" CTA shows for quotable jobs. */
    onSubmitQuote: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.appColors
    val state by viewModel.state.collectAsState()

    LaunchedEffect(jobRef) { viewModel.start(jobRef) }

    Column(modifier = modifier.fillMaxSize().background(colors.screenBackground)) {
        BackTopBar(title = AppStrings.JOB_DETAIL_TITLE, onBack = onBack)
        LoadableBox(
            isLoading = state.isLoading,
            error = state.error,
            hasContent = state.detail != null,
            onRetry = viewModel::load,
        ) {
            state.detail?.let { Content(it, onSubmitQuote) }
        }
    }
}

@Composable
private fun Content(job: JobDetail, onSubmitQuote: (() -> Unit)?) {
    // A vendor can quote only while the job is awaiting their quote.
    val canQuote = onSubmitQuote != null &&
        job.status == JobStatus.SENT_TO_VENDOR &&
        !job.hasVendorSubmission

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
        HeaderCard(job)
        ConvertedBanner(job)
        if (canQuote) {
            AtlasButton(
                text = AppStrings.QUOTE_CTA,
                onClick = { onSubmitQuote?.invoke() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (job.timeline.isNotEmpty()) TimelineCard(job)
        if (job.hasVendorSubmission) VendorSubmissionCard(job)
        Spacer(Modifier.height(AppDimens.spaceXl))
    }
}

@Composable
private fun HeaderCard(job: JobDetail) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(job.ref, color = colors.secondaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
            StatusPill(text = job.status.label, tone = job.status.tone)
        }
        if (job.activityLabel.isNotBlank()) {
            Spacer(Modifier.height(AppDimens.spaceXs))
            Text(job.activityLabel, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        }
        Spacer(Modifier.height(AppDimens.spaceLg))
        Field(AppStrings.JOB_DETAIL_JOB_NAME, job.jobName)
        Field(
            AppStrings.JOB_DETAIL_VENDOR,
            buildString {
                append(job.vendorName ?: AppStrings.JOB_DETAIL_DASH)
                if (!job.vendorSapCode.isNullOrBlank()) append("  ·  ${AppStrings.JOB_DETAIL_SAP_PREFIX}${job.vendorSapCode}")
            },
        )
        Field(AppStrings.JOB_DETAIL_BRAND_CAT, job.brandCategory)
        job.jobDescription?.takeIf { it.isNotBlank() }?.let { Field(AppStrings.JOB_DETAIL_DESCRIPTION, it) }
        if (job.states.isNotBlank()) Field(AppStrings.JOB_DETAIL_STATES, job.states)
        if (job.cities.isNotBlank()) Field(AppStrings.JOB_DETAIL_CITIES, job.cities)
    }
}

@Composable
private fun Field(label: String, value: String) {
    val colors = MaterialTheme.appColors
    Column(modifier = Modifier.padding(top = AppDimens.spaceMd)) {
        Text(label, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(value, color = colors.primaryText, fontSize = AppDimens.fontLg)
    }
}

@Composable
private fun ConvertedBanner(job: JobDetail) {
    val colors = MaterialTheme.appColors
    val ref = job.convertedToPrRef ?: return
    AtlasCard(modifier = Modifier.fillMaxWidth(), accentColor = colors.success) {
        Text(AppStrings.JOB_DETAIL_CONVERTED, color = colors.success, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(
            "${AppStrings.JOB_DETAIL_CONV_PREFIX}$ref${AppStrings.JOB_DETAIL_CONV_SUFFIX}",
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
    }
}

@Composable
private fun TimelineCard(job: JobDetail) {
    val colors = MaterialTheme.appColors
    Column {
        Text(
            AppStrings.JOB_DETAIL_TIMELINE,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = AppDimens.spaceMd),
        )
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
                job.timeline.forEach { e ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = AppDimens.spaceXs)
                                .size(AppDimens.spaceMd)
                                .clip(CircleShape)
                                .background(colors.brandPrimary),
                        )
                        Spacer(Modifier.width(AppDimens.spaceLg))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(e.title, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
                            e.at?.let {
                                Text(DateUtils.isoToDisplayDate(it), color = colors.secondaryText, fontSize = AppDimens.fontSm)
                            }
                            e.subtitle?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(AppDimens.spaceXxs))
                                Text(it, color = colors.secondaryText, fontSize = AppDimens.fontSm)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VendorSubmissionCard(job: JobDetail) {
    val colors = MaterialTheme.appColors
    Column {
        Text(
            AppStrings.JOB_DETAIL_SUBMISSION,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = AppDimens.spaceMd),
        )
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(AppStrings.JOB_DETAIL_SUBMISSION, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
                StatusPill(text = AppStrings.JOB_DETAIL_SUBMITTED, tone = StatusTone.Success)
            }
            job.quotedAmount?.let {
                Spacer(Modifier.height(AppDimens.spaceLg))
                Text(AppStrings.JOB_DETAIL_QUOTED, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(AppDimens.spaceXxs))
                Text(CurrencyUtils.formatInr(it), color = colors.success, fontSize = AppDimens.font28, fontWeight = FontWeight.SemiBold)
            }
            job.submittedAt?.let {
                Spacer(Modifier.height(AppDimens.spaceLg))
                Text(AppStrings.JOB_DETAIL_SUBMITTED_ON, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(AppDimens.spaceXxs))
                Text(DateUtils.isoToDisplayDate(it), color = colors.primaryText, fontSize = AppDimens.fontLg)
            }
            if (job.files.isNotEmpty()) {
                Spacer(Modifier.height(AppDimens.spaceLg))
                Text(
                    "${AppStrings.JOB_DETAIL_FILES} (${job.files.size})",
                    color = colors.secondaryText,
                    fontSize = AppDimens.fontSm,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(AppDimens.spaceMd))
                Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceMd)) {
                    job.files.forEach { FileRow(it) }
                }
            }
        }
    }
}

@Composable
private fun FileRow(file: JobFile) {
    val colors = MaterialTheme.appColors
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(file.label, color = colors.primaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(AppDimens.spaceXxs))
            StatusPill(text = file.typeLabel, tone = StatusTone.Info)
        }
        Spacer(Modifier.width(AppDimens.spaceMd))
        AtlasButton(
            text = AppStrings.JOB_DETAIL_OPEN,
            onClick = { runCatching { uriHandler.openUri(file.url) } },
            variant = AtlasButtonVariant.Secondary,
        )
    }
}
