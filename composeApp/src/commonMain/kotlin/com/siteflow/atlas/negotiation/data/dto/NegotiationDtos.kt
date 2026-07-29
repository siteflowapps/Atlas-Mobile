package com.siteflow.atlas.negotiation.data.dto

import kotlinx.serialization.Serializable

/**
 * `GET /api/v1/negotiations` — the procurement-negotiation queue. The payload is
 * just the list of job refs awaiting negotiation; each is hydrated via `/jobs/{ref}`.
 */
@Serializable
data class NegotiationListResponseDto(
    val success: Boolean = false,
    val data: List<String> = emptyList(),
    val error: String? = null,
    val errorCode: String? = null,
)

/** Request body for `POST /negotiations/{ref}/approve` (field names per QA OpenAPI). */
@Serializable
data class NegotiationApproveRequest(
    val negotiatedAmount: Double? = null,
    val negotiationNote: String? = null,
    val fileIds: List<String> = emptyList(),
)

/** Request body for `POST /negotiations/{ref}/reject`. */
@Serializable
data class NegotiationRejectRequest(
    val reason: String,
)

/** Request body for `POST /negotiations/{ref}/clarify`. */
@Serializable
data class NegotiationClarifyRequest(
    val message: String,
)

/** Shared envelope for the negotiation action endpoints. */
@Serializable
data class NegotiationActionResponseDto(
    val success: Boolean = false,
    val error: String? = null,
    val errorCode: String? = null,
)
