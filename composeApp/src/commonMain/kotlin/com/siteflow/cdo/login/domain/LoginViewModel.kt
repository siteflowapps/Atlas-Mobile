package com.siteflow.cdo.login.domain

import com.siteflow.cdo.core.data.networking.result.onSuccess
import com.siteflow.cdo.core.data.networking.result.onError
import com.siteflow.cdo.core.domain.AuthRepository
import com.siteflow.cdo.core.data.networking.util.JwtUtils
import com.siteflow.cdo.login.data.LoginRepository
import com.siteflow.cdo.login.data.dto.UserRole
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
    private val authRepository: AuthRepository

) {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _events = MutableSharedFlow<LoginEvent>()
    val events = _events.asSharedFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> updateEmail(action.value)
            is LoginAction.PasswordChanged -> updatePassword(action.value)
            LoginAction.Submit -> submit()
        }
    }

    private fun updateEmail(value: String) {
        _state.update {
            it.copy(
                email = value,
                error = null
            ).recompute()
        }
    }

    private fun updatePassword(value: String) {
        _state.update {
            it.copy(
                password = value,
                error = null
            ).recompute()
        }
    }

    private fun submit() {
        scope.launch {

            _state.update { it.copy(isLoading = true, error = null) }
            val currentState = _state.value

            val result = repository.login(
                email = currentState.email,
                password = currentState.password
            )

            result
                .onSuccess { token ->

                    val role = JwtUtils.extractRole(token)

                    if (role != UserRole.VENDOR_FIELD_EMPLOYEE) {

                        authRepository.logout()

                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "This account is not allowed on mobile app"
                            )
                        }

                    } else {

                        // ✅ IMPORTANT: persist token BEFORE navigation
                        authRepository.saveAccessToken(token)

                        _state.update { it.copy(isLoading = false) }
                        _events.emit(LoginEvent.NavigateHome)
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                }
        }
    }

    private fun LoginState.recompute(): LoginState {
        val emailOk = email.contains("@") && email.contains(".")
        val passwordOk = password.length >= 1
        return copy(isValid = emailOk && passwordOk)
    }
}
