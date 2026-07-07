package com.siteflow.atlas.jobs.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.jobs.data.JobRepository
import com.siteflow.atlas.jobs.domain.model.JobDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JobDetailState(
    val isLoading: Boolean = false,
    val detail: JobDetail? = null,
    val error: String? = null,
)

/** Loads a single job's full detail. [ref] is supplied once via [start]. */
class JobDetailViewModel(
    private val scope: CoroutineScope,
    private val repository: JobRepository,
) {

    private val _state = MutableStateFlow(JobDetailState())
    val state = _state.asStateFlow()

    private var ref: String = ""
    private var started = false

    fun start(jobRef: String) {
        if (started) return
        started = true
        ref = jobRef
        load()
    }

    fun load() {
        if (ref.isBlank()) return
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getJobDetail(ref)
                .onSuccess { detail -> _state.update { it.copy(isLoading = false, detail = detail) } }
                .onError { error -> _state.update { it.copy(isLoading = false, error = error.message) } }
        }
    }
}
