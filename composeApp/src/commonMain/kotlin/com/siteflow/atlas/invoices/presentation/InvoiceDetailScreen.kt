package com.siteflow.atlas.invoices.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.button.AtlasButtonVariant
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.invoices.domain.InvoiceDetailViewModel
import com.siteflow.atlas.invoices.domain.model.InvoiceDetail
import org.koin.compose.koinInject

/**
 * Invoice detail. Read-only by default (Brand Manager tracking). When
 * [financeReview] is set, a Finance approve / reject / request-docs panel shows
 * for invoices not yet decided; [onActionComplete] pops back on success.
 */
@Composable
fun InvoiceDetailScreen(
    invoiceId: String,
    modifier: Modifier = Modifier,
    financeReview: Boolean = false,
    onActionComplete: (() -> Unit)? = null,
    viewModel: InvoiceDetailViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val colors = MaterialTheme.appColors

    LaunchedEffect(invoiceId) { viewModel.start(invoiceId) }

    LaunchedEffect(state.actionCompleted) {
        if (state.actionCompleted) onActionComplete?.invoke()
    }

    val review = if (financeReview) {
        InvoiceReviewHandles(
            isActing = state.isActing,
            actionError = state.actionError,
            onApprove = viewModel::approve,
            onReject = viewModel::reject,
            onClarify = viewModel::askClarification,
            onDismissError = viewModel::dismissActionError,
        )
    } else null

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.detail != null,
        onRetry = viewModel::load,
        modifier = modifier.fillMaxSize().background(colors.screenBackground),
    ) {
        state.detail?.let { Content(it, review) }
    }
}

private class InvoiceReviewHandles(
    val isActing: Boolean,
    val actionError: String?,
    val onApprove: () -> Unit,
    val onReject: (String) -> Unit,
    val onClarify: (String) -> Unit,
    val onDismissError: () -> Unit,
)

@Composable
private fun Content(inv: InvoiceDetail, review: InvoiceReviewHandles? = null) {
    val colors = MaterialTheme.appColors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
        // Only offer the review panel while the invoice has no Finance decision yet.
        if (review != null && inv.financeDecision.isNullOrBlank()) FinanceReviewPanel(review)

        AtlasCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = inv.invoiceNumber, color = colors.primaryText, fontSize = AppDimens.fontXl, fontWeight = FontWeight.SemiBold)
                StatusPill(text = invoiceStatusLabel(inv.status), tone = invoiceStatusTone(inv.status))
            }
            Spacer(Modifier.height(AppDimens.spaceMd))
            Text(text = CurrencyUtils.formatInr(inv.amount), color = colors.primaryText, fontSize = AppDimens.fontH1, fontWeight = FontWeight.SemiBold)
            Text(text = "${inv.percentComplete}% complete", color = colors.secondaryText, fontSize = AppDimens.fontMd)
            inv.invoiceDate.takeIf { it.isNotBlank() }?.let {
                Text(text = DateUtils.isoToDisplayDate(it), color = colors.secondaryText, fontSize = AppDimens.fontSm)
            }
        }

        LabeledCard(AppStrings.INVOICE_PR, inv.prRef ?: AppStrings.INVOICE_NONE)
        LabeledCard(AppStrings.INVOICE_PO, inv.poNumber ?: AppStrings.INVOICE_NONE)
        LabeledCard(
            AppStrings.INVOICE_SUBMITTED_BY,
            listOfNotNull(inv.submittedByName, inv.submittedAt?.let { DateUtils.isoToDisplayDate(it) }).joinToString(" · ").ifBlank { AppStrings.INVOICE_NONE },
        )
        LabeledCard(
            AppStrings.INVOICE_WORK,
            listOfNotNull(
                inv.workDescription?.ifBlank { null },
                inv.workCompletionDate?.let { DateUtils.isoToDisplayDate(it) },
            ).joinToString(" · ").ifBlank { AppStrings.INVOICE_NONE },
        )

        val meReview = listOfNotNull(
            inv.meDecision?.ifBlank { null },
            inv.meReviewedByName,
            inv.meRejectionReason?.ifBlank { null },
            inv.meClarificationComment?.ifBlank { null },
        ).joinToString(" · ")
        if (meReview.isNotBlank()) LabeledCard(AppStrings.INVOICE_ME_REVIEW, meReview)

        val finance = listOfNotNull(inv.financeDecision?.ifBlank { null }, inv.financeComment?.ifBlank { null }).joinToString(" · ")
        if (finance.isNotBlank()) LabeledCard(AppStrings.INVOICE_FINANCE, finance)

        val attachments = inv.invoiceCopyUrls.size + inv.gstInvoiceUrls.size + inv.workProofUrls.size
        LabeledCard("${AppStrings.INVOICE_ATTACHMENTS} ($attachments)", attachmentsLabel(inv))

        Spacer(Modifier.height(AppDimens.spaceXl))
    }
}

private enum class FinanceInvoiceAction { Reject, Clarify }

/** Finance review panel — approve (SE/GRN), reject, or request documents. */
@Composable
private fun FinanceReviewPanel(review: InvoiceReviewHandles) {
    val colors = MaterialTheme.appColors
    var open by remember { mutableStateOf<FinanceInvoiceAction?>(null) }

    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = AppStrings.FIN_INVOICE_PANEL_TITLE,
            color = colors.secondaryText,
            fontSize = AppDimens.fontSm,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(AppDimens.spaceMd))
        AtlasButton(
            text = AppStrings.FIN_INVOICE_APPROVE,
            onClick = review.onApprove,
            enabled = !review.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        AtlasButton(
            text = AppStrings.FIN_INVOICE_CLARIFY,
            onClick = { open = FinanceInvoiceAction.Clarify },
            variant = AtlasButtonVariant.Secondary,
            enabled = !review.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(AppDimens.spaceSm))
        AtlasButton(
            text = AppStrings.FIN_INVOICE_REJECT,
            onClick = { open = FinanceInvoiceAction.Reject },
            variant = AtlasButtonVariant.Destructive,
            enabled = !review.isActing,
            modifier = Modifier.fillMaxWidth(),
        )
        review.actionError?.let {
            Spacer(Modifier.height(AppDimens.spaceSm))
            Text(text = it, color = colors.error, fontSize = AppDimens.fontSm)
        }
    }

    open?.let { action ->
        val title = if (action == FinanceInvoiceAction.Reject) AppStrings.FIN_INVOICE_REJECT_TITLE else AppStrings.FIN_INVOICE_CLARIFY_TITLE
        val hint = if (action == FinanceInvoiceAction.Reject) AppStrings.FIN_INVOICE_REJECT_HINT else AppStrings.FIN_INVOICE_CLARIFY_HINT
        var text by remember { mutableStateOf("") }
        val canConfirm = !review.isActing && text.isNotBlank()

        AlertDialog(
            onDismissRequest = {
                open = null
                review.onDismissError()
            },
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
                TextButton(
                    onClick = {
                        when (action) {
                            FinanceInvoiceAction.Reject -> review.onReject(text)
                            FinanceInvoiceAction.Clarify -> review.onClarify(text)
                        }
                        open = null
                    },
                    enabled = canConfirm,
                ) {
                    Text(text = AppStrings.BTN_CONFIRM, color = if (canConfirm) colors.brandPrimary else colors.secondaryText)
                }
            },
            dismissButton = {
                TextButton(onClick = { open = null }) {
                    Text(text = AppStrings.BTN_CANCEL, color = colors.secondaryText)
                }
            },
        )
    }
}

@Composable
private fun LabeledCard(label: String, value: String) {
    val colors = MaterialTheme.appColors
    AtlasCard(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, color = colors.secondaryText, fontSize = AppDimens.fontSm, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(AppDimens.spaceXxs))
        Text(text = value, color = colors.primaryText, fontSize = AppDimens.fontLg)
    }
}

private fun attachmentsLabel(inv: InvoiceDetail): String {
    val all = inv.invoiceCopyUrls + inv.gstInvoiceUrls + inv.workProofUrls
    return if (all.isEmpty()) AppStrings.INVOICE_NONE
    else all.joinToString("\n") { it.substringBefore('?').substringAfterLast('/') }
}
