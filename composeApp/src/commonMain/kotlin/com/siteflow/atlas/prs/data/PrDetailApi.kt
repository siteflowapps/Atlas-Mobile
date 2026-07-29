package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.prs.data.dto.ApprovalActionResponseDto
import com.siteflow.atlas.prs.data.dto.ApprovalCommentRequest
import com.siteflow.atlas.prs.data.dto.AskClarificationRequest
import com.siteflow.atlas.prs.data.dto.EnterPoNumberRequest
import com.siteflow.atlas.prs.data.dto.PrDetailResponseDto
import com.siteflow.atlas.prs.data.dto.PrInvoicesResponseDto
import com.siteflow.atlas.prs.data.dto.RejectPrRequest
import com.siteflow.atlas.prs.data.dto.ShortCloseResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

/**
 * Networking for the PR detail screen, keyed by the PR [ref] (e.g. "PR-2026-00008"):
 *  - `GET /prs/{ref}` / `/invoices` / `/short-close/summary` (detail + enrichment)
 *  - `POST /prs/{ref}/approve` / `/reject` / `/ask-clarification` (Brand Manager L1 actions)
 */
class PrDetailApi(private val client: HttpClient) {

    private fun base(ref: String) = NetworkConfig.BASE_URL + AppConstants.Endpoints.PRS + "/" + ref

    suspend fun getDetail(ref: String): NetworkResult<PrDetailResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref)) })

    suspend fun getInvoices(ref: String): NetworkResult<PrInvoicesResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref) + AppConstants.Endpoints.PR_INVOICES_SUFFIX) })

    suspend fun getShortClose(ref: String): NetworkResult<ShortCloseResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref) + AppConstants.Endpoints.PR_SHORT_CLOSE_SUFFIX) })

    /** `POST /prs/{ref}/approve` — approve the PR (routes it to L2). */
    suspend fun approve(ref: String, comment: String?): NetworkResult<ApprovalActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.PR_APPROVE_SUFFIX, ApprovalCommentRequest(comment = comment?.ifBlank { null }))

    /** `POST /prs/{ref}/reject` — reject the PR outright. */
    suspend fun reject(ref: String, reason: String): NetworkResult<ApprovalActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.PR_REJECT_SUFFIX, RejectPrRequest(reason = reason))

    /** `POST /prs/{ref}/ask-clarification` — send the PR back to the raiser for clarification. */
    suspend fun askClarification(ref: String, message: String): NetworkResult<ApprovalActionResponseDto, ApiError> =
        post(ref, AppConstants.Endpoints.PR_CLARIFY_SUFFIX, AskClarificationRequest(message = message))

    /** `POST /po/{ref}/po-number` — PO Creation records the SAP PO number (PO_PENDING → PO_ENTERED). */
    suspend fun enterPoNumber(
        ref: String,
        poNumber: String,
        validityEndDate: String?,
    ): NetworkResult<ApprovalActionResponseDto, ApiError> =
        postPo(
            ref,
            AppConstants.Endpoints.PO_NUMBER_SUFFIX,
            EnterPoNumberRequest(poNumber = poNumber, validityEndDate = validityEndDate?.ifBlank { null }),
        )

    /** `POST /po/{ref}/confirm-l2` — Finance confirms the L2 release (PO_ENTERED → L2_RELEASED). */
    suspend fun confirmL2(ref: String): NetworkResult<ApprovalActionResponseDto, ApiError> =
        postPoNoBody(ref, AppConstants.Endpoints.PO_CONFIRM_L2_SUFFIX)

    /** `POST /po/{ref}/confirm-l4` — Procurement confirms the final L4 release (L2_RELEASED → L4_RELEASED). */
    suspend fun confirmL4(ref: String): NetworkResult<ApprovalActionResponseDto, ApiError> =
        postPoNoBody(ref, AppConstants.Endpoints.PO_CONFIRM_L4_SUFFIX)

    private fun poBase(ref: String) = NetworkConfig.BASE_URL + AppConstants.Endpoints.PO + "/" + ref

    private suspend inline fun <reified T> post(
        ref: String,
        suffix: String,
        body: T,
    ): NetworkResult<ApprovalActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(base(ref) + suffix) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(body)
                }
            },
        )

    private suspend inline fun <reified T> postPo(
        ref: String,
        suffix: String,
        body: T,
    ): NetworkResult<ApprovalActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(poBase(ref) + suffix) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(body)
                }
            },
        )

    private suspend fun postPoNoBody(
        ref: String,
        suffix: String,
    ): NetworkResult<ApprovalActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(poBase(ref) + suffix) {
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                }
            },
        )
}
