package com.siteflow.atlas.brandmanager.data.dto

import com.siteflow.atlas.budget.domain.model.BrandAllocation
import com.siteflow.atlas.brandmanager.domain.model.BrandDashboard
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/** `GET /api/v1/dashboard` when the caller is a BRAND_MANAGER — role-specific shape. */
@Serializable
data class BrandDashboardResponseDto(
    val success: Boolean = false,
    val data: BrandDashboardDataDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class BrandDashboardDataDto(
    val brandIds: List<String> = emptyList(),
    val pendingL1: Int = 0,
    val clarification: Int = 0,
    val wallets: List<BrandWalletRowDto> = emptyList(),
)

@Serializable
data class BrandWalletRowDto(
    val brandId: String = "",
    val brand: String = "",
    val budgetType: String = "",
    val fy: String = "",
    val sanctioned: Double = 0.0,
    val committed: Double = 0.0,
    val actuals: Double = 0.0,
    val available: Double = 0.0,
)

fun BrandDashboardDataDto.toDomain(): BrandDashboard {
    // Collapse the per-(brand, budgetType) wallet rows into one bucket per brand.
    val byBrand = wallets
        .groupBy { it.brandId to it.brand }
        .map { (key, rows) ->
            BrandAllocation(
                name = key.second,
                brandId = key.first,
                sanctioned = rows.sumOf { it.sanctioned }.roundToLong(),
                committed = rows.sumOf { it.committed }.roundToLong(),
                actuals = rows.sumOf { it.actuals }.roundToLong(),
                available = rows.sumOf { it.available }.roundToLong(),
            )
        }
        .sortedByDescending { it.sanctioned }

    return BrandDashboard(
        pendingL1 = pendingL1,
        clarification = clarification,
        fy = wallets.firstOrNull()?.fy.orEmpty(),
        sanctioned = wallets.sumOf { it.sanctioned }.roundToLong(),
        committed = wallets.sumOf { it.committed }.roundToLong(),
        actuals = wallets.sumOf { it.actuals }.roundToLong(),
        available = wallets.sumOf { it.available }.roundToLong(),
        brands = byBrand,
    )
}
