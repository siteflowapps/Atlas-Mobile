package com.siteflow.atlas.brandmanager.domain.model

import com.siteflow.atlas.budget.domain.model.BrandAllocation

/**
 * Brand Manager dashboard payload from `/dashboard` (BM shape): the L1 approval
 * backlog plus aggregated FY budget totals and per-brand allocations.
 */
data class BrandDashboard(
    val pendingL1: Int,
    val clarification: Int,
    val fy: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
    val brands: List<BrandAllocation>,
)
