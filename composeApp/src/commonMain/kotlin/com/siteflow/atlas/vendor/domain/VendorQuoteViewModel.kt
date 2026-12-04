package com.siteflow.atlas.vendor.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.domain.PickedFile
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.files.data.FileUploadRepository
import com.siteflow.atlas.files.domain.model.UploadedFile
import com.siteflow.atlas.vendor.data.VendorQuoteRepository
import com.siteflow.atlas.vendor.data.dto.SubmitQuoteRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One file row on the quote form — tracks its upload lifecycle. */
data class QuoteFileSlot(
    val name: String,
    val sizeBytes: Long,
    val id: Int = 0,                    // local identity (used for recce list)
    val isUploading: Boolean = false,
    val uploaded: UploadedFile? = null,
    val error: String? = null,
) {
    val fileId: String? get() = uploaded?.fileId
}

data class VendorQuoteState(
    val quotedAmount: String = "",
    val notes: String = "",
    val proforma: QuoteFileSlot? = null,
    val scope: QuoteFileSlot? = null,
    val recce: List<QuoteFileSlot> = emptyList(),
    val amountTouched: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val submitted: Boolean = false,
) {
    val amountValue: Double?
        get() = quotedAmount.trim().toDoubleOrNull()

    val amountError: Boolean
        get() = amountTouched && (amountValue == null || amountValue!! <= 0.0)

    val notesError: Boolean
        get() = notes.length > MAX_NOTES

    private val anyUploading: Boolean
        get() = proforma?.isUploading == true || scope?.isUploading == true || recce.any { it.isUploading }

    /** True once required inputs are valid, all uploads finished, and not already sending. */
    val canSubmit: Boolean
        get() = (amountValue ?: 0.0) > 0.0 &&
            !notesError &&
            proforma?.fileId != null &&
            !anyUploading &&
            !isSubmitting

    companion object {
        const val MAX_NOTES = 500
    }
}

/**
 * Drives the vendor quote form. Files upload to `POST /files/upload` as soon as
 * they are picked (so the submit is a fast JSON `POST /jobs/{ref}/quote` with the
 * collected fileIds). Mirrors the real backend contract — proforma is required.
 */
class VendorQuoteViewModel(
    private val scope: CoroutineScope,
    private val uploadRepository: FileUploadRepository,
    private val quoteRepository: VendorQuoteRepository,
) {

    companion object {
        private const val MAX_FILE_BYTES = 10L * 1024 * 1024   // 10 MB
    }

    private val _state = MutableStateFlow(VendorQuoteState())
    val state = _state.asStateFlow()

    private var jobRef: String = ""
    private var recceSeq = 0

    fun start(ref: String) { jobRef = ref }

    fun setAmount(value: String) {
        // Keep it numeric — digits and a single decimal point.
        val cleaned = value.filter { it.isDigit() || it == '.' }
        _state.update { it.copy(quotedAmount = cleaned, amountTouched = true, submitError = null) }
    }

    fun setNotes(value: String) {
        _state.update { it.copy(notes = value, submitError = null) }
    }

    // ── Proforma (required) ───────────────────────────────
    fun pickProforma(file: PickedFile) = uploadSingle(file) { slot -> _state.update { it.copy(proforma = slot) } }
    fun removeProforma() { _state.update { it.copy(proforma = null) } }

    // ── Scope breakdown (optional) ────────────────────────
    fun pickScope(file: PickedFile) = uploadSingle(file) { slot -> _state.update { it.copy(scope = slot) } }
    fun removeScope() { _state.update { it.copy(scope = null) } }

    // ── Site recce files (optional, many) ─────────────────
    fun addRecce(file: PickedFile) {
        val id = ++recceSeq
        if (file.sizeBytes > MAX_FILE_BYTES) {
            addRecceSlot(QuoteFileSlot(id = id, name = file.name, sizeBytes = file.sizeBytes, error = AppStrings.QUOTE_FILE_TOO_LARGE))
            return
        }
        addRecceSlot(QuoteFileSlot(id = id, name = file.name, sizeBytes = file.sizeBytes, isUploading = true))
        scope.launch {
            uploadRepository.upload(file)
                .onSuccess { up -> updateRecce(id) { it.copy(name = up.fileName, sizeBytes = up.sizeBytes, isUploading = false, uploaded = up) } }
                .onError { e -> updateRecce(id) { it.copy(isUploading = false, error = e.message) } }
        }
    }
    fun removeRecce(id: Int) { _state.update { it.copy(recce = it.recce.filterNot { s -> s.id == id }) } }

    private fun addRecceSlot(slot: QuoteFileSlot) = _state.update { it.copy(recce = it.recce + slot) }
    private fun updateRecce(id: Int, transform: (QuoteFileSlot) -> QuoteFileSlot) =
        _state.update { it.copy(recce = it.recce.map { s -> if (s.id == id) transform(s) else s }) }

    /** Uploads a single-slot file (proforma/scope) and routes the resulting slot via [assign]. */
    private fun uploadSingle(file: PickedFile, assign: (QuoteFileSlot) -> Unit) {
        if (file.sizeBytes > MAX_FILE_BYTES) {
            assign(QuoteFileSlot(name = file.name, sizeBytes = file.sizeBytes, error = AppStrings.QUOTE_FILE_TOO_LARGE))
            return
        }
        assign(QuoteFileSlot(name = file.name, sizeBytes = file.sizeBytes, isUploading = true))
        scope.launch {
            uploadRepository.upload(file)
                .onSuccess { up -> assign(QuoteFileSlot(name = up.fileName, sizeBytes = up.sizeBytes, uploaded = up)) }
                .onError { e -> assign(QuoteFileSlot(name = file.name, sizeBytes = file.sizeBytes, error = e.message)) }
        }
    }

    fun submit() {
        val current = _state.value
        val amount = current.amountValue ?: return
        val proformaId = current.proforma?.fileId ?: return
        if (!current.canSubmit) return

        _state.update { it.copy(isSubmitting = true, submitError = null) }
        scope.launch {
            val request = SubmitQuoteRequest(
                quotedAmount = amount,
                proformaInvoiceFileId = proformaId,
                scopeBreakdownFileId = current.scope?.fileId,
                siteRecceFileIds = current.recce.mapNotNull { it.fileId },
                notes = current.notes.trim().ifBlank { null },
            )
            quoteRepository.submitQuote(jobRef, request)
                .onSuccess { _state.update { it.copy(isSubmitting = false, submitted = true) } }
                .onError { e -> _state.update { it.copy(isSubmitting = false, submitError = e.message ?: AppStrings.QUOTE_SUBMIT_ERROR) } }
        }
    }
}
