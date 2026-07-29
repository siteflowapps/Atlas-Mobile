package com.siteflow.atlas.prs.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.prs.data.PrDetailRepository
import com.siteflow.atlas.prs.domain.model.PrDetail
import com.siteflow.atlas.prs.domain.model.ReleaseLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrDetailState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val detail: PrDetail? = null,
    val error: String? = null,
    /** True while an approve / send-back / reject request is in flight. */
    val isActing: Boolean = false,
    /** Non-null when the last approval action failed; cleared on retry/dismiss. */
    val actionError: String? = null,
    /** Flips to true once an approval action succeeds — the screen pops back to the queue. */
    val actionCompleted: Boolean = false,
)

/**
 * Loads a single PR's full detail. The PR [ref] is supplied once via [start]
 * (from the navigation argument), so the same VM serves both the My PRs and
 * PO Tracker detail entries.
 */
class PrDetailViewModel(
    private val scope: CoroutineScope,
    private val repository: PrDetailRepository,
) {

    private val _state = MutableStateFlow(PrDetailState())
    val state = _state.asStateFlow()

    private var ref: String = ""
    private var started = false

    fun start(prRef: String) {
        if (started) return
        started = true
        ref = prRef
        load()
    }

    fun refresh() {
        _state.update { it.copy(isRefreshing = true) }
        load()
    }

    fun load() {
        if (ref.isBlank()) return
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getPrDetail(ref)
                .onSuccess { detail ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, detail = detail) }
                }
                .onError { error ->
                    _state.update { it.copy(isLoading = false, isRefreshing = false, error = error.message) }
                }
        }
    }

    /** Brand Manager L1: approve the PR (routes it to L2). */
    fun approve(comment: String?) = act { repository.approve(ref, comment) }

    /** Brand Manager L1: reject the PR. */
    fun reject(reason: String) = act { repository.reject(ref, reason) }

    /** Brand Manager L1: send the PR back to the raiser for clarification. */
    fun sendBack(message: String) = act { repository.askClarification(ref, message) }

    /** PO Creation: record the SAP PO number (PO_PENDING → PO_ENTERED). */
    fun enterPoNumber(poNumber: String, validityEndDate: String? = null) =
        act { repository.enterPoNumber(ref, poNumber, validityEndDate) }

    /** Finance (L2) / Procurement (L4): confirm the PO release. */
    fun release(level: ReleaseLevel) = act { repository.confirmRelease(ref, level) }

    fun dismissActionError() = _state.update { it.copy(actionError = null) }

    private inline fun act(crossinline call: suspend () -> com.siteflow.atlas.core.data.networking.result.NetworkResult<Unit, com.siteflow.atlas.core.data.networking.error.ApiError>) {
        if (ref.isBlank() || _state.value.isActing) return
        scope.launch {
            _state.update { it.copy(isActing = true, actionError = null) }
            call()
                .onSuccess { _state.update { it.copy(isActing = false, actionCompleted = true) } }
                .onError { error -> _state.update { it.copy(isActing = false, actionError = error.message) } }
        }
    }
}
