package com.siteflow.atlas.jobs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.jobs.data.dto.CancelJobRequest
import com.siteflow.atlas.jobs.data.dto.ConvertToPrRequest
import com.siteflow.atlas.jobs.data.dto.JobActionResponseDto
import com.siteflow.atlas.jobs.data.dto.JobDetailResponseDto
import com.siteflow.atlas.jobs.data.dto.JobListResponseDto
import com.siteflow.atlas.jobs.data.dto.RejectQuoteRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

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

    /** `POST /jobs/{ref}/convert-to-pr` — ME verifies the vendor submission and creates the PR. */
    suspend fun convertToPr(ref: String, finalAmount: Double, remarks: String?): NetworkResult<JobActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.JOB_CONVERT_SUFFIX, ConvertToPrRequest(finalAmount = finalAmount, remarks = remarks?.ifBlank { null }))

    /** `POST /jobs/{ref}/reject-quote` — ME rejects the vendor's quote (SOFT sends back, HARD ends). */
    suspend fun rejectQuote(ref: String, mode: String, reason: String): NetworkResult<JobActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.JOB_REJECT_QUOTE_SUFFIX, RejectQuoteRequest(mode = mode, reason = reason))

    /** `POST /jobs/{ref}/cancel` — ME cancels the job. */
    suspend fun cancel(ref: String, reason: String?): NetworkResult<JobActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.JOB_CANCEL_SUFFIX, CancelJobRequest(reason = reason?.ifBlank { null }))

    private suspend inline fun <reified T> post(
        ref: String,
        suffix: String,
        body: T,
    ): NetworkResult<JobActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(NetworkConfig.BASE_URL + AppConstants.Endpoints.JOBS + "/" + ref + suffix) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(body)
                }
            },
        )
}
