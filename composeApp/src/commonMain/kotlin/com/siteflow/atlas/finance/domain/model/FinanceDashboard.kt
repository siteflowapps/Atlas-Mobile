package com.siteflow.atlas.finance.domain.model

/**
 * Dashboard payload for the FINANCE role, from `/dashboard` (role-aware).
 * [prsAwaitingL2Release] and [invoicesToReview] drive the two KPI cards; the FY
 * budget totals mirror the approver dashboard's stat cards.
 */
data class FinanceDashboard(
    val prsAwaitingL2Release: Int,
    val invoicesToReview: Int,
    val invoiceClarification: Int,
    val fy: String,
    val sanctioned: Long,
    val committed: Long,
    val actuals: Long,
    val available: Long,
)
