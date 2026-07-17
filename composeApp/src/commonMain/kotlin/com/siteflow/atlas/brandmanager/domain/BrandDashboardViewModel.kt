package com.siteflow.atlas.brandmanager.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.brandmanager.data.BrandDashboardRepository
import com.siteflow.atlas.brandmanager.domain.model.BrandDashboard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrandDashboardState(
    val isLoading: Boolean = true,
    val dashboard: BrandDashboard? = null,
    val error: String? = null,
)

/** Loads the Brand Manager dashboard (`/dashboard`, BM shape). */
class BrandDashboardViewModel(
    private val scope: CoroutineScope,
    private val repository: BrandDashboardRepository,
) {

    private val _state = MutableStateFlow(BrandDashboardState())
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
