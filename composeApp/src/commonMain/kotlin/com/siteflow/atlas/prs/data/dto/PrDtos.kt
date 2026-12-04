package com.siteflow.atlas.prs.data.dto

import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.prs.domain.model.PrPage
import com.siteflow.atlas.prs.domain.model.PrSummary
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/** `GET /api/v1/prs` — paged envelope. */
@Serializable
data class PrListResponseDto(
    val success: Boolean = false,
    val data: PrPageDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class PrPageDto(
    val content: List<PrSummaryDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Int = 0,
    val totalPages: Int = 0,
    val last: Boolean = true,
)

@Serializable
data class PrSummaryDto(
    val id: String = "",
    val ref: String = "",
    val status: String = "",
    val amountInr: Double = 0.0,
    val fy: String = "",
    val jobRef: String = "",
    val jobName: String = "",
    val brand: String = "",
    val category: String = "",
    val activityLabel: String = "",
    val vendor: String = "",
    val raisedByName: String = "",
    val submittedAt: String = "",
)

fun PrSummaryDto.toDomain(): PrSummary = PrSummary(
    id = id,
    ref = ref,
    status = PrStatus.fromKey(status),
    amount = amountInr.roundToLong(),
    jobName = jobName,
    brand = brand,
    category = category,
    activityLabel = activityLabel,
    vendor = vendor,
    submittedAt = submittedAt,
)

fun PrPageDto.toDomain(): PrPage = PrPage(
    items = content.map { it.toDomain() },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
    isLastPage = last,
)
