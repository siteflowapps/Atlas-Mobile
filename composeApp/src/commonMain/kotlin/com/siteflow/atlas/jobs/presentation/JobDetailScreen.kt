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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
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
    /** True in the vendor portal — surfaces the vendor's own notes and the post-quote status note. */
    isVendor: Boolean = false,
    /** When set (negotiation portal), an approve / request-revision / reject panel shows for jobs in negotiation. */
    negotiation: JobNegotiationHandles? = null,
    /** When set (ME home), a verify & convert-to-PR / reject-quote / cancel action panel shows. */
    meActions: MeJobHandles? = null,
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
            state.detail?.let { Content(it, onSubmitQuote, isVendor, negotiation, meActions) }
        }
    }
}

/**
 * ME job-action wiring for [JobDetailScreen]. The verify & convert card shows while
 * the job is `VENDOR_SUBMITTED`; Cancel job shows for any live (unconverted) job.
 */
class MeJobHandles(
    val isActing: Boolean,
    val actionError: String?,
    val onConvert: (Double, String?) -> Unit,
    val onRejectQuote: (String, String) -> Unit,
    val onCancel: (String?) -> Unit,
    val onDismissError: () -> Unit,
)

/**
 * Procurement-negotiation decision wiring for [JobDetailScreen]. Passed in by the
 * negotiation portal; the panel shows only while the job is `PROCUREMENT_NEGOTIATION_PENDING`.
 */
class JobNegotiationHandles(
    val isActing: Boolean,
    /** True while a supporting document is still uploading — blocks Send to ME. */
    val isUploading: Boolean,
    val actionError: String?,
    val attachments: List<NegAttachmentUi>,
    val onApprove: (Double?, String) -> Unit,
    val onReject: (String) -> Unit,
    val onClarify: (String) -> Unit,
    val onPickFile: () -> Unit,
    val onRemoveFile: (Int) -> Unit,
    val onDismissError: () -> Unit,
)

/** A supporting-document row shown in the negotiation approve form. */
data class NegAttachmentUi(
    val id: Int,
    val name: String,
    val isUploading: Boolean,
    val error: String?,
)

@Composable
private fun Content(
    job: JobDetail,
    onSubmitQuote: (() -> Unit)?,
    isVendor: Boolean,
    negotiation: JobNegotiationHandles? = null,
    meActions: MeJobHandles? = null,
) {
    // A vendor can quote only while the job is awaiting their quote.
    val canQuote = onSubmitQuote != null &&
        job.status == JobStatus.SENT_TO_VENDOR &&
        !job.hasVendorSubmission
    // After the vendor submits but before the job is converted to a PR, show the
    // "what happens next" note (vendor portal only).
    val showQuoteInfo = isVendor && job.hasVendorSubmission && job.convertedToPrRef == null
    // ME can cancel any live job that hasn't been converted / rejected / cancelled.
    val canCancel = meActions != null &&
        job.convertedToPrRef == null && job.rejectionReason == null && job.cancellationReason == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
        HeaderCard(job)
        ConvertedBanner(job)
        if (meActions != null && job.status == JobStatus.VENDOR_SUBMITTED) {
            MeVerifyCard(meActions, job.quotedAmount)
        }
        if (negotiation != null && job.status == JobStatus.PROCUREMENT_NEGOTIATION_PENDING) {
            NegotiationActionPanel(negotiation, job.quotedAmount)
        }
        if (canQuote) {
            AtlasButton(
                text = AppStrings.QUOTE_CTA,
                onClick = { onSubmitQuote?.invoke() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (job.timeline.isNotEmpty()) TimelineCard(job)
        if (job.hasVendorSubmission) VendorSubmissionCard(job, showNotes = isVendor)
        if (showQuoteInfo) QuoteSubmittedNote()
        if (canCancel && meActions != null) CancelJobButton(meActions)
        Spacer(Modifier.height(AppDimens.spaceXl))
    }
}

private enum class NegAction { Clarify, Reject }

/**
 * Procurement-negotiation panel — an inline "Negotiate & send to ME" form (final
 * amount + required note → approve) plus Ask vendor / Reject. Mirrors the web
 * negotiation card.
 */
@Composable
private fun NegotiationActionPanel(handles: JobNegotiationHandles, quotedAmount: Long?) {
    val colors = MaterialTheme.appColors
    var open by remember { mutableStateOf<NegAction?>(null) }
    var amount by remember { mutableStateOf(quotedAmount?.toString().orEmpty()) }
    var note by remember { mutableStateOf("") }
    val canSend = note.isNotBlank() && !handles.isActing && !handles.isUploading

    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            AppStrings.NEG_ACTION_TITLE,
            color = colors.primaryText,
            fontSize = AppDimens.fontLg,
            fontWeight = FontWeight.SemiBold,
        )
        // Vendor quoted (read-only reference).
        quotedAmount?.let {
            Spacer(Modifier.height(AppDimens.spaceMd))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(AppStrings.NEG_VENDOR_QUOTED, color = colors.secondaryText, fontSize = AppDimens.fontMd)
                Text(CurrencyUtils.formatInr(it), color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasTextField(
            value = amount,
            onValueChange = { input -> amount = input.filter { it.isDigit() } },
            label = AppStrings.NEG_FINAL_AMOUNT,
            placeholder = AppStrings.NEG_FINAL_AMOUNT,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = !handles.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasTextField(
            value = note,
            onValueChange = { note = it },
            label = AppStrings.NEG_NOTE_LABEL,
            placeholder = AppStrings.NEG_NOTE_HINT,
            singleLine = false,
            enabled = !handles.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(AppStrings.NEG_NOTE_HELPER, color = colors.secondaryText, fontSize = AppDimens.fontSm)

        // Supporting documents (optional).
        Spacer(Modifier.height(AppDimens.spaceMd))
        Text(AppStrings.NEG_DOCS_LABEL, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(AppDimens.spaceSm))
        handles.attachments.forEach { file ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = AppDimens.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(file.name, color = colors.primaryText, fontSize = AppDimens.fontMd, maxLines = 1)
                    when {
                        file.isUploading -> Text(AppStrings.NEG_DOCS_UPLOADING, color = colors.secondaryText, fontSize = AppDimens.fontSm)
                        file.error != null -> Text(file.error, color = colors.error, fontSize = AppDimens.fontSm)
                    }
                }
                if (!file.isUploading) {
                    TextButton(onClick = { handles.onRemoveFile(file.id) }) {
                        Text(AppStrings.NEG_DOCS_REMOVE, color = colors.secondaryText)
                    }
                }
            }
        }
        AtlasButton(
            text = AppStrings.NEG_DOCS_ATTACH,
            onClick = handles.onPickFile,
            variant = AtlasButtonVariant.Secondary,
            enabled = !handles.isActing,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasButton(
            text = AppStrings.NEG_BTN_SEND,
            onClick = { handles.onApprove(amount.toDoubleOrNull(), note) },
            enabled = canSend,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceSm)) {
            AtlasButton(
                text = AppStrings.NEG_BTN_ASK_VENDOR,
                onClick = { open = NegAction.Clarify },
                variant = AtlasButtonVariant.Secondary,
                enabled = !handles.isActing,
                modifier = Modifier.weight(1f),
            )
            AtlasButton(
                text = AppStrings.NEG_BTN_REJECT,
                onClick = { open = NegAction.Reject },
                variant = AtlasButtonVariant.Destructive,
                enabled = !handles.isActing,
                modifier = Modifier.weight(1f),
            )
        }
        handles.actionError?.let {
            Spacer(Modifier.height(AppDimens.spaceSm))
            Text(it, color = colors.error, fontSize = AppDimens.fontSm)
        }
    }

    when (open) {
        NegAction.Clarify -> NegotiationReasonDialog(
            title = AppStrings.NEG_CLARIFY_TITLE,
            hint = AppStrings.NEG_CLARIFY_HINT,
            isActing = handles.isActing,
            onDismiss = { open = null; handles.onDismissError() },
            onConfirm = { handles.onClarify(it); open = null },
        )
        NegAction.Reject -> NegotiationReasonDialog(
            title = AppStrings.NEG_REJECT_TITLE,
            hint = AppStrings.NEG_REJECT_HINT,
            isActing = handles.isActing,
            onDismiss = { open = null; handles.onDismissError() },
            onConfirm = { handles.onReject(it); open = null },
        )
        null -> Unit
    }
}

@Composable
private fun NegotiationReasonDialog(
    title: String,
    hint: String,
    isActing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val colors = MaterialTheme.appColors
    var text by remember { mutableStateOf("") }
    val canConfirm = !isActing && text.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        title = { Text(title, color = colors.primaryText) },
        text = {
            AtlasTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = hint,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }, enabled = canConfirm) {
                Text(AppStrings.BTN_CONFIRM, color = if (canConfirm) colors.brandPrimary else colors.secondaryText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.BTN_CANCEL, color = colors.secondaryText) }
        },
    )
}

private enum class MeAction { Convert, Reject }

/** ME "YOUR ACTION" card — verify the vendor submission, convert to PR or reject the quote. */
@Composable
private fun MeVerifyCard(handles: MeJobHandles, quotedAmount: Long?) {
    val colors = MaterialTheme.appColors
    var open by remember { mutableStateOf<MeAction?>(null) }

    AtlasCard(modifier = Modifier.fillMaxWidth(), accentColor = colors.success) {
        Text(AppStrings.JOB_ME_ACTION_LABEL, color = colors.success, fontSize = AppDimens.fontSm, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(AppDimens.spaceXs))
        Text(AppStrings.JOB_ME_VERIFY_TITLE, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(AppStrings.JOB_ME_VERIFY_SUB, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasButton(
            text = AppStrings.JOB_ME_CONVERT,
            onClick = { open = MeAction.Convert },
            enabled = !handles.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        AtlasButton(
            text = AppStrings.JOB_ME_REJECT_QUOTE,
            onClick = { open = MeAction.Reject },
            variant = AtlasButtonVariant.Secondary,
            enabled = !handles.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        handles.actionError?.let {
            Spacer(Modifier.height(AppDimens.spaceSm))
            Text(it, color = colors.error, fontSize = AppDimens.fontSm)
        }
    }

    when (open) {
        MeAction.Convert -> MeConvertDialog(
            quotedAmount = quotedAmount,
            isActing = handles.isActing,
            onDismiss = { open = null; handles.onDismissError() },
            onConfirm = { amount, remarks -> handles.onConvert(amount, remarks); open = null },
        )
        MeAction.Reject -> MeRejectQuoteDialog(
            isActing = handles.isActing,
            onDismiss = { open = null; handles.onDismissError() },
            onConfirm = { mode, reason -> handles.onRejectQuote(mode, reason); open = null },
        )
        null -> Unit
    }
}

/** ME "Cancel job" — a ghost button below the action card, behind a reason dialog. */
@Composable
private fun CancelJobButton(handles: MeJobHandles) {
    var open by remember { mutableStateOf(false) }
    AtlasButton(
        text = AppStrings.JOB_ME_CANCEL,
        onClick = { open = true },
        variant = AtlasButtonVariant.Secondary,
        enabled = !handles.isActing,
        modifier = Modifier.fillMaxWidth(),
    )
    if (open) {
        MeCancelDialog(
            isActing = handles.isActing,
            onDismiss = { open = false; handles.onDismissError() },
            onConfirm = { reason -> handles.onCancel(reason); open = false },
        )
    }
}

@Composable
private fun MeConvertDialog(
    quotedAmount: Long?,
    isActing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Double, String?) -> Unit,
) {
    val colors = MaterialTheme.appColors
    var amount by remember { mutableStateOf(quotedAmount?.toString().orEmpty()) }
    var remarks by remember { mutableStateOf("") }
    val canConfirm = !isActing && amount.toDoubleOrNull()?.let { it > 0 } == true

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        title = { Text(AppStrings.JOB_CONVERT_TITLE, color = colors.primaryText) },
        text = {
            Column {
                AtlasTextField(
                    value = amount,
                    onValueChange = { input -> amount = input.filter { it.isDigit() } },
                    label = AppStrings.JOB_CONVERT_AMOUNT_LABEL,
                    placeholder = AppStrings.JOB_CONVERT_AMOUNT_HINT,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(AppDimens.spaceMd))
                AtlasTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    placeholder = AppStrings.JOB_CONVERT_REMARKS_HINT,
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { amount.toDoubleOrNull()?.let { onConfirm(it, remarks.ifBlank { null }) } }, enabled = canConfirm) {
                Text(AppStrings.BTN_CONFIRM, color = if (canConfirm) colors.brandPrimary else colors.secondaryText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.BTN_CANCEL, color = colors.secondaryText) }
        },
    )
}

@Composable
private fun MeRejectQuoteDialog(
    isActing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit,
) {
    val colors = MaterialTheme.appColors
    var mode by remember { mutableStateOf("SOFT") }
    var reason by remember { mutableStateOf("") }
    val canConfirm = !isActing && reason.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        title = { Text(AppStrings.JOB_REJECT_TITLE, color = colors.primaryText) },
        text = {
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppDimens.spaceSm)) {
                    AtlasButton(
                        text = AppStrings.JOB_REJECT_MODE_SOFT,
                        onClick = { mode = "SOFT" },
                        variant = if (mode == "SOFT") AtlasButtonVariant.Primary else AtlasButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    AtlasButton(
                        text = AppStrings.JOB_REJECT_MODE_HARD,
                        onClick = { mode = "HARD" },
                        variant = if (mode == "HARD") AtlasButtonVariant.Primary else AtlasButtonVariant.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(AppDimens.spaceXxs))
                Text(
                    if (mode == "SOFT") AppStrings.JOB_REJECT_SOFT_DESC else AppStrings.JOB_REJECT_HARD_DESC,
                    color = colors.secondaryText,
                    fontSize = AppDimens.fontSm,
                )
                Spacer(Modifier.height(AppDimens.spaceMd))
                AtlasTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    placeholder = AppStrings.JOB_REJECT_HINT,
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(mode, reason) }, enabled = canConfirm) {
                Text(AppStrings.BTN_CONFIRM, color = if (canConfirm) colors.brandPrimary else colors.secondaryText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.BTN_CANCEL, color = colors.secondaryText) }
        },
    )
}

@Composable
private fun MeCancelDialog(
    isActing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit,
) {
    val colors = MaterialTheme.appColors
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        title = { Text(AppStrings.JOB_CANCEL_TITLE, color = colors.primaryText) },
        text = {
            AtlasTextField(
                value = reason,
                onValueChange = { reason = it },
                placeholder = AppStrings.JOB_CANCEL_HINT,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason.ifBlank { null }) }, enabled = !isActing) {
                Text(AppStrings.BTN_CONFIRM, color = colors.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(AppStrings.BTN_CANCEL, color = colors.secondaryText) }
        },
    )
}

/** Vendor-only "what happens next" note shown after a quote is submitted. */
@Composable
private fun QuoteSubmittedNote() {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth(), accentColor = colors.brandPrimary) {
        Text(
            AppStrings.JOB_DETAIL_QUOTE_INFO,
            color = colors.secondaryText,
            fontSize = AppDimens.fontMd,
        )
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
private fun VendorSubmissionCard(job: JobDetail, showNotes: Boolean = false) {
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
            // Vendor's own notes submitted with the quote (vendor portal only).
            if (showNotes) {
                job.vendorNotes?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(AppDimens.spaceLg))
                    Text(AppStrings.JOB_DETAIL_NOTES, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(AppDimens.spaceXxs))
                    Text(it, color = colors.primaryText, fontSize = AppDimens.fontLg)
                }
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
