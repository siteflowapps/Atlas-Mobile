package com.siteflow.atlas.approver.domain.model

import com.siteflow.atlas.budget.domain.model.BrandAllocation

/**
 * Shared dashboard payload for the L1/L2 approver roles (Brand Manager and
 * Category Lead), from `/dashboard` (role-aware). [pendingApprovals] folds
 * whichever of `pendingL1` / `pendingL2` the backend returned for this role.
 */
data class ApproverDashboard(
    val pendingApprovals: Int,
    val fy: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
    val brands: List<BrandAllocation>,
)
