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
}
