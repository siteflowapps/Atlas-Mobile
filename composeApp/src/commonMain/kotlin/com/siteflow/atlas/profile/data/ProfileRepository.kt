package com.siteflow.atlas.profile.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.profile.data.dto.toDomain
import com.siteflow.atlas.profile.domain.model.UserProfile

class ProfileRepository(private val api: ProfileApi) {

    suspend fun getProfile(): NetworkResult<UserProfile, ApiError> {
        return when (val result = api.getProfile()) {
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
