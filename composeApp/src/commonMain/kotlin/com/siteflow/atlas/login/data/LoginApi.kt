package com.siteflow.atlas.login.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.login.data.dto.LoginRequestDto
import com.siteflow.atlas.login.data.dto.LoginResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class LoginApi(private val client: HttpClient) {

    suspend fun login(request: LoginRequestDto): NetworkResult<LoginResponseDto, ApiError> {
        return safeRequest<LoginResponseDto>(
            block = {
                client.post(NetworkConfig.BASE_URL + AppConstants.Endpoints.LOGIN) {
                    contentType(ContentType.Application.Json)
                    setBody(request)
                }
            }
        )
    }
}
