package com.siteflow.atlas.login.domain


sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object Submit : LoginAction
}

data class LoginState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isValid: Boolean = false,
    val error: String? = null
)

sealed interface LoginEvent {
    data object NavigateHome : LoginEvent
}
