package com.siteflow.atlas.prs.domain.model

import com.siteflow.atlas.core.domain.model.PrStatus

/** Full PR detail aggregated from `/prs/{ref}`, `/invoices` and `/short-close/summary`. */
data class PrDetail(
    val ref: String,
    val status: PrStatus,
    val amount: Long,
    val remarks: String?,
    val submittedAt: String?,
    val raisedByName: String,
    val raisedByRole: String,
    val jobName: String,
    val jobDescription: String?,
    val jobType: String,
    val category: String,
    val brand: String,
    val budgetType: String,
    val activityLabel: String,
    val vendorName: String?,
    val vendorTrade: String?,
    val locations: List<PrLocation>,
    val attachmentUrls: List<String>,
    val timeline: List<TimelineEntry>,
    val invoices: List<Invoice>,
    val shortClose: ShortCloseSummary?,
) {
    /** "Adidas · ATL · Creative Production — Stills" style subtitle. */
    val brandLine: String
        get() = listOf(brand, activityLabel).filter { it.isNotBlank() }.joinToString(" · ")

    /** PO number once a PO exists for any invoice on this PR. */
    val linkedPoNumber: String? get() = invoices.firstNotNullOfOrNull { it.poNumber }
}

data class PrLocation(
    val region: String,
    val state: String,
    val city: String,
) {
    val display: String get() = listOf(city, state).filter { it.isNotBlank() }.joinToString(", ")
}

data class TimelineEntry(
    val status: PrStatus,
    val actorName: String,
    val actorRole: String,
    val comment: String?,
    val at: String?,
)

data class Invoice(
    val invoiceNumber: String,
    val invoiceDate: String?,
    val amount: Long,
    val percentComplete: Int,
    val status: String,
    val submittedByName: String?,
    val poNumber: String?,
)

data class ShortCloseSummary(
    val allocatedAmount: Long,
    val invoicedAmount: Long,
    val remaining: Long,
    val canRaise: Boolean,
    val blockReason: String?,
)
