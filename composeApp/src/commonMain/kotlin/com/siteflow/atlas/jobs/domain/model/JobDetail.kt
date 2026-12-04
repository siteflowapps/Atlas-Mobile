package com.siteflow.atlas.jobs.domain.model

/** Full job detail from `/jobs/{ref}`. */
data class JobDetail(
    val ref: String,
    val status: JobStatus,
    val jobType: String,
    val jobName: String,
    val jobDescription: String?,
    val brand: String,
    val category: String,
    val budgetType: String,
    val activityLabel: String,
    val vendorName: String?,
    val vendorSapCode: String?,
    val locations: List<JobLocation>,
    val convertedToPrRef: String?,
    val cancellationReason: String?,
    val rejectionReason: String?,
    val quotedAmount: Long?,
    val submittedAt: String?,
    val vendorNotes: String?,
    val files: List<JobFile>,
    val timeline: List<JobTimelineEntry>,
) {
    val brandCategory: String
        get() = listOf(brand, category).filter { it.isNotBlank() }.joinToString(" · ")
    val states: String get() = locations.map { it.state }.filter { it.isNotBlank() }.distinct().joinToString(", ")
    val cities: String get() = locations.map { it.city }.filter { it.isNotBlank() }.distinct().joinToString(", ")
    val hasVendorSubmission: Boolean get() = submittedAt != null || quotedAmount != null || files.isNotEmpty()
}

data class JobLocation(
    val region: String,
    val state: String,
    val city: String,
    val pincode: String,
)

/** A downloadable file attached to the job's vendor submission. */
data class JobFile(
    val label: String,
    val typeLabel: String,
    val url: String,
)

/** A derived job-lifecycle timeline entry. */
data class JobTimelineEntry(
    val title: String,
    val subtitle: String?,
    val at: String?,
)
