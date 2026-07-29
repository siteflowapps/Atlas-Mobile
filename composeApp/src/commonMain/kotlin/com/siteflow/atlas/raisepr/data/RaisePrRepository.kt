package com.siteflow.atlas.raisepr.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.raisepr.data.dto.CreateJobRequest

class RaisePrRepository(private val api: RaisePrApi) {

    /** Creates the job; returns the new job ref on success. */
    suspend fun createJob(request: CreateJobRequest): NetworkResult<String, ApiError> {
        return when (val result = api.createJob(request)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data.ref)
                }
            }
        }
    }
}
