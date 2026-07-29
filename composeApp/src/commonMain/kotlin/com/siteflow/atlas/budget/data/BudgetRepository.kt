package com.siteflow.atlas.budget.data

import com.siteflow.atlas.budget.data.dto.toDomain
import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings

class BudgetRepository(private val api: BudgetApi) {

    suspend fun getWallet(): NetworkResult<BudgetWallet, ApiError> {
        return when (val result = api.getWallet()) {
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
