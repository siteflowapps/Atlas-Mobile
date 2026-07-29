package com.siteflow.atlas.approver.data

import com.siteflow.atlas.approver.data.dto.toDomain
import com.siteflow.atlas.approver.domain.model.ApproverDashboard
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings

class ApproverDashboardRepository(private val api: ApproverDashboardApi) {

    suspend fun getDashboard(): NetworkResult<ApproverDashboard, ApiError> =
        when (val result = api.getDashboard()) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC))
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }
}
