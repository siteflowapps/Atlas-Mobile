package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.data.dto.toDomain
import com.siteflow.atlas.prs.domain.model.PrSummary

class PrRepository(private val api: PrApi) {

    suspend fun getPrs(): NetworkResult<List<PrSummary>, ApiError> {
        return when (val result = api.getPrs()) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data.content.map { it.toDomain() })
                }
            }
        }
    }
}
