package com.siteflow.atlas.vendor.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.domain.PickedFile
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.files.data.FileUploadRepository
import com.siteflow.atlas.vendor.data.VendorInvoiceRepository
import com.siteflow.atlas.vendor.data.dto.SubmitInvoiceRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VendorInvoiceState(
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val invoiceAmount: String = "",
    val percentComplete: String = "",
    val workCompletionDate: String = "",
    val workDescription: String = "",
    val poCopy: QuoteFileSlot? = null,
    val invoiceCopies: List<QuoteFileSlot> = emptyList(),
    val gstInvoices: List<QuoteFileSlot> = emptyList(),
    val workProofs: List<QuoteFileSlot> = emptyList(),
    val touched: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitError: String? = null,
    val submitted: Boolean = false,
) {
    val amountValue: Double? get() = invoiceAmount.trim().toDoubleOrNull()
    val percentValue: Int? get() = percentComplete.trim().toIntOrNull()

    val invoiceNumberError: Boolean get() = touched && invoiceNumber.isBlank()
    val invoiceDateError: Boolean get() = touched && !DATE_REGEX.matches(invoiceDate.trim())
    val workDateError: Boolean get() = touched && workCompletionDate.isNotBlank() && !DATE_REGEX.matches(workCompletionDate.trim())
    val amountError: Boolean get() = touched && (amountValue == null || amountValue!! <= 0.0)
    val percentError: Boolean get() = touched && (percentValue == null || percentValue!! !in 0..100)

    private val anyUploading: Boolean
        get() = poCopy?.isUploading == true ||
            (invoiceCopies + gstInvoices + workProofs).any { it.isUploading }

    val invoiceCopyIds: List<String> get() = invoiceCopies.mapNotNull { it.fileId }
    val workProofIds: List<String> get() = workProofs.mapNotNull { it.fileId }

    val canSubmit: Boolean
        get() = invoiceNumber.isNotBlank() &&
            DATE_REGEX.matches(invoiceDate.trim()) &&
            (workCompletionDate.isBlank() || DATE_REGEX.matches(workCompletionDate.trim())) &&
            (amountValue ?: 0.0) > 0.0 &&
            (percentValue ?: -1) in 0..100 &&
            invoiceCopyIds.isNotEmpty() &&
            workProofIds.isNotEmpty() &&
            !anyUploading &&
            !isSubmitting

    companion object {
        val DATE_REGEX = Regex("""\d{4}-\d{2}-\d{2}""")
    }
}

/**
 * Drives the vendor invoice/proof submission for a released PR. Files upload to
 * `POST /files/upload` on pick; submit is `POST /prs/{ref}/invoices` with the
 * collected fileIds. Invoice copies and work proof files are required.
 */
class VendorInvoiceViewModel(
    private val scope: CoroutineScope,
    private val uploadRepository: FileUploadRepository,
    private val invoiceRepository: VendorInvoiceRepository,
) {

    companion object {
        private const val MAX_FILE_BYTES = 10L * 1024 * 1024   // 10 MB
    }

    private val _state = MutableStateFlow(VendorInvoiceState())
    val state = _state.asStateFlow()

    private var prRef: String = ""
    private var fileSeq = 0

    fun start(ref: String) { prRef = ref }

    fun setInvoiceNumber(v: String) = _state.update { it.copy(invoiceNumber = v, submitError = null) }
    fun setInvoiceDate(v: String) = _state.update { it.copy(invoiceDate = v, submitError = null) }
    fun setInvoiceAmount(v: String) = _state.update { it.copy(invoiceAmount = v.filter { c -> c.isDigit() || c == '.' }, submitError = null) }
    fun setPercentComplete(v: String) = _state.update { it.copy(percentComplete = v.filter { c -> c.isDigit() }, submitError = null) }
    fun setWorkCompletionDate(v: String) = _state.update { it.copy(workCompletionDate = v, submitError = null) }
    fun setWorkDescription(v: String) = _state.update { it.copy(workDescription = v, submitError = null) }

    // ── PO copy (single, optional) ────────────────────────
    fun pickPoCopy(file: PickedFile) = uploadSingle(file) { slot -> _state.update { it.copy(poCopy = slot) } }
    fun removePoCopy() { _state.update { it.copy(poCopy = null) } }

    // ── Invoice copies (many, required) ───────────────────
    fun addInvoiceCopy(file: PickedFile) = uploadToList(file, get = { it.invoiceCopies }, set = { s, list -> s.copy(invoiceCopies = list) })
    fun removeInvoiceCopy(id: Int) = _state.update { it.copy(invoiceCopies = it.invoiceCopies.filterNot { s -> s.id == id }) }

    // ── GST invoices (many, optional) ─────────────────────
    fun addGstInvoice(file: PickedFile) = uploadToList(file, get = { it.gstInvoices }, set = { s, list -> s.copy(gstInvoices = list) })
    fun removeGstInvoice(id: Int) = _state.update { it.copy(gstInvoices = it.gstInvoices.filterNot { s -> s.id == id }) }

    // ── Work proof (many, required) ───────────────────────
    fun addWorkProof(file: PickedFile) = uploadToList(file, get = { it.workProofs }, set = { s, list -> s.copy(workProofs = list) })
    fun removeWorkProof(id: Int) = _state.update { it.copy(workProofs = it.workProofs.filterNot { s -> s.id == id }) }

    /** Uploads a single-slot file (PO copy) and routes the resulting slot via [assign]. */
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

    /** Adds [file] to a list slot (identified by [get]/[set]) and uploads it. */
    private fun uploadToList(
        file: PickedFile,
        get: (VendorInvoiceState) -> List<QuoteFileSlot>,
        set: (VendorInvoiceState, List<QuoteFileSlot>) -> VendorInvoiceState,
    ) {
        val id = ++fileSeq
        if (file.sizeBytes > MAX_FILE_BYTES) {
            _state.update { set(it, get(it) + QuoteFileSlot(id = id, name = file.name, sizeBytes = file.sizeBytes, error = AppStrings.QUOTE_FILE_TOO_LARGE)) }
            return
        }
        _state.update { set(it, get(it) + QuoteFileSlot(id = id, name = file.name, sizeBytes = file.sizeBytes, isUploading = true)) }
        scope.launch {
            uploadRepository.upload(file)
                .onSuccess { up -> replaceInList(id, get, set) { it.copy(name = up.fileName, sizeBytes = up.sizeBytes, isUploading = false, uploaded = up) } }
                .onError { e -> replaceInList(id, get, set) { it.copy(isUploading = false, error = e.message) } }
        }
    }

    private fun replaceInList(
        id: Int,
        get: (VendorInvoiceState) -> List<QuoteFileSlot>,
        set: (VendorInvoiceState, List<QuoteFileSlot>) -> VendorInvoiceState,
        transform: (QuoteFileSlot) -> QuoteFileSlot,
    ) = _state.update { set(it, get(it).map { s -> if (s.id == id) transform(s) else s }) }

    fun submit() {
        _state.update { it.copy(touched = true) }
        val current = _state.value
        if (!current.canSubmit) return

        _state.update { it.copy(isSubmitting = true, submitError = null) }
        scope.launch {
            val request = SubmitInvoiceRequest(
                invoiceNumber = current.invoiceNumber.trim(),
                invoiceDate = current.invoiceDate.trim(),
                invoiceAmount = current.amountValue ?: 0.0,
                percentComplete = current.percentValue ?: 0,
                invoiceCopyFileIds = current.invoiceCopyIds,
                workProofFileIds = current.workProofIds,
                workCompletionDate = current.workCompletionDate.trim().ifBlank { null },
                workDescription = current.workDescription.trim().ifBlank { null },
                poCopyFileId = current.poCopy?.fileId,
                gstInvoiceFileIds = current.gstInvoices.mapNotNull { it.fileId },
            )
            invoiceRepository.submitInvoice(prRef, request)
                .onSuccess { _state.update { it.copy(isSubmitting = false, submitted = true) } }
                .onError { e -> _state.update { it.copy(isSubmitting = false, submitError = e.message ?: AppStrings.INVOICE_SUBMIT_ERROR) } }
        }
    }
}
