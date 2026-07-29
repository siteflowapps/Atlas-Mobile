package com.siteflow.atlas.vendor.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /jobs/{ref}/quote` — `SubmitQuoteRequest`. */
@Serializable
data class SubmitQuoteRequest(
    val quotedAmount: Double,
    val proformaInvoiceFileId: String,
    val scopeBreakdownFileId: String? = null,
    val siteRecceFileIds: List<String> = emptyList(),
    val notes: String? = null,
)
