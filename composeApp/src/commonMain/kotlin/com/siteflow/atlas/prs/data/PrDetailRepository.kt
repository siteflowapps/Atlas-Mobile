package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.prs.data.dto.ApprovalActionResponseDto
import com.siteflow.atlas.prs.data.dto.toDomain
import com.siteflow.atlas.prs.domain.model.PrDetail
import com.siteflow.atlas.prs.domain.model.ReleaseLevel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Aggregates the PR detail screen: `/prs/{ref}` drives the result (loading/error),
 * while `/invoices` and `/short-close/summary` are best-effort enrichment fetched
 * in parallel — a failure there leaves an empty list / null rather than failing
 * the whole screen.
 */
class PrDetailRepository(private val api: PrDetailApi) {

    suspend fun getPrDetail(ref: String): NetworkResult<PrDetail, ApiError> = coroutineScope {
        val detailDeferred = async { api.getDetail(ref) }
        val invoicesDeferred = async { api.getInvoices(ref) }
        val shortCloseDeferred = async { api.getShortClose(ref) }

        when (val detail = detailDeferred.await()) {
            is NetworkResult.Error -> detail
            is NetworkResult.Success -> {
                val dto = detail.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    val invoices = (invoicesDeferred.await() as? NetworkResult.Success)
                        ?.data?.data.orEmpty().map { it.toDomain() }
                    val shortClose = (shortCloseDeferred.await() as? NetworkResult.Success)
                        ?.data?.data?.toDomain()
                    NetworkResult.Success(dto.data.toDomain(invoices, shortClose))
                }
            }
        }
    }

    /** Brand Manager L1 approve — routes the PR to L2. */
    suspend fun approve(ref: String, comment: String?): NetworkResult<Unit, ApiError> =
        api.approve(ref, comment).unwrap()

    /** Brand Manager L1 reject — kills the PR. */
    suspend fun reject(ref: String, reason: String): NetworkResult<Unit, ApiError> =
        api.reject(ref, reason).unwrap()

    /** Brand Manager L1 send-back — returns the PR to the raiser for clarification. */
    suspend fun askClarification(ref: String, message: String): NetworkResult<Unit, ApiError> =
        api.askClarification(ref, message).unwrap()

    /** PO Creation — record the SAP PO number (PO_PENDING → PO_ENTERED). */
    suspend fun enterPoNumber(ref: String, poNumber: String, validityEndDate: String?): NetworkResult<Unit, ApiError> =
        api.enterPoNumber(ref, poNumber, validityEndDate).unwrap()

    /** Finance / Procurement — confirm the L2 or L4 PO release. */
    suspend fun confirmRelease(ref: String, level: ReleaseLevel): NetworkResult<Unit, ApiError> =
        when (level) {
            ReleaseLevel.L2 -> api.confirmL2(ref)
            ReleaseLevel.L4 -> api.confirmL4(ref)
        }.unwrap()

    private fun NetworkResult<ApprovalActionResponseDto, ApiError>.unwrap(): NetworkResult<Unit, ApiError> =
        when (this) {
            is NetworkResult.Error -> this
            is NetworkResult.Success ->
                if (data.success) NetworkResult.Success(Unit)
                else NetworkResult.Error(
                    ApiError(-1, data.error ?: data.errorCode ?: AppStrings.ERROR_GENERIC)
                )
        }
}
