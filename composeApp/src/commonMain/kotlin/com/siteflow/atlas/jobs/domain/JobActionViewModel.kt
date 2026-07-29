package com.siteflow.atlas.jobs.domain

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.jobs.data.JobRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JobActionState(
    val isActing: Boolean = false,
    val actionError: String? = null,
    /** Flips true once a convert / reject / cancel succeeds — the screen pops back. */
    val actionCompleted: Boolean = false,
)

/** Drives the ME job actions (convert to PR / reject quote / cancel) on a single job. */
class JobActionViewModel(
    private val scope: CoroutineScope,
    private val repository: JobRepository,
) {

    private val _state = MutableStateFlow(JobActionState())
    val state = _state.asStateFlow()

    private var ref: String = ""

    fun start(jobRef: String) {
        if (ref == jobRef) return
        ref = jobRef
        _state.value = JobActionState()
    }

    /** Verify & convert to PR — final amount + optional remarks. */
    fun convertToPr(finalAmount: Double, remarks: String?) = act { repository.convertToPr(ref, finalAmount, remarks) }

    /** Reject the vendor's quote — [mode] is "SOFT" or "HARD". */
    fun rejectQuote(mode: String, reason: String) = act { repository.rejectQuote(ref, mode, reason) }

    /** Cancel the job. */
    fun cancel(reason: String?) = act { repository.cancel(ref, reason) }

    fun dismissActionError() = _state.update { it.copy(actionError = null) }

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
