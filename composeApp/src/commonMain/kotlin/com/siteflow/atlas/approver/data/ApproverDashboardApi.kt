package com.siteflow.atlas.approver.data

import com.siteflow.atlas.approver.data.dto.ApproverDashboardResponseDto
import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class ApproverDashboardApi(private val client: HttpClient) {

    /** `GET /api/v1/dashboard` — returns the L1/L2 approver payload for the signed-in role. */
    suspend fun getDashboard(): NetworkResult<ApproverDashboardResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.DASHBOARD) })
}
