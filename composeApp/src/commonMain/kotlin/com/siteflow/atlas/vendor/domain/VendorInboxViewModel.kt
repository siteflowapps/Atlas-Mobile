package com.siteflow.atlas.vendor.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.jobs.data.JobRepository
import com.siteflow.atlas.jobs.domain.model.JobStatus
import com.siteflow.atlas.jobs.domain.model.JobSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Status buckets shown as filter chips on the vendor inbox. Each maps to one or
 * more [JobStatus] keys — mirrors the web Vendor Inbox filters
 * (SENT_TO_VENDOR / VENDOR_SUBMITTED / CONVERTED / CANCELLED).
 */
enum class VendorInboxFilter(val statuses: Set<JobStatus>) {
    ALL(emptySet()),
    AWAITING(setOf(JobStatus.SENT_TO_VENDOR, JobStatus.AWAITING_VENDOR)),
    SUBMITTED(setOf(JobStatus.VENDOR_SUBMITTED)),
    CONVERTED(setOf(JobStatus.CONVERTED)),
    CANCELLED(setOf(JobStatus.CANCELLED, JobStatus.REJECTED));

    /** True if [status] belongs to this bucket ([ALL] matches everything). */
    fun matches(status: JobStatus): Boolean = this == ALL || status in statuses
}

data class VendorInboxState(
    val jobs: List<JobSummary> = emptyList(),
    val filter: VendorInboxFilter = VendorInboxFilter.ALL,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val totalElements: Int = 0,
    val isLastPage: Boolean = true,
    val hasLoadedOnce: Boolean = false,
) {
    /** Jobs visible under the active filter (client-side over loaded pages). */
    val visibleJobs: List<JobSummary>
        get() = jobs.filter { filter.matches(it.status) }

    /** Count of jobs still awaiting this vendor's quote — drives the summary pill. */
    val awaitingCount: Int
        get() = jobs.count { VendorInboxFilter.AWAITING.matches(it.status) }
}

/**
 * Vendor inbox — the jobs the signed-in vendor has been sent, backed by the same
 * `/api/v1/jobs` endpoint (the backend scopes the list to the authenticated
 * vendor). Paginated + pull-to-refresh, mirroring [com.siteflow.atlas.jobs.domain.JobListViewModel];
 * status filtering is applied client-side over the loaded pages, as on web.
 */
class VendorInboxViewModel(
    private val scope: CoroutineScope,
    private val repository: JobRepository,
) {

    companion object {
        private const val PAGE_SIZE = 10
        private const val LOAD_MORE_MIN_VISIBLE_MS = 300L
    }

    private val _state = MutableStateFlow(VendorInboxState())
    val state = _state.asStateFlow()

    private var started = false

    fun start() {
        if (started) return
        started = true
        load()
    }

    fun setFilter(filter: VendorInboxFilter) {
        _state.update { it.copy(filter = filter) }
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
