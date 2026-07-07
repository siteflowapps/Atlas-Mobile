package com.siteflow.atlas.prs.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.prs.data.PrDetailRepository
import com.siteflow.atlas.prs.domain.model.PrDetail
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
}
