package com.siteflow.atlas.invoices.data.dto

import com.siteflow.atlas.invoices.domain.model.InvoiceDetail
import com.siteflow.atlas.invoices.domain.model.InvoiceListItem
import com.siteflow.atlas.invoices.domain.model.InvoicePage
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/** `GET /api/v1/invoices` — paged envelope. */
@Serializable
data class InvoiceListResponseDto(
    val success: Boolean = false,
    val data: InvoicePageDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class InvoicePageDto(
    val content: List<InvoiceListItemDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Int = 0,
    val totalPages: Int = 0,
    val last: Boolean = true,
)

@Serializable
data class InvoiceListItemDto(
    val id: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val invoiceAmount: Double = 0.0,
    val status: String = "",
    val percentComplete: Int = 0,
    val prRef: String = "",
    val jobName: String = "",
    val brand: String = "",
    val vendor: String = "",
    val submittedAt: String = "",
)

/** `GET /api/v1/invoices/{invoiceId}` — detail envelope. */
@Serializable
data class InvoiceDetailResponseDto(
    val success: Boolean = false,
    val data: InvoiceDetailDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class UserBriefDto(
    val id: String = "",
    val name: String = "",
    val role: String = "",
)

@Serializable
data class PoBriefDto(
    val id: String = "",
    val poNumber: String = "",
)

@Serializable
data class InvoiceDetailDto(
    val id: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val invoiceAmount: Double = 0.0,
    val percentComplete: Int = 0,
    val workDescription: String? = null,
    val workCompletionDate: String? = null,
    val status: String = "",
    val submittedAt: String? = null,
    val submittedBy: UserBriefDto? = null,
    val prRef: String? = null,
    val invoiceCopyUrls: List<String> = emptyList(),
    val gstInvoiceUrls: List<String> = emptyList(),
    val workProofUrls: List<String> = emptyList(),
    val meDecision: String? = null,
    val meReviewedBy: UserBriefDto? = null,
    val meRejectionReason: String? = null,
    val meClarificationComment: String? = null,
    val financeDecision: String? = null,
    val financeComment: String? = null,
    val po: PoBriefDto? = null,
)

fun InvoiceListItemDto.toDomain(): InvoiceListItem = InvoiceListItem(
    id = id,
    invoiceNumber = invoiceNumber,
    invoiceDate = invoiceDate,
    amount = invoiceAmount.roundToLong(),
    status = status,
    percentComplete = percentComplete,
    prRef = prRef,
    jobName = jobName,
    brand = brand,
    vendor = vendor,
    submittedAt = submittedAt,
)

fun InvoicePageDto.toDomain(): InvoicePage = InvoicePage(
    items = content.map { it.toDomain() },
    page = page,
    totalPages = totalPages,
    totalElements = totalElements,
    isLastPage = last,
)

fun InvoiceDetailDto.toDomain(): InvoiceDetail = InvoiceDetail(
    id = id,
    invoiceNumber = invoiceNumber,
    invoiceDate = invoiceDate,
    amount = invoiceAmount.roundToLong(),
    percentComplete = percentComplete,
    workDescription = workDescription,
    workCompletionDate = workCompletionDate,
    status = status,
    submittedAt = submittedAt,
    submittedByName = submittedBy?.name,
    prRef = prRef,
    poNumber = po?.poNumber?.ifBlank { null },
    invoiceCopyUrls = invoiceCopyUrls,
    gstInvoiceUrls = gstInvoiceUrls,
    workProofUrls = workProofUrls,
    meDecision = meDecision,
    meReviewedByName = meReviewedBy?.name,
    meRejectionReason = meRejectionReason,
    meClarificationComment = meClarificationComment,
    financeDecision = financeDecision,
    financeComment = financeComment,
)
