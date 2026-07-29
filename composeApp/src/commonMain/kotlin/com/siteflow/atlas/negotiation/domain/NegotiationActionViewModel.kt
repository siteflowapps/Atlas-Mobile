package com.siteflow.atlas.negotiation.domain

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.domain.PickedFile
import com.siteflow.atlas.files.data.FileUploadRepository
import com.siteflow.atlas.files.domain.model.UploadedFile
import com.siteflow.atlas.negotiation.data.NegotiationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** One supporting-document row on the negotiation approve form. */
data class NegotiationFile(
    val id: Int,
    val name: String,
    val isUploading: Boolean = false,
    val uploaded: UploadedFile? = null,
    val error: String? = null,
)

data class NegotiationActionState(
    val isActing: Boolean = false,
    val actionError: String? = null,
    /** Flips true once an approve / reject / clarify succeeds — the screen pops back. */
    val actionCompleted: Boolean = false,
    /** Optional supporting documents attached to the approve action. */
    val files: List<NegotiationFile> = emptyList(),
) {
    /** True while any attachment is still uploading — blocks Send to ME. */
    val isUploading: Boolean get() = files.any { it.isUploading }
}

/** Drives the procurement-negotiation decision actions (and document uploads) on a single job. */
class NegotiationActionViewModel(
    private val scope: CoroutineScope,
    private val repository: NegotiationRepository,
    private val uploadRepository: FileUploadRepository,
) {

    private companion object {
        const val MAX_FILE_BYTES = 10L * 1024 * 1024 // 10 MB, per the web form
    }

    private val _state = MutableStateFlow(NegotiationActionState())
    val state = _state.asStateFlow()

    private var ref: String = ""
    private var nextFileId = 0

    fun start(jobRef: String) {
        if (ref == jobRef) return
        ref = jobRef
        nextFileId = 0
        _state.value = NegotiationActionState()
    }

    /** Approve the negotiated quote (Send to ME) — includes any uploaded file IDs. */
    fun approve(negotiatedAmount: Double?, note: String) {
        val fileIds = _state.value.files.mapNotNull { it.uploaded?.fileId }
        act { repository.approve(ref, negotiatedAmount, note, fileIds) }
    }

    /** Reject the negotiation with a reason. */
    fun reject(reason: String) = act { repository.reject(ref, reason) }

    /** Ask the vendor to clarify / revise. */
    fun clarify(message: String) = act { repository.clarify(ref, message) }

    /** Attach a supporting document — uploads it immediately and tracks the row. */
    fun pickFile(file: PickedFile) {
        val id = nextFileId++
        if (file.sizeBytes > MAX_FILE_BYTES) {
            addFile(NegotiationFile(id = id, name = file.name, error = "File too large (max 10 MB)"))
            return
        }
        addFile(NegotiationFile(id = id, name = file.name, isUploading = true))
        scope.launch {
            uploadRepository.upload(file)
                .onSuccess { up -> updateFile(id) { it.copy(name = up.fileName, isUploading = false, uploaded = up) } }
                .onError { e -> updateFile(id) { it.copy(isUploading = false, error = e.message) } }
        }
    }

    fun removeFile(id: Int) = _state.update { s -> s.copy(files = s.files.filterNot { it.id == id }) }

    fun dismissActionError() = _state.update { it.copy(actionError = null) }

    private fun addFile(file: NegotiationFile) = _state.update { it.copy(files = it.files + file) }

    private fun updateFile(id: Int, transform: (NegotiationFile) -> NegotiationFile) =
        _state.update { s -> s.copy(files = s.files.map { if (it.id == id) transform(it) else it }) }

    private inline fun act(crossinline call: suspend () -> NetworkResult<Unit, ApiError>) {
        if (ref.isBlank() || _state.value.isActing) return
        scope.launch {
            _state.update { it.copy(isActing = true, actionError = null) }
            call()
                .onSuccess { _state.update { it.copy(isActing = false, actionCompleted = true) } }
                .onError { e -> _state.update { it.copy(isActing = false, actionError = e.message) } }
        }
    }
}
