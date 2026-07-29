package com.siteflow.atlas.invoices.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.invoices.data.dto.ClarifyInvoiceRequest
import com.siteflow.atlas.invoices.data.dto.InvoiceActionResponseDto
import com.siteflow.atlas.invoices.data.dto.InvoiceDetailResponseDto
import com.siteflow.atlas.invoices.data.dto.InvoiceListResponseDto
import com.siteflow.atlas.invoices.data.dto.RejectInvoiceRequest
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class InvoiceApi(private val client: HttpClient) {

    /** `GET /api/v1/invoices?status={status}&page={page}&limit={limit}`. */
    suspend fun getInvoices(
        status: String? = null,
        page: Int = 0,
        limit: Int = AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<InvoiceListResponseDto, ApiError> =
        safeRequest(
            block = {
                client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.INVOICES) {
                    status?.let { parameter(AppConstants.QueryParam.STATUS, it) }
                    parameter(AppConstants.QueryParam.PAGE, page)
                    parameter(AppConstants.QueryParam.LIMIT, limit)
                }
            },
        )

    /** `GET /api/v1/invoices/{invoiceId}`. */
    suspend fun getInvoice(invoiceId: String): NetworkResult<InvoiceDetailResponseDto, ApiError> =
        safeRequest(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.INVOICES + "/" + invoiceId) },
        )

    private fun base(invoiceId: String) =
        NetworkConfig.BASE_URL + AppConstants.Endpoints.INVOICES + "/" + invoiceId

    /** `POST /invoices/{id}/approve` — Finance approves the invoice (SE/GRN confirmed). */
    suspend fun approve(invoiceId: String): NetworkResult<InvoiceActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(base(invoiceId) + AppConstants.Endpoints.INVOICE_APPROVE_SUFFIX) {
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                }
            },
        )

    /** `POST /invoices/{id}/reject` — Finance rejects the invoice. */
    suspend fun reject(invoiceId: String, reason: String): NetworkResult<InvoiceActionResponseDto, ApiError> =
        post(invoiceId, AppConstants.Endpoints.INVOICE_REJECT_SUFFIX, RejectInvoiceRequest(reason = reason))

    /** `POST /invoices/{id}/ask-clarification` — Finance requests additional documents. */
    suspend fun askClarification(invoiceId: String, message: String): NetworkResult<InvoiceActionResponseDto, ApiError> =
        post(invoiceId, AppConstants.Endpoints.INVOICE_CLARIFY_SUFFIX, ClarifyInvoiceRequest(message = message))

    private suspend inline fun <reified T> post(
        invoiceId: String,
        suffix: String,
        body: T,
    ): NetworkResult<InvoiceActionResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(base(invoiceId) + suffix) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(body)
                }
            },
        )
}
