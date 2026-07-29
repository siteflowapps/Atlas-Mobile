package com.siteflow.atlas.invoices.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.invoices.data.dto.toDomain
import com.siteflow.atlas.invoices.domain.model.InvoiceDetail
import com.siteflow.atlas.invoices.domain.model.InvoicePage

class InvoiceRepository(private val api: InvoiceApi) {

    suspend fun getInvoices(
        status: String? = null,
        page: Int = 0,
        limit: Int = com.siteflow.atlas.core.AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<InvoicePage, ApiError> =
        when (val result = api.getInvoices(status = status, page = page, limit = limit)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC))
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }

    suspend fun getInvoice(invoiceId: String): NetworkResult<InvoiceDetail, ApiError> =
        when (val result = api.getInvoice(invoiceId)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC))
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }

    /** Finance — approve the invoice (SE/GRN confirmed). */
    suspend fun approve(invoiceId: String): NetworkResult<Unit, ApiError> =
        api.approve(invoiceId).unwrap()

    /** Finance — reject the invoice. */
    suspend fun reject(invoiceId: String, reason: String): NetworkResult<Unit, ApiError> =
        api.reject(invoiceId, reason).unwrap()

    /** Finance — request additional documents. */
    suspend fun askClarification(invoiceId: String, message: String): NetworkResult<Unit, ApiError> =
        api.askClarification(invoiceId, message).unwrap()

    private fun NetworkResult<com.siteflow.atlas.invoices.data.dto.InvoiceActionResponseDto, ApiError>.unwrap(): NetworkResult<Unit, ApiError> =
        when (this) {
            is NetworkResult.Error -> this
            is NetworkResult.Success ->
                if (data.success) NetworkResult.Success(Unit)
                else NetworkResult.Error(ApiError(-1, data.error ?: data.errorCode ?: AppStrings.ERROR_GENERIC))
        }
}
