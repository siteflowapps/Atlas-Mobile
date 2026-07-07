package com.siteflow.atlas.prs.domain.model

import com.siteflow.atlas.core.domain.model.PrStatus

/** A purchase request row from `/prs`. */
data class PrSummary(
    val id: String,
    val ref: String,
    val status: PrStatus,
    val amount: Long,
    val jobName: String,
    val brand: String,
    val category: String,
    val activityLabel: String,
    val vendor: String,
    val submittedAt: String,
)
