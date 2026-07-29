package com.siteflow.atlas.negotiation.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.negotiation.data.dto.NegotiationActionResponseDto
import com.siteflow.atlas.negotiation.data.dto.NegotiationApproveRequest
import com.siteflow.atlas.negotiation.data.dto.NegotiationClarifyRequest
import com.siteflow.atlas.negotiation.data.dto.NegotiationListResponseDto
import com.siteflow.atlas.negotiation.data.dto.NegotiationRejectRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class NegotiationApi(private val client: HttpClient) {

    /** `GET /api/v1/negotiations` — job refs in the negotiation queue for the signed-in role. */
    suspend fun getNegotiations(): NetworkResult<NegotiationListResponseDto, ApiError> =
        safeRequest(block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.NEGOTIATIONS) })

    private fun base(ref: String) = NetworkConfig.BASE_URL + AppConstants.Endpoints.NEGOTIATIONS + "/" + ref

    /** `POST /negotiations/{ref}/approve` — approve the negotiated quote (Send to ME). */
    suspend fun approve(
        ref: String,
        negotiatedAmount: Double?,
        negotiationNote: String?,
        fileIds: List<String>,
    ): NetworkResult<NegotiationActionResponseDto, ApiError> =
        post(
            ref,
            AppConstants.Endpoints.NEG_APPROVE_SUFFIX,
            NegotiationApproveRequest(negotiatedAmount = negotiatedAmount, negotiationNote = negotiationNote?.ifBlank { null }, fileIds = fileIds),
        )

    /** `POST /negotiations/{ref}/reject` — reject the negotiation. */
    suspend fun reject(ref: String, reason: String): NetworkResult<NegotiationActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.NEG_REJECT_SUFFIX, NegotiationRejectRequest(reason = reason))

    /** `POST /negotiations/{ref}/clarify` — ask the vendor to clarify / revise. */
    suspend fun clarify(ref: String, message: String): NetworkResult<NegotiationActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.NEG_CLARIFY_SUFFIX, NegotiationClarifyRequest(message = message))

    private suspend inline fun <reified T> post(
        ref: String,
        suffix: String,
        body: T,
    ): NetworkResult<NegotiationActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(base(ref) + suffix) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(body)
                }
            },
        )
}
