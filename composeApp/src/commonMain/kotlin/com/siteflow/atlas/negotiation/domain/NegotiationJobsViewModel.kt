package com.siteflow.atlas.negotiation.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.negotiation.data.NegotiationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NegotiationJobsState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val jobs: List<JobDetail> = emptyList(),
    val error: String? = null,
    val hasLoadedOnce: Boolean = false,
)

/** Loads the procurement-negotiation job queue (`/negotiations` → `/jobs/{ref}`). */
class NegotiationJobsViewModel(
    private val scope: CoroutineScope,
    private val repository: NegotiationRepository,
) {

    private val _state = MutableStateFlow(NegotiationJobsState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = !it.hasLoadedOnce, error = null) }
            repository.getNegotiationJobs()
                .onSuccess { jobs ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, hasLoadedOnce = true, jobs = jobs) }
                }
                .onError { e ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = e.message) }
                }
        }
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load()
    }
}
