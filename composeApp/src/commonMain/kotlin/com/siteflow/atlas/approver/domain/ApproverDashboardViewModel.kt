package com.siteflow.atlas.approver.domain

import com.siteflow.atlas.approver.data.ApproverDashboardRepository
import com.siteflow.atlas.approver.domain.model.ApproverDashboard
import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ApproverDashboardState(
    val isLoading: Boolean = true,
    val dashboard: ApproverDashboard? = null,
    val error: String? = null,
)

/** Loads the L1/L2 approver dashboard (`/dashboard`, role-aware). */
class ApproverDashboardViewModel(
    private val scope: CoroutineScope,
    private val repository: ApproverDashboardRepository,
) {

    private val _state = MutableStateFlow(ApproverDashboardState())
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
