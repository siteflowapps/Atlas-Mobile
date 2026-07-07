package com.siteflow.atlas.prs.data.dto

import kotlinx.serialization.Serializable

// ─────────────────────────────────────────────────────────────
// GET /api/v1/prs/{ref}
// ─────────────────────────────────────────────────────────────

@Serializable
data class PrDetailResponseDto(
    val success: Boolean = false,
    val data: PrDetailDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class PrDetailDto(
    val id: String = "",
    val ref: String = "",
    val status: String = "",
    val amountInr: Double = 0.0,
    val remarks: String? = null,
    val fy: String = "",
    val submittedAt: String? = null,
    val raisedBy: PartyDto? = null,
    val internalAttachmentUrls: List<String> = emptyList(),
    val job: PrJobDto? = null,
    val timeline: List<TimelineEntryDto> = emptyList(),
)

@Serializable
data class PartyDto(
    val id: String = "",
    val name: String = "",
    val role: String = "",
)

@Serializable
data class PrJobDto(
    val ref: String = "",
    val jobType: String = "",
    val jobName: String = "",
    val jobDescription: String? = null,
    val category: String = "",
    val brand: String = "",
    val budgetType: String = "",
    val activityLabel: String = "",
    val vendor: PrVendorDto? = null,
    val locations: List<PrLocationDto> = emptyList(),
)

@Serializable
data class PrVendorDto(
    val name: String = "",
    val sapCode: String? = null,
    val trade: String? = null,
)

@Serializable
data class PrLocationDto(
    val region: String = "",
    val state: String = "",
    val city: String = "",
    val pincode: String = "",
)

@Serializable
data class TimelineEntryDto(
    val fromStatus: String? = null,
    val toStatus: String? = null,
    val actor: PartyDto? = null,
    val actorRole: String? = null,
    val comment: String? = null,
    val at: String? = null,
)

// ─────────────────────────────────────────────────────────────
// GET /api/v1/prs/{ref}/invoices  (data is a bare array)
// ─────────────────────────────────────────────────────────────

@Serializable
data class PrInvoicesResponseDto(
    val success: Boolean = false,
    val data: List<InvoiceDto>? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class InvoiceDto(
    val id: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String? = null,
    val invoiceAmount: Double = 0.0,
    val percentComplete: Int = 0,
    val status: String = "",
    val submittedAt: String? = null,
    val submittedBy: PartyDto? = null,
    val meDecision: String? = null,
    val financeDecision: String? = null,
    val po: InvoicePoDto? = null,
)

@Serializable
data class InvoicePoDto(
    val id: String = "",
    val poNumber: String = "",
)

// ─────────────────────────────────────────────────────────────
// GET /api/v1/prs/{ref}/short-close/summary
// ─────────────────────────────────────────────────────────────

@Serializable
data class ShortCloseResponseDto(
    val success: Boolean = false,
    val data: ShortCloseDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class ShortCloseDto(
    val prRef: String = "",
    val prStatus: String = "",
    val allocatedAmount: Double = 0.0,
    val invoicedAmount: Double = 0.0,
    val remaining: Double = 0.0,
    val canRaise: Boolean = false,
    val blockReason: String? = null,
)
