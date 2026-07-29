package com.siteflow.atlas.invoices.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.invoices.data.InvoiceRepository
import com.siteflow.atlas.invoices.domain.model.InvoiceListItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InvoiceListState(
    val items: List<InvoiceListItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 0,
    val totalElements: Int = 0,
    val isLastPage: Boolean = true,
    val hasLoadedOnce: Boolean = false,
)

/** Paginated, pull-to-refresh invoice tracking list. Mirrors `PrListViewModel`. */
class InvoiceListViewModel(
    private val scope: CoroutineScope,
    private val repository: InvoiceRepository,
) {

    companion object {
        private const val PAGE_SIZE = 10
        private const val LOAD_MORE_MIN_VISIBLE_MS = 300L
    }

    private val _state = MutableStateFlow(InvoiceListState())
    val state = _state.asStateFlow()

    private var started = false

    fun start() {
        if (started) return
        started = true
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getInvoices(page = 0, limit = PAGE_SIZE)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            items = page.items,
                            isLoading = false,
                            isRefreshing = false,
                            hasLoadedOnce = true,
                            currentPage = page.page,
                            totalElements = page.totalElements,
                            isLastPage = page.isLastPage,
                        )
                    }
                }
                .onError { error ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = error.message) }
                }
        }
    }

    fun loadNextPage() {
        val current = _state.value
        if (current.isLastPage || current.isLoadingMore || current.isLoading) return

        scope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            repository.getInvoices(page = current.currentPage + 1, limit = PAGE_SIZE)
                .onSuccess { page ->
                    delay(LOAD_MORE_MIN_VISIBLE_MS)
                    _state.update {
                        val merged = (it.items + page.items).distinctBy { inv -> inv.id }
                        it.copy(
                            items = merged,
                            isLoadingMore = false,
                            currentPage = page.page,
                            totalElements = page.totalElements,
                            isLastPage = page.isLastPage,
                        )
                    }
                }
                .onError { error -> _state.update { it.copy(isLoadingMore = false, error = error.message) } }
        }
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load()
    }
}
