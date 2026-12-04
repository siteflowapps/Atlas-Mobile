package com.siteflow.atlas.dashboard.domain.model

import com.siteflow.atlas.core.domain.model.PrStatus

/** A single PR status bucket and its count. */
data class PrStatusCount(val status: PrStatus, val count: Int)

/**
 * Domain payload for the ME home dashboard, mapped from `/api/v1/dashboard`.
 * The endpoint returns job rollups and PR counts by status — nothing else.
 */
data class DashboardSummary(
    val jobsAwaitingVendor: Int,
    val jobsReadyToReview: Int,
    val jobsConverted: Int,
    val prCounts: List<PrStatusCount>,
) {
    /** Total PRs across all statuses. */
    val totalPrs: Int get() = prCounts.sumOf { it.count }

    /** PRs still in flight (excludes closed / rejected / short-closed). */
    val openPrs: Int get() = prCounts.filter { !it.status.isTerminal }.sumOf { it.count }

    /** Non-zero buckets only, for compact display. */
    val nonZeroPrCounts: List<PrStatusCount> get() = prCounts.filter { it.count > 0 }
}
