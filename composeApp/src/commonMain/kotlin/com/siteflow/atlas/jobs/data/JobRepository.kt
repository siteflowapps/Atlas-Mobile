package com.siteflow.atlas.jobs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.jobs.data.dto.toDomain
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.jobs.domain.model.JobPage

class JobRepository(private val api: JobApi) {

    suspend fun getJobs(
        page: Int = 0,
        limit: Int = AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<JobPage, ApiError> {
        return when (val result = api.getJobs(page = page, limit = limit)) {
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

    suspend fun getJobDetail(ref: String): NetworkResult<JobDetail, ApiError> {
        return when (val result = api.getJob(ref)) {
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
