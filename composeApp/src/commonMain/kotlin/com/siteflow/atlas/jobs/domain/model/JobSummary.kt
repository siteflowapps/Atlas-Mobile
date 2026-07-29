package com.siteflow.atlas.jobs.domain.model

/** A job row from `/jobs`. */
data class JobSummary(
    val id: String,
    val ref: String,
    val status: JobStatus,
    val jobName: String,
    val brand: String,
    val category: String,
    val activityLabel: String,
    val vendor: String,
    val createdAt: String,
    val quotedAmount: Long?,
    val convertedToPrRef: String?,
)

/** A page of `/jobs` results + pagination metadata. */
data class JobPage(
    val items: List<JobSummary>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Int,
    val isLastPage: Boolean,
)
