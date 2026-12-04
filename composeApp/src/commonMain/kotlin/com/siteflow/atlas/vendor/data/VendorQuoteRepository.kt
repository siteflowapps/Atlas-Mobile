package com.siteflow.atlas.vendor.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.jobs.data.dto.toDomain
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.vendor.data.dto.SubmitQuoteRequest

class VendorQuoteRepository(private val api: VendorQuoteApi) {

    /** Submits the quote; returns the updated [JobDetail] (now VENDOR_SUBMITTED). */
    suspend fun submitQuote(
        jobRef: String,
        request: SubmitQuoteRequest,
    ): NetworkResult<JobDetail, ApiError> {
        return when (val result = api.submitQuote(jobRef, request)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data.toDomain())
                }
            }
        }
    }
}
