package com.siteflow.atlas.profile.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.profile.data.dto.AuthMeResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class ProfileApi(private val client: HttpClient) {

    suspend fun getProfile(): NetworkResult<AuthMeResponseDto, ApiError> =
        safeRequest<AuthMeResponseDto>(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.AUTH_ME) }
        )
}
