package com.siteflow.atlas.jobs.data.dto

import com.siteflow.atlas.jobs.domain.model.JobPage
import com.siteflow.atlas.jobs.domain.model.JobStatus
import com.siteflow.atlas.jobs.domain.model.JobSummary
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/** `GET /api/v1/jobs` — paged envelope. */
@Serializable
data class JobListResponseDto(
    val success: Boolean = false,
    val data: JobPageDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class JobPageDto(
    val content: List<JobSummaryDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Int = 0,
    val totalPages: Int = 0,
    val last: Boolean = true,
)

@Serializable
data class JobSummaryDto(
    val id: String = "",
    val ref: String = "",
    val status: String = "",
    val jobType: String = "",
    val jobName: String = "",
    val brand: String = "",
    val category: String = "",
    val budgetType: String = "",
    val activityLabel: String = "",
    val vendor: String = "",
    val createdAt: String = "",
    val sentToVendorAt: String? = null,
    val quotedAmount: Double? = null,
    val convertedToPrRef: String? = null,
)

fun JobSummaryDto.toDomain() = JobSummary(
    id = id,
    ref = ref,
    status = JobStatus.fromKey(status),
    jobName = jobName,
    brand = brand,
    category = category,
    activityLabel = activityLabel,
    vendor = vendor,
    createdAt = createdAt,
    quotedAmount = quotedAmount?.roundToLong(),
    convertedToPrRef = convertedToPrRef,
)

fun JobPageDto.toDomain() = JobPage(
    items = content.map { it.toDomain() },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
    isLastPage = last,
)
