package com.siteflow.atlas.dashboard.data.dto

import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.dashboard.domain.model.DashboardSummary
import com.siteflow.atlas.dashboard.domain.model.PrStatusCount

/** Maps the wire [DashboardSummaryDto] to the domain [DashboardSummary]. */
fun DashboardSummaryDto.toDomain(): DashboardSummary = DashboardSummary(
    jobsAwaitingVendor = jobsAwaitingVendor,
    jobsReadyToReview = jobsReadyToReview,
    jobsConverted = jobsConverted,
    prCounts = prCountsByStatus.map { (key, count) ->
        PrStatusCount(PrStatus.fromKey(key), count)
    },
)
