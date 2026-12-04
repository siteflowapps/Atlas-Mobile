package com.siteflow.atlas.budget.domain

import com.siteflow.atlas.budget.data.BudgetRepository
import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.presentation.AppStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BudgetState(
    val isLoading: Boolean = true,
    val wallet: BudgetWallet? = null,
    val error: String? = null,
)

class BudgetViewModel(
    private val scope: CoroutineScope,
    private val repository: BudgetRepository,
) {

    private val _state = MutableStateFlow(BudgetState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repository.getWallet()
                    .onSuccess { wallet -> _state.update { it.copy(isLoading = false, wallet = wallet) } }
                    .onError { error -> _state.update { it.copy(isLoading = false, error = error.message) } }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: AppStrings.ERROR_GENERIC) }
            }
        }
    }
}
