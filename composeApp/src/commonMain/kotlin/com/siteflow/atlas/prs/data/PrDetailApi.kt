package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.prs.data.dto.PrDetailResponseDto
import com.siteflow.atlas.prs.data.dto.PrInvoicesResponseDto
import com.siteflow.atlas.prs.data.dto.ShortCloseResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

/**
 * Networking for the PR detail screen — three endpoints keyed by the PR [ref]
 * (e.g. "PR-2026-00008"):
 *  - `GET /prs/{ref}`
 *  - `GET /prs/{ref}/invoices`
 *  - `GET /prs/{ref}/short-close/summary`
 */
class PrDetailApi(private val client: HttpClient) {

    private fun base(ref: String) = NetworkConfig.BASE_URL + AppConstants.Endpoints.PRS + "/" + ref

    suspend fun getDetail(ref: String): NetworkResult<PrDetailResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref)) })

    suspend fun getInvoices(ref: String): NetworkResult<PrInvoicesResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref) + AppConstants.Endpoints.PR_INVOICES_SUFFIX) })

    suspend fun getShortClose(ref: String): NetworkResult<ShortCloseResponseDto, ApiError> =
        safeRequest(block = { client.get(base(ref) + AppConstants.Endpoints.PR_SHORT_CLOSE_SUFFIX) })
}
