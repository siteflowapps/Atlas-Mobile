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
}
