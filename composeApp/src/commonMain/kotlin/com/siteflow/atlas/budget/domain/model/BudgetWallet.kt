package com.siteflow.atlas.budget.domain.model

/** A budget bucket (one of the four totals, or a month). All values in whole rupees. */
data class MonthBudget(
    val month: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
)

/** RAG (red/amber/green) health of a budget bucket, by committed-vs-sanctioned. */
enum class BudgetRag { OnTrack, Watch, AtRisk }

/** A per-brand (or per-category) sub-allocation from the wallet's `subAllocations`. */
data class BrandAllocation(
    val name: String,
    val brandId: String?,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
) {
    val committedFraction: Float
        get() = if (sanctioned > 0) (committed.toFloat() / sanctioned).coerceIn(0f, 1f) else 0f

    /** Thresholds mirror the web brand-wallet RAG bands (~0.7 / ~0.9). */
    val rag: BudgetRag
        get() = when {
            committedFraction < 0.7f -> BudgetRag.OnTrack
            committedFraction < 0.9f -> BudgetRag.Watch
            else -> BudgetRag.AtRisk
        }
}

/** Budget wallet from `/budget/wallet` — yearly totals + monthly breakup. */
data class BudgetWallet(
    val fy: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
    val months: List<MonthBudget>,
    /** Available balance per budget type, e.g. {"ATL": 520000, "BTL": 300000}. */
    val availableByBudgetType: Map<String, Long> = emptyMap(),
    /** Per-brand sub-allocations (Brand Manager dashboard RAG view). */
    val brands: List<BrandAllocation> = emptyList(),
) {
    private fun frac(part: Long): Float =
        if (sanctioned > 0) (part.toFloat() / sanctioned).coerceIn(0f, 1f) else 0f

    val committedFraction: Float get() = frac(committed)
    val actualsFraction: Float get() = frac(actuals)
    val availableFraction: Float get() = (1f - committedFraction - actualsFraction).coerceIn(0f, 1f)
}
