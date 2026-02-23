package com.siteflow.cdo.login.data

import com.siteflow.cdo.core.data.networking.error.ApiError
import com.siteflow.cdo.core.data.networking.request.safeRequest
import com.siteflow.cdo.core.data.networking.result.NetworkResult
import com.siteflow.cdo.login.data.dto.LoginRequestDto
import com.siteflow.cdo.login.data.dto.LoginResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class LoginApi(
    private val client: HttpClient
) {

    suspend fun login(
        request: LoginRequestDto
    ): NetworkResult<LoginResponseDto, ApiError> {

        return safeRequest<LoginResponseDto>(
            block = {
                client.post("http://65.2.82.192:8080/auth/login") {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
            }
        )
    }
}

