package com.siteflow.atlas.dashboard.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.dashboard.data.dto.toDomain
import com.siteflow.atlas.dashboard.domain.model.DashboardSummary

/**
 * Fetches the ME home dashboard from `GET /api/v1/dashboard`.
 *
 * Same shape as [com.siteflow.atlas.login.data.LoginRepository]: unwraps the
 * `{ success, data, error }` envelope and surfaces an [ApiError] when the API
 * reports failure (`success == false` or a missing body).
 */
class DashboardRepository(
    private val api: DashboardApi,
) {

    suspend fun getDashboard(): NetworkResult<DashboardSummary, ApiError> {
        return when (val result = api.getDashboard()) {
            is NetworkResult.Error -> result

            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(
                            code = -1,
                            message = dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC,
                        )
                    )
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }
    }
}
