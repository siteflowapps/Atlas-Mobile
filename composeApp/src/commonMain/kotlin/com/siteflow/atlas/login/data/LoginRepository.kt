package com.siteflow.atlas.login.data

import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.login.data.dto.LoginRequestDto
import com.siteflow.atlas.login.data.dto.UserRole

data class LoginResult(
    val accessToken: String,
    val role: UserRole,
)

class LoginRepository(
    private val api: LoginApi,
    private val tokenStorage: TokenStorage,
) {

    suspend fun login(email: String, password: String): NetworkResult<LoginResult, ApiError> {
        // Trim at the boundary so the real API never receives whitespace the
        // soft keyboard may have appended (the backend 401s on a stray space).
        val request = LoginRequestDto(email = email.trim(), password = password.trim())
        return when (val result = api.login(request)) {
            is NetworkResult.Error -> result

            is NetworkResult.Success -> {
                val dto = result.data

                // API returns 200 with success=false for auth errors
                if (!dto.success || dto.data == null) {
                    return NetworkResult.Error(
                        ApiError(
                            code   = -1,
                            message = dto.error ?: dto.errorCode ?: AppStrings.LOGIN_FAILED,
                        )
                    )
                }

                val data = dto.data
                tokenStorage.saveAccessToken(data.accessToken)
                tokenStorage.saveRefreshToken(data.refreshToken)
                tokenStorage.saveUserId(data.userId)
                tokenStorage.saveUserRole(data.role.name)

                NetworkResult.Success(
                    LoginResult(accessToken = data.accessToken, role = data.role)
                )
            }
        }
    }
}
