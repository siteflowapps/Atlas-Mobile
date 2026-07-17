package com.siteflow.atlas.budget.data.dto

import com.siteflow.atlas.budget.domain.model.BrandAllocation
import com.siteflow.atlas.budget.domain.model.BudgetWallet
import com.siteflow.atlas.budget.domain.model.MonthBudget
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/** `GET /api/v1/budget/wallet` envelope + payload. */
@Serializable
data class BudgetWalletResponseDto(
    val success: Boolean = false,
    val data: BudgetWalletDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class BudgetWalletDto(
    val fy: String = "",
    val myBudget: BudgetBucketDto? = null,
    val monthlyBreakup: List<MonthBudgetDto> = emptyList(),
    val byActivity: Map<String, ActivityBudgetDto> = emptyMap(),
    val subAllocations: List<SubAllocationDto> = emptyList(),
)

@Serializable
data class SubAllocationDto(
    val name: String = "",
    val brandId: String? = null,
    val categoryId: String? = null,
    val myBudget: BudgetBucketDto? = null,
)

@Serializable
data class ActivityBudgetDto(
    val myBudget: BudgetBucketDto? = null,
)

@Serializable
data class BudgetBucketDto(
    val sanctioned: Double = 0.0,
    val committed: Double = 0.0,
    val actuals: Double = 0.0,
    val available: Double = 0.0,
)

@Serializable
data class MonthBudgetDto(
    val monthIndex: Int = 0,
    val month: String = "",
    val sanctioned: Double = 0.0,
    val committed: Double = 0.0,
    val actuals: Double = 0.0,
    val available: Double = 0.0,
)

fun BudgetWalletDto.toDomain(): BudgetWallet {
    val b = myBudget ?: BudgetBucketDto()
    return BudgetWallet(
        fy = fy,
        sanctioned = b.sanctioned.roundToLong(),
        committed = b.committed.roundToLong(),
        actuals = b.actuals.roundToLong(),
        available = b.available.roundToLong(),
        months = monthlyBreakup.map {
            MonthBudget(
                month = it.month,
                sanctioned = it.sanctioned.roundToLong(),
                committed = it.committed.roundToLong(),
                actuals = it.actuals.roundToLong(),
                available = it.available.roundToLong(),
            )
        },
        availableByBudgetType = byActivity.mapValues { (_, v) -> (v.myBudget?.available ?: 0.0).roundToLong() },
        brands = subAllocations.map { sa ->
            val bb = sa.myBudget ?: BudgetBucketDto()
            BrandAllocation(
                name = sa.name,
                brandId = sa.brandId,
                sanctioned = bb.sanctioned.roundToLong(),
                committed = bb.committed.roundToLong(),
                actuals = bb.actuals.roundToLong(),
                available = bb.available.roundToLong(),
            )
        },
    )
}
