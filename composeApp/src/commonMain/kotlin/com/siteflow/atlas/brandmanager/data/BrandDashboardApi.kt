package com.siteflow.atlas.brandmanager.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.brandmanager.data.dto.BrandDashboardResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class BrandDashboardApi(private val client: HttpClient) {

    /** `GET /api/v1/dashboard` — returns the BRAND_MANAGER-specific payload for the signed-in BM. */
    suspend fun getDashboard(): NetworkResult<BrandDashboardResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.DASHBOARD) })
}
