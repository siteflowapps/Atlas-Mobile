package com.siteflow.atlas.jobs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.jobs.data.dto.JobDetailResponseDto
import com.siteflow.atlas.jobs.data.dto.JobListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class JobApi(private val client: HttpClient) {

    /** `GET /api/v1/jobs?page={page}&limit={limit}` — 0-indexed pages. */
    suspend fun getJobs(
        page: Int = 0,
        limit: Int = AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<JobListResponseDto, ApiError> =
        safeRequest(
            block = {
                client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.JOBS) {
                    parameter(AppConstants.QueryParam.PAGE, page)
                    parameter(AppConstants.QueryParam.LIMIT, limit)
                }
            }
        )

    /** `GET /api/v1/jobs/{ref}`. */
    suspend fun getJob(ref: String): NetworkResult<JobDetailResponseDto, ApiError> =
        safeRequest(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.JOBS + "/" + ref) }
        )
}
