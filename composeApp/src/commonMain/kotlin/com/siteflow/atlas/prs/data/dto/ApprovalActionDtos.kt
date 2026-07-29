package com.siteflow.atlas.prs.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /prs/{ref}/approve` — `ApprovalCommentRequest`. */
@Serializable
data class ApprovalCommentRequest(
    val comment: String? = null,
)

/** Request body for `POST /prs/{ref}/reject` — `RejectPrRequest`. */
@Serializable
data class RejectPrRequest(
    val reason: String,
)

/** Request body for `POST /prs/{ref}/ask-clarification` — `AskClarificationRequest` ("send back"). */
@Serializable
data class AskClarificationRequest(
    val message: String,
)

/** Request body for `POST /po/{prRef}/po-number` — PO Creation enters the PO number. */
@Serializable
data class EnterPoNumberRequest(
    val poNumber: String,
    val validityEndDate: String? = null,
)

/** Shared envelope for the PR approval-action endpoints. */
@Serializable
data class ApprovalActionResponseDto(
    val success: Boolean = false,
    val error: String? = null,
    val errorCode: String? = null,
)
