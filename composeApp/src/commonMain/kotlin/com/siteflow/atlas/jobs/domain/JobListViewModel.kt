package com.siteflow.atlas.jobs.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.jobs.data.JobRepository
import com.siteflow.atlas.jobs.domain.model.JobSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JobListState(
    val jobs: List<JobSummary> = emptyList(),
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
 * Paginated, pull-to-refresh Jobs list driving `/jobs?page&limit` (0-indexed).
 * Same pattern as [com.siteflow.atlas.prs.domain.PrListViewModel].
 */
class JobListViewModel(
    private val scope: CoroutineScope,
    private val repository: JobRepository,
) {

    companion object {
        private const val PAGE_SIZE = 10
        private const val LOAD_MORE_MIN_VISIBLE_MS = 300L
    }

    private val _state = MutableStateFlow(JobListState())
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
            repository.getJobs(page = 0, limit = PAGE_SIZE)
                .onSuccess { page ->
                    _state.update {
                        it.copy(
                            jobs = page.items,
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
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = error.message) }
                }
        }
    }

    fun loadNextPage() {
        val current = _state.value
        if (current.isLastPage || current.isLoadingMore || current.isLoading) return

        scope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            repository.getJobs(page = current.currentPage + 1, limit = PAGE_SIZE)
                .onSuccess { page ->
                    delay(LOAD_MORE_MIN_VISIBLE_MS)
                    _state.update {
                        val merged = (it.jobs + page.items).distinctBy { job -> job.id }
                        it.copy(
                            jobs = merged,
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
