package com.siteflow.atlas.raisepr.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.raisepr.data.dto.CreateJobRequest
import com.siteflow.atlas.raisepr.data.dto.CreateJobResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class RaisePrApi(private val client: HttpClient) {

    /** `POST /api/v1/jobs` — creates the job and sends it to the vendor. */
    suspend fun createJob(request: CreateJobRequest): NetworkResult<CreateJobResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(NetworkConfig.BASE_URL + AppConstants.Endpoints.JOBS) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(request)
                }
            }
        )
}
