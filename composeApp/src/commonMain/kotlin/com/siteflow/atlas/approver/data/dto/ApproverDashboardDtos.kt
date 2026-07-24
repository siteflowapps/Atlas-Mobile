package com.siteflow.atlas.approver.data.dto

import com.siteflow.atlas.approver.domain.model.ApproverDashboard
import com.siteflow.atlas.budget.domain.model.BrandAllocation
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/**
 * `GET /api/v1/dashboard` for the L1/L2 approver roles. The endpoint is
 * role-aware: a Brand Manager gets `pendingL1`, a Category Lead gets
 * `pendingL2`; both carry per-(brand, budgetType) `wallets`.
 */
@Serializable
data class ApproverDashboardResponseDto(
    val success: Boolean = false,
    val data: ApproverDashboardDataDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class ApproverDashboardDataDto(
    val brandIds: List<String> = emptyList(),
    val categoryIds: List<String> = emptyList(),
    val pendingL1: Int = 0,
    val pendingL2: Int = 0,
    val wallets: List<ApproverWalletRowDto> = emptyList(),
)

@Serializable
data class ApproverWalletRowDto(
    val brandId: String = "",
    val brand: String = "",
    val budgetType: String = "",
    val fy: String = "",
    val sanctioned: Double = 0.0,
    val committed: Double = 0.0,
    val actuals: Double = 0.0,
    val available: Double = 0.0,
)

fun ApproverDashboardDataDto.toDomain(): ApproverDashboard {
    // Collapse the per-(brand, budgetType) rows into one bucket per brand.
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

    return ApproverDashboard(
        // Only one of the two is non-zero for a given role.
        pendingApprovals = pendingL1 + pendingL2,
        fy = wallets.firstOrNull()?.fy.orEmpty(),
        sanctioned = wallets.sumOf { it.sanctioned }.roundToLong(),
        committed = wallets.sumOf { it.committed }.roundToLong(),
        actuals = wallets.sumOf { it.actuals }.roundToLong(),
        available = wallets.sumOf { it.available }.roundToLong(),
        brands = byBrand,
    )
}
