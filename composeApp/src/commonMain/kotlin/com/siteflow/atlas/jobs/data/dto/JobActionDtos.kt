package com.siteflow.atlas.jobs.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /jobs/{ref}/convert-to-pr` (ME verify & convert). */
@Serializable
data class ConvertToPrRequest(
    val finalAmount: Double,
    val remarks: String? = null,
    val procurementCheckRequired: Boolean? = null,
)

/** Request body for `POST /jobs/{ref}/reject-quote` — `mode` is SOFT or HARD. */
@Serializable
data class RejectQuoteRequest(
    val mode: String,
    val reason: String,
)

/** Request body for `POST /jobs/{ref}/cancel`. */
@Serializable
data class CancelJobRequest(
    val reason: String? = null,
)

/** Shared envelope for the ME job-action endpoints. */
@Serializable
data class JobActionResponseDto(
    val success: Boolean = false,
    val error: String? = null,
    val errorCode: String? = null,
)
