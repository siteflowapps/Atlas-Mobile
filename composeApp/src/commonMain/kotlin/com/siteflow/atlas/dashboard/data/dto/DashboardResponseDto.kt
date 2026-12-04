package com.siteflow.atlas.dashboard.data.dto

import kotlinx.serialization.Serializable

/**
 * Response from `GET /api/v1/dashboard`.
 *
 * Envelope matches [com.siteflow.atlas.login.data.dto.LoginResponseDto]:
 * ```
 * { "success": true,
 *   "data": {
 *     "jobsAwaitingVendor": 2,
 *     "jobsReadyToReview": 1,
 *     "jobsConverted": 6,
 *     "prCountsByStatus": { "PENDING_L1": 1, "L4_RELEASED": 1, ... }
 *   },
 *   "requestId": "...", "timestamp": "..." }
 * ```
 */
@Serializable
data class DashboardResponseDto(
    val success: Boolean = false,
    val data: DashboardSummaryDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
    val requestId: String? = null,
    val timestamp: String = "",
)

@Serializable
data class DashboardSummaryDto(
    val jobsAwaitingVendor: Int = 0,
    val jobsReadyToReview: Int = 0,
    val jobsConverted: Int = 0,
    val prCountsByStatus: Map<String, Int> = emptyMap(),
)
