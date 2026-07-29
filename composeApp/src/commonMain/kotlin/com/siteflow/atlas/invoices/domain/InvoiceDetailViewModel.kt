package com.siteflow.atlas.invoices.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.invoices.data.InvoiceRepository
import com.siteflow.atlas.invoices.domain.model.InvoiceDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvoiceDetailState(
    val isLoading: Boolean = false,
    val detail: InvoiceDetail? = null,
    val error: String? = null,
    /** True while a Finance approve / reject / clarify request is in flight. */
    val isActing: Boolean = false,
    /** Non-null when the last review action failed; cleared on retry/dismiss. */
    val actionError: String? = null,
    /** Flips true once a review action succeeds — the screen pops back to the queue. */
    val actionCompleted: Boolean = false,
)

/** Loads a single invoice's read-only detail (`GET /invoices/{id}`). */
class InvoiceDetailViewModel(
    private val scope: CoroutineScope,
    private val repository: InvoiceRepository,
) {

    private val _state = MutableStateFlow(InvoiceDetailState())
    val state = _state.asStateFlow()

    private var id: String = ""
    private var started = false

    fun start(invoiceId: String) {
        if (started) return
        started = true
        id = invoiceId
        load()
    }

    fun load() {
        if (id.isBlank()) return
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getInvoice(id)
                .onSuccess { detail -> _state.update { it.copy(isLoading = false, detail = detail) } }
                .onError { error -> _state.update { it.copy(isLoading = false, error = error.message) } }
        }
    }

    /** Finance: approve the invoice (SE/GRN confirmed). */
    fun approve() = act { repository.approve(id) }

    /** Finance: reject the invoice. */
    fun reject(reason: String) = act { repository.reject(id, reason) }

    /** Finance: request additional documents. */
    fun askClarification(message: String) = act { repository.askClarification(id, message) }

    fun dismissActionError() = _state.update { it.copy(actionError = null) }

    private inline fun act(crossinline call: suspend () -> com.siteflow.atlas.core.data.networking.result.NetworkResult<Unit, com.siteflow.atlas.core.data.networking.error.ApiError>) {
        if (id.isBlank() || _state.value.isActing) return
        scope.launch {
            _state.update { it.copy(isActing = true, actionError = null) }
            call()
                .onSuccess { _state.update { it.copy(isActing = false, actionCompleted = true) } }
                .onError { error -> _state.update { it.copy(isActing = false, actionError = error.message) } }
        }
    }
}
