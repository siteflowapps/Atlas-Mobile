package com.siteflow.atlas.finance.data.dto

import com.siteflow.atlas.finance.domain.model.FinanceDashboard
import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

/**
 * `GET /api/v1/dashboard` for the FINANCE role (verified against QA 2026-07-25).
 * Distinct from the ME and approver shapes: an invoice-review pipeline
 * (`invoiceCountsByStatus`), the L2-release backlog KPI (`prsAwaitingL2Release`),
 * and FY budget `totals`.
 */
@Serializable
data class FinanceDashboardResponseDto(
    val success: Boolean = false,
    val data: FinanceDashboardDataDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class FinanceDashboardDataDto(
    val invoiceCountsByStatus: Map<String, Int> = emptyMap(),
    val prsAwaitingL2Release: Int = 0,
    val totals: FinanceTotalsDto = FinanceTotalsDto(),
)

@Serializable
data class FinanceTotalsDto(
    val actuals: Double = 0.0,
    val committed: Double = 0.0,
    val fy: String = "",
    val sanctioned: Double = 0.0,
    val available: Double = 0.0,
)

fun FinanceDashboardDataDto.toDomain(): FinanceDashboard = FinanceDashboard(
    prsAwaitingL2Release = prsAwaitingL2Release,
    invoicesToReview = invoiceCountsByStatus["PENDING_FINANCE_REVIEW"] ?: 0,
    invoiceClarification = invoiceCountsByStatus["FINANCE_CLARIFICATION"] ?: 0,
    fy = totals.fy,
    sanctioned = totals.sanctioned.roundToLong(),
    committed = totals.committed.roundToLong(),
    actuals = totals.actuals.roundToLong(),
    available = totals.available.roundToLong(),
)
