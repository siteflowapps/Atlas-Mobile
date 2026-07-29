package com.siteflow.atlas.profile.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.domain.AuthRepository
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.profile.data.ProfileRepository
import com.siteflow.atlas.profile.domain.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val isLoading: Boolean = true,
    val profile: UserProfile? = null,
    val error: String? = null,
)

class ProfileViewModel(
    private val scope: CoroutineScope,
    private val repository: ProfileRepository,
    private val authRepository: AuthRepository,
) {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repository.getProfile()
                    .onSuccess { profile -> _state.update { it.copy(isLoading = false, profile = profile) } }
                    .onError { error -> _state.update { it.copy(isLoading = false, error = error.message) } }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: AppStrings.ERROR_GENERIC) }
            }
        }
    }

    /** Clears the session; caller navigates back to login. */
    fun logout(onDone: () -> Unit) {
        scope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
