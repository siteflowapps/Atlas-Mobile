package com.siteflow.atlas.prs.domain

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.prs.data.PrRepository
import com.siteflow.atlas.prs.domain.model.PrSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrListState(
    val prs: List<PrSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val totalElements: Int = 0,
    val isLastPage: Boolean = true,
    val hasLoadedOnce: Boolean = false,
)

/**
 * Paginated, pull-to-refresh PR list. The active server-side `status=` filter is
 * supplied once via [start] (different per tab — see `PrStatus.MY_PRS_FILTER` /
 * `PrStatus.PO_TRACKER_FILTER`); the list then drives `/prs?queue=mine&status=…`
 * with 0-indexed paging. Pattern mirrors CDO-Mobile's outlet listing.
 */
class PrListViewModel(
    private val scope: CoroutineScope,
    private val repository: PrRepository,
) {

    companion object {
        private const val PAGE_SIZE = 10
        private const val LOAD_MORE_MIN_VISIBLE_MS = 300L
    }

    private val _state = MutableStateFlow(PrListState())
    val state = _state.asStateFlow()

    private var statusFilter: String? = null
    private var queue: String = AppConstants.QueryParam.QUEUE_MINE
    private var started = false

    /**
     * Called once on screen entry to set the tab's [status] filter and [queue]
     * (defaults to the signed-in user's own PRs) and load page 0.
     */
    fun start(status: String?, queue: String = AppConstants.QueryParam.QUEUE_MINE) {
        if (started) return
        started = true
        statusFilter = status
        this.queue = queue
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getPrs(queue = queue, status = statusFilter, page = 0, limit = PAGE_SIZE)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            prs = page.items,
                            isLoading = false,
                            isRefreshing = false,
                            hasLoadedOnce = true,
                            currentPage = page.page,
                            totalPages = page.totalPages,
                            totalElements = page.totalElements,
                            isLastPage = page.isLastPage,
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(isLoading = false, isRefreshing = false, error = error.message)
                    }
                }
        }
    }

    fun loadNextPage() {
        val current = _state.value
        if (current.isLastPage || current.isLoadingMore || current.isLoading) return

        scope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            repository.getPrs(queue = queue, status = statusFilter, page = current.currentPage + 1, limit = PAGE_SIZE)
                .onSuccess { page ->
                    delay(LOAD_MORE_MIN_VISIBLE_MS)
                    _state.update {
                        val merged = (it.prs + page.items).distinctBy { pr -> pr.id }
                        it.copy(
                            prs = merged,
                            isLoadingMore = false,
                            currentPage = page.page,
                            totalPages = page.totalPages,
                            totalElements = page.totalElements,
                            isLastPage = page.isLastPage,
                        )
                    }
                }
                .onError { error ->
                    _state.update { it.copy(isLoadingMore = false, error = error.message) }
                }
        }
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load()
    }
}
