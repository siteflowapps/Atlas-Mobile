package com.siteflow.atlas.invoices.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /invoices/{id}/reject` — Finance rejects the invoice. */
@Serializable
data class RejectInvoiceRequest(
    val reason: String,
)

/** Request body for `POST /invoices/{id}/ask-clarification` — Finance requests documents. */
@Serializable
data class ClarifyInvoiceRequest(
    val message: String,
)

/** Shared envelope for the invoice review-action endpoints. */
@Serializable
data class InvoiceActionResponseDto(
    val success: Boolean = false,
    val error: String? = null,
    val errorCode: String? = null,
)
