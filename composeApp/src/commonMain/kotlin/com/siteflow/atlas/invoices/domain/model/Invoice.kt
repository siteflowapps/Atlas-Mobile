package com.siteflow.atlas.invoices.domain.model

/** One row in the Brand Manager invoice tracking list (`GET /invoices`). */
data class InvoiceListItem(
    val id: String,
    val invoiceNumber: String,
    val invoiceDate: String,
    val amount: Long,
    val status: String,
    val percentComplete: Int,
    val prRef: String,
    val jobName: String,
    val brand: String,
    val vendor: String,
    val submittedAt: String,
)

/** A page of `/invoices` results plus pagination metadata. */
data class InvoicePage(
    val items: List<InvoiceListItem>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Int,
    val isLastPage: Boolean,
)

/** Read-only invoice detail for the tracking view (`GET /invoices/{id}`). */
data class InvoiceDetail(
    val id: String,
    val invoiceNumber: String,
    val invoiceDate: String,
    val amount: Long,
    val percentComplete: Int,
    val workDescription: String?,
    val workCompletionDate: String?,
    val status: String,
    val submittedAt: String?,
    val submittedByName: String?,
    val prRef: String?,
    val poNumber: String?,
    val invoiceCopyUrls: List<String>,
    val gstInvoiceUrls: List<String>,
    val workProofUrls: List<String>,
    val meDecision: String?,
    val meReviewedByName: String?,
    val meRejectionReason: String?,
    val meClarificationComment: String?,
    val financeDecision: String?,
    val financeComment: String?,
)
