package com.siteflow.atlas.login.domain

import com.siteflow.atlas.core.data.networking.result.onError
import com.siteflow.atlas.core.data.networking.result.onSuccess
import com.siteflow.atlas.core.domain.AuthRepository
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.login.data.LoginRepository
import com.siteflow.atlas.login.data.dto.UserRole
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val scope: CoroutineScope,
    private val repository: LoginRepository,
    private val authRepository: AuthRepository,
) {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events = _events.asSharedFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged    -> updateEmail(action.value)
            is LoginAction.PasswordChanged -> updatePassword(action.value)
            LoginAction.Submit             -> submit()
        }
    }

    private fun updateEmail(value: String) {
        // Trim so a stray leading/trailing space (common from soft-keyboard
        // autocomplete/paste) doesn't fail email validation or the login call.
        _state.update { it.copy(email = value.trim(), error = null).recompute() }
    }

    private fun updatePassword(value: String) {
        // Trim leading/trailing whitespace (soft keyboards often append a space),
        // which the backend would otherwise reject as invalid credentials.
        _state.update { it.copy(password = value.trim(), error = null).recompute() }
    }

    private fun submit() {
        if (_state.value.isLoading) return  // guard — ignore if already in flight
        scope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.login(
                    email    = _state.value.email,
                    password = _state.value.password,
                )
                    .onSuccess { result ->
                        if (result.role == UserRole.UNKNOWN) {
                            authRepository.logout()
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    error = AppStrings.LOGIN_ROLE_NOT_PERMITTED,
                                )
                            }
                        } else {
                            authRepository.saveAccessToken(result.accessToken)
                            _state.update { it.copy(isLoading = false) }
                            _events.emit(LoginEvent.NavigateHome)
                        }
                    }
                    .onError { error ->
                        _state.update { it.copy(isLoading = false, error = error.message) }
                    }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: AppStrings.ERROR_GENERIC) }
            }
        }
    }

    private fun LoginState.recompute(): LoginState {
        val emailOk    = email.contains("@") && email.contains(".")
        val passwordOk = password.isNotEmpty()
        return copy(isValid = emailOk && passwordOk)
    }
}
