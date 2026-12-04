package com.siteflow.atlas.vendor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.siteflow.atlas.core.domain.FileKind
import com.siteflow.atlas.core.domain.FilePicker
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.button.AtlasButton
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.vendor.domain.VendorInvoiceViewModel
import org.koin.compose.koinInject

/**
 * Vendor invoice + proof submission for a released (L4) PR. Uploads each file on
 * pick (`POST /files/upload`) and submits `POST /prs/{ref}/invoices`. Invoice copy
 * and work proof are required.
 */
@Composable
fun SubmitInvoiceScreen(
    prRef: String,
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VendorInvoiceViewModel = koinInject(),
    filePicker: FilePicker = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val colors = MaterialTheme.appColors

    LaunchedEffect(prRef) { viewModel.start(prRef) }
    LaunchedEffect(state.submitted) { if (state.submitted) onSubmitted() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground),
    ) {
        BackTopBar(title = AppStrings.INVOICE_TITLE, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AppDimens.spaceXl),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
        ) {
            AtlasTextField(
                value = state.invoiceNumber,
                onValueChange = viewModel::setInvoiceNumber,
                label = AppStrings.INVOICE_NUMBER_LABEL,
                placeholder = AppStrings.INVOICE_NUMBER_PLACEHOLDER,
                errorMessage = if (state.invoiceNumberError) AppStrings.INVOICE_NUMBER_ERROR else null,
                modifier = Modifier.fillMaxWidth(),
            )
            AtlasTextField(
                value = state.invoiceDate,
                onValueChange = viewModel::setInvoiceDate,
                label = AppStrings.INVOICE_DATE_LABEL,
                placeholder = AppStrings.INVOICE_DATE_PLACEHOLDER,
                errorMessage = if (state.invoiceDateError) AppStrings.INVOICE_DATE_ERROR else null,
                modifier = Modifier.fillMaxWidth(),
            )
            AtlasTextField(
                value = state.invoiceAmount,
                onValueChange = viewModel::setInvoiceAmount,
                label = AppStrings.INVOICE_AMOUNT_LABEL,
                placeholder = AppStrings.QUOTE_AMOUNT_PLACEHOLDER,
                leadingIcon = { Text(AppStrings.QUOTE_AMOUNT_PREFIX, color = colors.secondaryText, fontSize = AppDimens.fontXl) },
                errorMessage = if (state.amountError) AppStrings.INVOICE_AMOUNT_ERROR else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            AtlasTextField(
                value = state.percentComplete,
                onValueChange = viewModel::setPercentComplete,
                label = AppStrings.INVOICE_PERCENT_LABEL,
                placeholder = AppStrings.INVOICE_PERCENT_PLACEHOLDER,
                errorMessage = if (state.percentError) AppStrings.INVOICE_PERCENT_ERROR else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )
            AtlasTextField(
                value = state.workCompletionDate,
                onValueChange = viewModel::setWorkCompletionDate,
                label = AppStrings.INVOICE_WORK_DATE_LABEL,
                placeholder = AppStrings.INVOICE_DATE_PLACEHOLDER,
                errorMessage = if (state.workDateError) AppStrings.INVOICE_DATE_ERROR else null,
                modifier = Modifier.fillMaxWidth(),
            )
            AtlasTextField(
                value = state.workDescription,
                onValueChange = viewModel::setWorkDescription,
                label = AppStrings.INVOICE_WORK_DESC_LABEL,
                placeholder = AppStrings.INVOICE_WORK_DESC_PLACEHOLDER,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )

            MultiFileSection(
                label = AppStrings.INVOICE_COPY_LABEL,
                hint = AppStrings.INVOICE_COPY_HINT,
                slots = state.invoiceCopies,
                onAdd = { filePicker.pickFile(FileKind.PDF, onPicked = viewModel::addInvoiceCopy, onCancelled = {}) },
                onRemove = viewModel::removeInvoiceCopy,
            )
            MultiFileSection(
                label = AppStrings.INVOICE_PROOF_LABEL,
                hint = AppStrings.INVOICE_PROOF_HINT,
                slots = state.workProofs,
                onAdd = { filePicker.pickFile(FileKind.IMAGE_OR_ZIP, onPicked = viewModel::addWorkProof, onCancelled = {}) },
                onRemove = viewModel::removeWorkProof,
            )
            SingleFileSlot(
                label = AppStrings.INVOICE_PO_LABEL,
                hint = AppStrings.INVOICE_PO_HINT,
                slot = state.poCopy,
                onPick = { filePicker.pickFile(FileKind.PDF, onPicked = viewModel::pickPoCopy, onCancelled = {}) },
                onRemove = viewModel::removePoCopy,
            )
            MultiFileSection(
                label = AppStrings.INVOICE_GST_LABEL,
                hint = AppStrings.INVOICE_GST_HINT,
                slots = state.gstInvoices,
                onAdd = { filePicker.pickFile(FileKind.PDF, onPicked = viewModel::addGstInvoice, onCancelled = {}) },
                onRemove = viewModel::removeGstInvoice,
            )

            if (state.submitError != null) {
                Text(state.submitError!!, color = colors.error, fontSize = AppDimens.fontMd)
            }

            AtlasButton(
                text = AppStrings.INVOICE_CTA,
                onClick = viewModel::submit,
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
