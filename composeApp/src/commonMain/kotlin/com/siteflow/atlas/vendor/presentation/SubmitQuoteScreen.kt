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
import com.siteflow.atlas.core.presentation.design.AppDimens
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.core.presentation.components.textfield.AtlasTextField
import com.siteflow.atlas.vendor.domain.VendorQuoteViewModel
import org.koin.compose.koinInject

/**
 * Vendor quote submission form for a job. Uploads each file on pick
 * (`POST /files/upload`) and submits `POST /jobs/{ref}/quote`. Proforma invoice
 * is required; scope breakdown and site recce files are optional.
 */
@Composable
fun SubmitQuoteScreen(
    jobRef: String,
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VendorQuoteViewModel = koinInject(),
    filePicker: FilePicker = koinInject(),
) {
    val state by viewModel.state.collectAsState()
    val colors = MaterialTheme.appColors

    LaunchedEffect(jobRef) { viewModel.start(jobRef) }
    LaunchedEffect(state.submitted) { if (state.submitted) onSubmitted() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground),
    ) {
        BackTopBar(title = AppStrings.QUOTE_TITLE, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(AppDimens.spaceXl),
            verticalArrangement = Arrangement.spacedBy(AppDimens.spaceLg),
        ) {
            AtlasTextField(
                value = state.quotedAmount,
                onValueChange = viewModel::setAmount,
                label = AppStrings.QUOTE_AMOUNT_LABEL,
                placeholder = AppStrings.QUOTE_AMOUNT_PLACEHOLDER,
                leadingIcon = {
                    Text(AppStrings.QUOTE_AMOUNT_PREFIX, color = colors.secondaryText, fontSize = AppDimens.fontXl)
                },
                errorMessage = if (state.amountError) AppStrings.QUOTE_AMOUNT_ERROR else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            SingleFileSlot(
                label = AppStrings.QUOTE_PROFORMA_LABEL,
                hint = AppStrings.QUOTE_PROFORMA_HINT,
                slot = state.proforma,
                onPick = { filePicker.pickFile(FileKind.PDF, onPicked = viewModel::pickProforma, onCancelled = {}) },
                onRemove = viewModel::removeProforma,
            )

            SingleFileSlot(
                label = AppStrings.QUOTE_SCOPE_LABEL,
                hint = AppStrings.QUOTE_SCOPE_HINT,
                slot = state.scope,
                onPick = { filePicker.pickFile(FileKind.PDF, onPicked = viewModel::pickScope, onCancelled = {}) },
                onRemove = viewModel::removeScope,
            )

            MultiFileSection(
                label = AppStrings.QUOTE_RECCE_LABEL,
                hint = AppStrings.QUOTE_RECCE_HINT,
                slots = state.recce,
                onAdd = { filePicker.pickFile(FileKind.IMAGE_OR_ZIP, onPicked = viewModel::addRecce, onCancelled = {}) },
                onRemove = viewModel::removeRecce,
            )

            AtlasTextField(
                value = state.notes,
                onValueChange = viewModel::setNotes,
                label = AppStrings.QUOTE_NOTES_LABEL,
                placeholder = AppStrings.QUOTE_NOTES_PLACEHOLDER,
                errorMessage = if (state.notesError) AppStrings.QUOTE_NOTES_ERROR else null,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )

            if (state.submitError != null) {
                Text(state.submitError!!, color = colors.error, fontSize = AppDimens.fontMd)
            }

            AtlasButton(
                text = AppStrings.QUOTE_CTA,
                onClick = viewModel::submit,
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
