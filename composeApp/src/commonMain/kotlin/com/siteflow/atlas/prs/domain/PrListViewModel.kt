package com.siteflow.atlas.prs.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.data.PrRepository
import com.siteflow.atlas.prs.domain.model.PrSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PrListState(
    val isLoading: Boolean = true,
    val prs: List<PrSummary>? = null,
    val error: String? = null,
)

class PrListViewModel(
    private val scope: CoroutineScope,
    private val repository: PrRepository,
) {

    private val _state = MutableStateFlow(PrListState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repository.getPrs()
                    .onSuccess { prs -> _state.update { it.copy(isLoading = false, prs = prs) } }
                    .onError { error -> _state.update { it.copy(isLoading = false, error = error.message) } }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: AppStrings.ERROR_GENERIC) }
            }
        }
    }
}
