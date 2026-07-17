package com.siteflow.atlas.invoices.presentation

import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.pill.StatusTone

/** Maps a backend invoice status enum to a display label. */
fun invoiceStatusLabel(status: String): String = when (status.uppercase()) {
    "PENDING_ME_REVIEW" -> AppStrings.INV_ST_PENDING_ME
    "ME_CLARIFICATION" -> AppStrings.INV_ST_ME_CLARIFY
    "REJECTED_BY_ME" -> AppStrings.INV_ST_REJECTED_ME
    "PENDING_FINANCE_REVIEW" -> AppStrings.INV_ST_PENDING_FIN
    "FINANCE_CLARIFICATION" -> AppStrings.INV_ST_FIN_CLARIFY
    "REJECTED_BY_FINANCE" -> AppStrings.INV_ST_REJECTED_FIN
    "APPROVED" -> AppStrings.INV_ST_APPROVED
    else -> status
}

/** Maps a backend invoice status enum to a status-pill tone. */
fun invoiceStatusTone(status: String): StatusTone = when (status.uppercase()) {
    "APPROVED" -> StatusTone.Success
    "REJECTED_BY_ME", "REJECTED_BY_FINANCE" -> StatusTone.Danger
    "ME_CLARIFICATION", "FINANCE_CLARIFICATION" -> StatusTone.Warning
    "PENDING_ME_REVIEW", "PENDING_FINANCE_REVIEW" -> StatusTone.Info
    else -> StatusTone.Neutral
}
