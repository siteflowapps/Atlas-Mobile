package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.prs.data.dto.PrListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class PrApi(private val client: HttpClient) {

    suspend fun getPrs(): NetworkResult<PrListResponseDto, ApiError> =
        safeRequest<PrListResponseDto>(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.PRS) }
        )
}
