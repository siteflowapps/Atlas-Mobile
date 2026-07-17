package com.siteflow.atlas.brandmanager.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.brandmanager.data.dto.toDomain
import com.siteflow.atlas.brandmanager.domain.model.BrandDashboard

class BrandDashboardRepository(private val api: BrandDashboardApi) {

    suspend fun getDashboard(): NetworkResult<BrandDashboard, ApiError> =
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
