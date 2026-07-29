package com.siteflow.atlas.jobs.data.dto

import com.siteflow.atlas.core.domain.CurrencyUtils
import com.siteflow.atlas.core.domain.DateUtils
import com.siteflow.atlas.jobs.domain.model.JobDetail
import com.siteflow.atlas.jobs.domain.model.JobFile
import com.siteflow.atlas.jobs.domain.model.JobLocation
import com.siteflow.atlas.jobs.domain.model.JobStatus
import com.siteflow.atlas.jobs.domain.model.JobTimelineEntry
import kotlin.math.roundToLong

fun JobDetailDto.toDomain(): JobDetail {
    val quoted = vendorSubmission?.quotedAmount?.roundToLong()
    return JobDetail(
        ref = ref,
        status = JobStatus.fromKey(status),
        jobType = jobType,
        jobName = jobName,
        jobDescription = jobDescription,
        brand = brand,
        category = category,
        budgetType = budgetType,
        activityLabel = activityLabel,
        vendorName = vendor?.name,
        vendorSapCode = vendor?.sapCode,
        locations = locations.map { JobLocation(it.region, it.state, it.city, it.pincode) },
        convertedToPrRef = convertedToPrRef,
        cancellationReason = cancellation?.reason,
        rejectionReason = rejection?.reason,
        quotedAmount = quoted,
        submittedAt = vendorSubmission?.submittedAt,
        vendorNotes = vendorSubmission?.notes,
        files = buildFiles(),
        timeline = buildTimeline(quoted),
    )
}

private fun JobDetailDto.buildFiles(): List<JobFile> {
    val sub = vendorSubmission ?: return emptyList()
    val files = mutableListOf<JobFile>()
    sub.proformaInvoiceUrl?.let { files += JobFile("Proforma invoice (PI)", "PROFORMA INVOICE", it) }
    sub.scopeBreakdownUrl?.let { files += JobFile("Scope breakdown", "SCOPE", it) }
    sub.siteRecceUrls.forEachIndexed { i, url ->
        files += JobFile("Site recce ${i + 1}", "SITE RECCE", url)
    }
    return files
}

private fun JobDetailDto.buildTimeline(quoted: Long?): List<JobTimelineEntry> {
    val entries = mutableListOf<JobTimelineEntry>()
    createdAt?.let { entries += JobTimelineEntry("Job created", null, it) }
    sentToVendorAt?.let {
        entries += JobTimelineEntry("Sent to ${vendor?.name ?: "vendor"}", null, it)
    }
    vendorSubmission?.submittedAt?.let {
        val q = quoted?.let { amt -> "quote ${CurrencyUtils.formatInr(amt)}" }
        val note = vendorSubmission?.notes?.takeIf { n -> n.isNotBlank() }?.let { n -> "“$n”" }
        val subtitle = listOfNotNull(q, note).joinToString(" · ").ifBlank { null }
        entries += JobTimelineEntry("Vendor submitted — ${vendor?.name ?: "vendor"}", subtitle, it)
    }
    convertedToPrRef?.let {
        entries += JobTimelineEntry("Converted to $it", "The PR is now in the approval chain.", null)
    }
    rejection?.let { entries += JobTimelineEntry("Quote rejected", it.reason, it.at) }
    cancellation?.let { entries += JobTimelineEntry("Job cancelled", it.reason, it.at) }
    return entries
}

/** "2026-06-19T13:44:17Z" -> "19 Jun 2026" (timeline display helper). */
fun jobDisplayDate(iso: String?): String = DateUtils.isoToDisplayDate(iso)
