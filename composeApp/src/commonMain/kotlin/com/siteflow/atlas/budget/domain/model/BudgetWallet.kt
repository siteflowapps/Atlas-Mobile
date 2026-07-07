package com.siteflow.atlas.budget.domain.model

/** A budget bucket (one of the four totals, or a month). All values in whole rupees. */
data class MonthBudget(
    val month: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
)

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
) {
    private fun frac(part: Long): Float =
        if (sanctioned > 0) (part.toFloat() / sanctioned).coerceIn(0f, 1f) else 0f

    val committedFraction: Float get() = frac(committed)
    val actualsFraction: Float get() = frac(actuals)
    val availableFraction: Float get() = (1f - committedFraction - actualsFraction).coerceIn(0f, 1f)
}
