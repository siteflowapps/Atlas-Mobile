package com.siteflow.atlas.vendor.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /prs/{ref}/invoices` — `VendorSubmitInvoiceRequest`. */
@Serializable
data class SubmitInvoiceRequest(
    val invoiceNumber: String,
    val invoiceDate: String,              // ISO date (YYYY-MM-DD)
    val invoiceAmount: Double,
    val percentComplete: Int,
    val invoiceCopyFileIds: List<String>,
    val workProofFileIds: List<String>,
    val workCompletionDate: String? = null,
    val workDescription: String? = null,
    val poCopyFileId: String? = null,
    val gstInvoiceFileIds: List<String> = emptyList(),
)

/** Response for `POST /prs/{ref}/invoices` — `ApiResponseVendorInvoiceView`. */
@Serializable
data class SubmitInvoiceResponseDto(
    val success: Boolean = false,
    val data: VendorInvoiceDataDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class VendorInvoiceDataDto(
    val invoiceId: String? = null,
    val status: String? = null,
)
