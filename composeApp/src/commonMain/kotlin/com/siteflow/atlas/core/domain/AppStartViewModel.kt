package com.siteflow.atlas.core.domain


import com.siteflow.atlas.core.navigation.AppDestination
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class AppStartViewModel(
    private val scope: CoroutineScope,
    private val authRepository: AuthRepository
) {

    private val _startDestination =
        MutableStateFlow<String?>(null)
    val startDestination = _startDestination.asStateFlow()

    fun resolveStartDestination() {
        scope.launch {
            _startDestination.value =
                if (authRepository.isLoggedIn()) {
                    AppDestination.Recce.route
                } else {
                    AppDestination.Login.route
                }
        }
    }
}
