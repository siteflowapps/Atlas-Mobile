package com.siteflow.atlas.prs.presentation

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.prs.domain.PrDetailViewModel
import com.siteflow.atlas.prs.domain.model.Invoice
import com.siteflow.atlas.prs.domain.model.PrDetail
import com.siteflow.atlas.prs.domain.model.ShortCloseSummary
import com.siteflow.atlas.prs.domain.model.TimelineEntry
import org.koin.compose.koinInject

/**
 * Shared PR / PO detail screen. Aggregates `/prs/{ref}`, `/prs/{ref}/invoices`
 * and `/prs/{ref}/short-close/summary` for the [prRef] passed from the list tap.
 * Layout follows the Figma "PR Detail" frame + the web `MyPrDetailPage` sections.
 */
@Composable
fun PrDetailScreen(
    prRef: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PrDetailViewModel = koinInject(),
    /** When set (vendor portal), an "upload proof & invoice" CTA shows for action-needed PRs. */
    onSubmitInvoice: (() -> Unit)? = null,
    /**
     * The PR status at which this viewer may act — Brand Manager (L1) passes
     * `PENDING_L1`, Category Lead (L2) passes `PENDING_L2`. When the PR is at that
     * status, an approve / send-back / reject panel shows. `null` = read-only.
     */
    approvableStatus: PrStatus? = null,
    /** Called after a successful approve / send-back / reject — used to pop back to the queue. */
    onActionComplete: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.appColors
    val state by viewModel.state.collectAsState()

    LaunchedEffect(prRef) { viewModel.start(prRef) }

    // Pop back to the queue once an approval action succeeds.
    LaunchedEffect(state.actionCompleted) {
        if (state.actionCompleted) onActionComplete?.invoke()
    }

    val approverActions = if (approvableStatus != null) {
        ApproverActionState(
            approvableStatus = approvableStatus,
            isActing = state.isActing,
            actionError = state.actionError,
            onApprove = viewModel::approve,
            onSendBack = viewModel::sendBack,
            onReject = viewModel::reject,
            onDismissError = viewModel::dismissActionError,
        )
    } else null

    Column(
        modifier = modifier.fillMaxSize().background(colors.screenBackground),
    ) {
        DetailTopBar(title = AppStrings.PR_DETAIL_TITLE, onBack = onBack)

        LoadableBox(
            isLoading = state.isLoading,
            error = state.error,
            hasContent = state.detail != null,
            onRetry = viewModel::load,
        ) {
            state.detail?.let { DetailContent(it, onSubmitInvoice, approverActions) }
        }
    }
}

@Composable
private fun DetailTopBar(title: String, onBack: () -> Unit) {
    val colors = MaterialTheme.appColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.spaceSm, vertical = AppDimens.spaceSm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colors.primaryText)
        }
        Text(
            text = title,
            color = colors.primaryText,
            fontSize = AppDimens.fontXl,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { /* share — not wired */ }) {
            Icon(Icons.Outlined.Share, contentDescription = "Share", tint = colors.secondaryText)
        }
    }
}

/**
 * Brand Manager L1 approval action wiring, passed into [DetailContent] when the
 * PR detail is opened from the approval queue.
 */
private class ApproverActionState(
    val approvableStatus: PrStatus,
    val isActing: Boolean,
    val actionError: String?,
    val onApprove: (String?) -> Unit,
    val onSendBack: (String) -> Unit,
    val onReject: (String) -> Unit,
    val onDismissError: () -> Unit,
)

@Composable
private fun DetailContent(
    pr: PrDetail,
    onSubmitInvoice: (() -> Unit)? = null,
    approverActions: ApproverActionState? = null,
) {
    // Vendor action: a released PR with no invoice yet needs a proof/invoice submission.
    val needsInvoice = onSubmitInvoice != null &&
        pr.status == PrStatus.L4_RELEASED &&
        pr.invoices.isEmpty()

    // The approve / send-back / reject panel is only live at this viewer's approvable status.
    val canApprove = approverActions != null && pr.status == approverActions.approvableStatus

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
        HeaderBlock(pr)

        if (needsInvoice) {
            AtlasButton(
                text = AppStrings.INVOICE_PR_ACTION_CTA,
                onClick = { onSubmitInvoice?.invoke() },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (canApprove) ApproverActionPanel(approverActions)

        if (pr.timeline.isNotEmpty()) ApprovalChainCard(pr.timeline)

        JobDetailsCard(pr)
        pr.vendorName?.let { LabeledCard(AppStrings.PR_DETAIL_VENDOR, listOfNotNull(it, pr.jobType.ifBlank { null }).joinToString(" · ")) }
        LabeledCard(
            AppStrings.PR_DETAIL_GEOGRAPHY,
            pr.locations.joinToString(" · ") { it.display }.ifBlank { AppStrings.PR_DETAIL_NO_LOCATIONS },
        )
        LabeledCard(AppStrings.PR_DETAIL_BUDGET_SNAP, "${CurrencyUtils.formatInr(pr.amount)} · ${AppStrings.PR_DETAIL_WITHIN_ALLOC}")
        LabeledCard("${AppStrings.PR_DETAIL_ATTACHMENTS} (${pr.attachmentUrls.size})", attachmentsLabel(pr))
        LabeledCard(AppStrings.PR_DETAIL_REMARKS, pr.remarks?.ifBlank { null } ?: AppStrings.PR_DETAIL_NONE)
        LabeledCard(AppStrings.PR_DETAIL_LINKED_PO, pr.linkedPoNumber ?: AppStrings.PR_DETAIL_NO_PO)

        if (pr.invoices.isNotEmpty()) InvoicesCard(pr.invoices)
        pr.shortClose?.let { ShortCloseCard(it) }

        if (pr.status.isWithdrawable) {
            AtlasButton(
                text = AppStrings.PR_DETAIL_WITHDRAW,
                onClick = { /* withdraw endpoint not in scope yet */ },
                variant = AtlasButtonVariant.Destructive,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(AppDimens.spaceXl))
    }
}

private enum class BmAction { Approve, SendBack, Reject }

/** Brand Manager L1 decision panel — Approve / Send back / Reject, each behind a reason dialog. */
@Composable
private fun ApproverActionPanel(actions: ApproverActionState) {
    val colors = MaterialTheme.appColors
    var open by remember { mutableStateOf<BmAction?>(null) }

    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppStrings.BM_ACTION_PANEL_TITLE,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasButton(
            text = AppStrings.BM_ACTION_APPROVE,
            onClick = { open = BmAction.Approve },
            enabled = !actions.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        AtlasButton(
            text = AppStrings.BM_ACTION_SEND_BACK,
            onClick = { open = BmAction.SendBack },
            variant = AtlasButtonVariant.Secondary,
            enabled = !actions.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        AtlasButton(
            text = AppStrings.BM_ACTION_REJECT,
            onClick = { open = BmAction.Reject },
            variant = AtlasButtonVariant.Destructive,
            enabled = !actions.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        actions.actionError?.let {
            Spacer(Modifier.height(AppDimens.spaceSm))
            Text(text = it, color = colors.error, fontSize = AppDimens.fontSm)
        }
    }

    open?.let { action ->
        ActionReasonDialog(
            action = action,
            isActing = actions.isActing,
            onDismiss = {
                open = null
                actions.onDismissError()
            },
            onConfirm = { text ->
                when (action) {
                    BmAction.Approve -> actions.onApprove(text)
                    BmAction.SendBack -> actions.onSendBack(text)
                    BmAction.Reject -> actions.onReject(text)
                }
                open = null
            },
        )
    }
}

@Composable
private fun ActionReasonDialog(
    action: BmAction,
    isActing: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val colors = MaterialTheme.appColors
    val title: String
    val hint: String
    val reasonRequired: Boolean
    when (action) {
        BmAction.Approve -> { title = AppStrings.BM_ACTION_APPROVE_TITLE; hint = AppStrings.BM_ACTION_APPROVE_HINT; reasonRequired = false }
        BmAction.SendBack -> { title = AppStrings.BM_ACTION_SEND_BACK_TITLE; hint = AppStrings.BM_ACTION_SEND_BACK_HINT; reasonRequired = true }
        BmAction.Reject -> { title = AppStrings.BM_ACTION_REJECT_TITLE; hint = AppStrings.BM_ACTION_REJECT_HINT; reasonRequired = true }
    }
    var text by remember { mutableStateOf("") }
    val canConfirm = !isActing && (!reasonRequired || text.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.cardBackground,
        title = { Text(text = title, color = colors.primaryText) },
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
                Text(text = AppStrings.BTN_CONFIRM, color = if (canConfirm) colors.brandPrimary else colors.secondaryText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = AppStrings.BTN_CANCEL, color = colors.secondaryText)
            }
        },
    )
}

@Composable
private fun HeaderBlock(pr: PrDetail) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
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
            text = CurrencyUtils.formatInr(pr.amount),
            color = colors.primaryText,
            fontSize = AppDimens.fontHero,
            fontWeight = FontWeight.SemiBold,
        )
        if (pr.brandLine.isNotBlank()) {
            Spacer(Modifier.height(AppDimens.spaceXxs))
            Text(text = pr.brandLine, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        }
        pr.submittedAt?.let {
            Spacer(Modifier.height(AppDimens.spaceMd))
            Text(
                text = "${AppStrings.PR_DETAIL_SUBMITTED} ${DateUtils.isoToDisplayDate(it)} · ${AppStrings.PR_DETAIL_RAISED_BY} ${pr.raisedByName}",
                color = colors.secondaryText,
                fontSize = AppDimens.fontSm,
            )
        }
    }
}

@Composable
private fun ApprovalChainCard(timeline: List<TimelineEntry>) {
    val colors = MaterialTheme.appColors
    Column {
        Text(
            text = AppStrings.PR_DETAIL_APPROVAL,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = AppDimens.spaceMd),
        )
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
                timeline.forEach { entry ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = AppDimens.spaceXs)
                                .size(AppDimens.spaceMd)
                                .clip(CircleShape)
                                .background(toneColor(entry.status.tone)),
                        )
                        Spacer(Modifier.width(AppDimens.spaceLg))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = entry.actorName.ifBlank { entry.actorRole },
                                    color = colors.primaryText,
                                    fontSize = AppDimens.fontLg,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                StatusPill(text = entry.status.label, tone = entry.status.tone)
                            }
                            if (entry.actorRole.isNotBlank()) {
                                Text(text = roleLabel(entry.actorRole), color = colors.secondaryText, fontSize = AppDimens.fontSm)
                            }
                            entry.at?.let {
                                Text(text = DateUtils.isoToDisplayDate(it), color = colors.secondaryText, fontSize = AppDimens.fontSm)
                            }
                            entry.comment?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(AppDimens.spaceXxs))
                                Text(text = it, color = colors.primaryText, fontSize = AppDimens.fontSm)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobDetailsCard(pr: PrDetail) {
    val colors = MaterialTheme.appColors
    var expanded by remember { mutableStateOf(false) }
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Text(text = AppStrings.PR_DETAIL_JOB, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(AppDimens.spaceSm))
        Text(text = pr.jobName, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
        pr.jobDescription?.takeIf { it.isNotBlank() }?.let { desc ->
            Spacer(Modifier.height(AppDimens.spaceXs))
            Text(
                text = desc,
                color = colors.secondaryText,
                fontSize = AppDimens.fontMd,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
            )
            Text(
                text = if (expanded) AppStrings.PR_DETAIL_SHOW_LESS else AppStrings.PR_DETAIL_SHOW_MORE,
                color = colors.brandPrimary,
                fontSize = AppDimens.fontSm,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .padding(top = AppDimens.spaceXs)
                    .clickable { expanded = !expanded },
            )
        }
    }
}

@Composable
private fun LabeledCard(label: String, value: String) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(AppDimens.spaceXxs))
                Text(text = value, color = colors.primaryText, fontSize = AppDimens.fontLg)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.secondaryText,
                modifier = Modifier.size(AppDimens.iconMd),
            )
        }
    }
}

@Composable
private fun InvoicesCard(invoices: List<Invoice>) {
    val colors = MaterialTheme.appColors
    Column {
        Text(
            text = "${AppStrings.PR_DETAIL_INVOICES} (${invoices.size})",
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = AppDimens.spaceMd),
        )
        Column(verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg)) {
            invoices.forEach { inv ->
                AtlasCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = inv.invoiceNumber, color = colors.primaryText, fontSize = AppDimens.fontLg, fontWeight = FontWeight.SemiBold)
                        StatusPill(text = inv.status, tone = invoiceTone(inv.status))
                    }
                    Spacer(Modifier.height(AppDimens.spaceXs))
                    Text(
                        text = "${CurrencyUtils.formatInr(inv.amount)} · ${inv.percentComplete}% complete",
                        color = colors.secondaryText,
                        fontSize = AppDimens.fontMd,
                    )
                    inv.invoiceDate?.let {
                        Text(text = DateUtils.isoToDisplayDate(it), color = colors.secondaryText, fontSize = AppDimens.fontSm)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShortCloseCard(sc: ShortCloseSummary) {
    val colors = MaterialTheme.appColors
    Column {
        Text(
            text = AppStrings.PR_DETAIL_SHORT_CLOSE,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = AppDimens.spaceMd),
        )
        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            ShortCloseRow(AppStrings.PR_DETAIL_SC_ALLOCATED, sc.allocatedAmount)
            Spacer(Modifier.height(AppDimens.spaceSm))
            ShortCloseRow(AppStrings.PR_DETAIL_SC_INVOICED, sc.invoicedAmount)
            Spacer(Modifier.height(AppDimens.spaceSm))
            ShortCloseRow(AppStrings.PR_DETAIL_SC_REMAINING, sc.remaining)
            if (!sc.canRaise && !sc.blockReason.isNullOrBlank()) {
                Spacer(Modifier.height(AppDimens.spaceMd))
                Text(text = sc.blockReason, color = colors.secondaryText, fontSize = AppDimens.fontSm)
            }
        }
    }
}

@Composable
private fun ShortCloseRow(label: String, amount: Long) {
    val colors = MaterialTheme.appColors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = colors.secondaryText, fontSize = AppDimens.fontMd)
        Text(text = CurrencyUtils.formatInr(amount), color = colors.primaryText, fontSize = AppDimens.fontMd, fontWeight = FontWeight.Medium)
    }
}

private fun attachmentsLabel(pr: PrDetail): String =
    if (pr.attachmentUrls.isEmpty()) AppStrings.PR_DETAIL_NONE
    else pr.attachmentUrls.joinToString("\n") { it.substringBefore('?').substringAfterLast('/') }

private fun roleLabel(role: String): String =
    role.lowercase().split('_').joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }

private fun invoiceTone(status: String) = when (status.uppercase()) {
    "APPROVED" -> com.siteflow.atlas.core.presentation.components.pill.StatusTone.Success
    "REJECTED" -> com.siteflow.atlas.core.presentation.components.pill.StatusTone.Danger
    "PENDING", "SUBMITTED" -> com.siteflow.atlas.core.presentation.components.pill.StatusTone.Warning
    else -> com.siteflow.atlas.core.presentation.components.pill.StatusTone.Neutral
}

@Composable
private fun toneColor(tone: com.siteflow.atlas.core.presentation.components.pill.StatusTone): Color {
    val colors = MaterialTheme.appColors
    return when (tone) {
        com.siteflow.atlas.core.presentation.components.pill.StatusTone.Warning -> colors.warning
        com.siteflow.atlas.core.presentation.components.pill.StatusTone.Info -> colors.info
        com.siteflow.atlas.core.presentation.components.pill.StatusTone.Success -> colors.success
        com.siteflow.atlas.core.presentation.components.pill.StatusTone.Danger -> colors.error
        com.siteflow.atlas.core.presentation.components.pill.StatusTone.Neutral -> colors.secondaryText
    }
}

/** PR statuses where the raiser can still withdraw (pre-approval). */
private val PrStatus.isWithdrawable: Boolean
    get() = this == PrStatus.DRAFT || this == PrStatus.PENDING_L1 || this == PrStatus.PENDING_L2
