package com.siteflow.atlas.vendor.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.vendor.data.dto.SubmitInvoiceRequest

class VendorInvoiceRepository(private val api: VendorInvoiceApi) {

    /** Submits the invoice; returns the new invoice id (or empty) on success. */
    suspend fun submitInvoice(
        prRef: String,
        request: SubmitInvoiceRequest,
    ): NetworkResult<String, ApiError> {
        return when (val result = api.submitInvoice(prRef, request)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data?.invoiceId.orEmpty())
                }
            }
        }
    }
}
