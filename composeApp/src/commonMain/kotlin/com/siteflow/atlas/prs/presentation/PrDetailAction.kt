package com.siteflow.atlas.prs.presentation

import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.prs.domain.model.ReleaseLevel

/**
 * The role-specific action a viewer may take on [PrDetailScreen]. Each variant
 * carries the single [activeStatus] at which its action panel is shown; when the
 * PR is at any other status the screen is read-only.
 *
 * - [Approve]  — L1/L2 approvers (Brand Manager / Category Lead): approve, send
 *   back, or reject at `PENDING_L1` / `PENDING_L2`.
 * - [EnterPo]  — PO Creation: record the SAP PO number at `PO_PENDING`.
 * - [Release]  — Finance (L2, at `PO_ENTERED`) / Procurement (L4, at
 *   `L2_RELEASED`): confirm the SAP PO release.
 */
sealed interface PrDetailAction {
    val activeStatus: PrStatus

    data class Approve(override val activeStatus: PrStatus) : PrDetailAction

    data class EnterPo(override val activeStatus: PrStatus = PrStatus.PO_PENDING) : PrDetailAction

    data class Release(
        override val activeStatus: PrStatus,
        val level: ReleaseLevel,
    ) : PrDetailAction
}
