package com.siteflow.atlas.vendor.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.jobs.data.dto.JobDetailResponseDto
import com.siteflow.atlas.vendor.data.dto.SubmitQuoteRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class VendorQuoteApi(private val client: HttpClient) {

    /** `POST /jobs/{ref}/quote` — vendor submits a quote; returns the updated job. */
    suspend fun submitQuote(
        jobRef: String,
        request: SubmitQuoteRequest,
    ): NetworkResult<JobDetailResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(
                    NetworkConfig.BASE_URL + AppConstants.Endpoints.JOBS +
                        "/" + jobRef + AppConstants.Endpoints.JOB_QUOTE_SUFFIX
                ) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(request)
                }
            },
        )
}
