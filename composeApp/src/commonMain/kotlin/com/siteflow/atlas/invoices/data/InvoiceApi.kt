package com.siteflow.atlas.invoices.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.invoices.data.dto.InvoiceDetailResponseDto
import com.siteflow.atlas.invoices.data.dto.InvoiceListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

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
}
