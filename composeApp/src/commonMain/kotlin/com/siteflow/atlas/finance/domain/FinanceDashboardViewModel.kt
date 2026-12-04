package com.siteflow.atlas.finance.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.finance.data.FinanceDashboardRepository
import com.siteflow.atlas.finance.domain.model.FinanceDashboard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FinanceDashboardState(
    val isLoading: Boolean = true,
    val dashboard: FinanceDashboard? = null,
    val error: String? = null,
)

/** Loads the FINANCE dashboard (`/dashboard`, role-aware). */
class FinanceDashboardViewModel(
    private val scope: CoroutineScope,
    private val repository: FinanceDashboardRepository,
) {

    private val _state = MutableStateFlow(FinanceDashboardState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.getDashboard()
                .onSuccess { d -> _state.update { it.copy(isLoading = false, dashboard = d) } }
                .onError { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
