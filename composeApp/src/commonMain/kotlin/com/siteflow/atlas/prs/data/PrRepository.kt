package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.data.dto.toDomain
import com.siteflow.atlas.prs.domain.model.PrPage

class PrRepository(private val api: PrApi) {

    suspend fun getPrs(
        queue: String = AppConstants.QueryParam.QUEUE_MINE,
        status: String? = null,
        page: Int = 0,
        limit: Int = AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<PrPage, ApiError> {
        return when (val result = api.getPrs(queue = queue, status = status, page = page, limit = limit)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }
    }
}
