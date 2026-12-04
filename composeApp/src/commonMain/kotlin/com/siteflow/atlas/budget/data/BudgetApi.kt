package com.siteflow.atlas.budget.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.budget.data.dto.BudgetWalletResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class BudgetApi(private val client: HttpClient) {

    suspend fun getWallet(): NetworkResult<BudgetWalletResponseDto, ApiError> =
        safeRequest<BudgetWalletResponseDto>(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.BUDGET_WALLET) }
        )
}
