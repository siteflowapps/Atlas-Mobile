package com.siteflow.atlas.dashboard.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.dashboard.data.dto.DashboardResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

/**
 * Networking for the ME home dashboard. Mirrors
 * [com.siteflow.atlas.login.data.LoginApi]: builds the URL from
 * [NetworkConfig.BASE_URL] + endpoint and wraps the call in [safeRequest].
 *
 * The request is authenticated automatically — the shared [HttpClient] has the
 * `AuthInterceptor` plugin installed, which appends the bearer token.
 */
class DashboardApi(private val client: HttpClient) {

    suspend fun getDashboard(): NetworkResult<DashboardResponseDto, ApiError> {
        return safeRequest<DashboardResponseDto>(
            block = {
                client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.DASHBOARD)
            }
        )
    }
}
