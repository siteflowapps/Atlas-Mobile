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

    /** ME: verify the vendor submission and convert the job to a PR. */
    suspend fun convertToPr(ref: String, finalAmount: Double, remarks: String?): NetworkResult<Unit, ApiError> =
        api.convertToPr(ref, finalAmount, remarks).unwrap()

    /** ME: reject the vendor's quote (SOFT sends back, HARD ends). */
    suspend fun rejectQuote(ref: String, mode: String, reason: String): NetworkResult<Unit, ApiError> =
        api.rejectQuote(ref, mode, reason).unwrap()

    /** ME: cancel the job. */
    suspend fun cancel(ref: String, reason: String?): NetworkResult<Unit, ApiError> =
        api.cancel(ref, reason).unwrap()

    private fun NetworkResult<com.siteflow.atlas.jobs.data.dto.JobActionResponseDto, ApiError>.unwrap(): NetworkResult<Unit, ApiError> =
        when (this) {
            is NetworkResult.Error -> this
            is NetworkResult.Success ->
                if (data.success) NetworkResult.Success(Unit)
                else NetworkResult.Error(ApiError(-1, data.error ?: data.errorCode ?: AppStrings.ERROR_GENERIC))
        }
}
