package com.siteflow.cdo.login.data

import com.siteflow.cdo.core.data.networking.error.ApiError
import com.siteflow.cdo.core.data.networking.result.NetworkResult
import com.siteflow.cdo.core.data.networking.result.map
import com.siteflow.cdo.login.data.dto.LoginRequestDto

class LoginRepository(
    private val api: LoginApi
) {

    suspend fun login(
        email: String,
        password: String
    ): NetworkResult<String, ApiError> {

        return api.login(
            LoginRequestDto(
                email = email,
                password = password
            )
        ).map { response ->

            // success = true but token missing is a backend contract violation
            response.data?.token
                ?: throw IllegalStateException(
                    "Login succeeded but token is missing"
                )
        }
    }
}
