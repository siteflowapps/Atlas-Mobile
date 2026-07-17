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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.card.AtlasCard
import com.siteflow.atlas.core.presentation.components.pill.StatusPill
import com.siteflow.atlas.core.presentation.components.state.LoadableBox
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.invoices.domain.InvoiceDetailViewModel
import com.siteflow.atlas.invoices.domain.model.InvoiceDetail
import org.koin.compose.koinInject

/** Read-only invoice tracking detail for the Brand Manager. */
@Composable
fun InvoiceDetailScreen(
    invoiceId: String,
    modifier: Modifier = Modifier,
    viewModel: InvoiceDetailViewModel = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val colors = MaterialTheme.appColors

    LaunchedEffect(invoiceId) { viewModel.start(invoiceId) }

    LoadableBox(
        isLoading = state.isLoading,
        error = state.error,
        hasContent = state.detail != null,
        onRetry = viewModel::load,
        modifier = modifier.fillMaxSize().background(colors.screenBackground),
    ) {
        state.detail?.let { Content(it) }
    }
}

@Composable
private fun Content(inv: InvoiceDetail) {
    val colors = MaterialTheme.appColors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AppDimens.spaceXl, vertical = AppDimens.spaceLg),
        verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
    ) {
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
