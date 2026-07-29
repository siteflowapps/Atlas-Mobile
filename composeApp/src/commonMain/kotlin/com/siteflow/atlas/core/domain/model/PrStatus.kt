package com.siteflow.atlas.core.domain.model

import com.siteflow.atlas.core.presentation.components.pill.StatusTone

/**
 * PR lifecycle status shared across the dashboard, PR list and PO tracker.
 * Labels/tones mirror the web app's `PR_STATUS_LABEL` / `PR_STATUS_PILL`.
 * Unknown keys map to [UNKNOWN] so a new backend status renders safely.
 */
enum class PrStatus(val apiKey: String, val label: String, val tone: StatusTone) {
    DRAFT("DRAFT", "Draft", StatusTone.Neutral),
    PENDING_L1("PENDING_L1", "Pending L1", StatusTone.Warning),
    PENDING_L2("PENDING_L2", "Pending L2", StatusTone.Warning),
    CLARIFICATION("CLARIFICATION", "Clarification", StatusTone.Warning),
    APPROVED("APPROVED", "Approved", StatusTone.Success),
    PO_PENDING("PO_PENDING", "PO pending", StatusTone.Info),
    PO_ENTERED("PO_ENTERED", "PO entered", StatusTone.Info),
    L2_RELEASED("L2_RELEASED", "L2 released", StatusTone.Success),
    L4_RELEASED("L4_RELEASED", "L4 released", StatusTone.Success),
    INVOICING("INVOICING", "Invoicing", StatusTone.Info),
    SHORT_CLOSE_PENDING("SHORT_CLOSE_PENDING", "Short-close pending", StatusTone.Warning),
    SHORT_CLOSED("SHORT_CLOSED", "Short closed", StatusTone.Neutral),
    CLOSED("CLOSED", "Closed", StatusTone.Neutral),
    REJECTED("REJECTED", "Rejected", StatusTone.Danger),
    SLA_BREACHED("SLA_BREACHED", "SLA breached", StatusTone.Danger),
    UNKNOWN("", "Unknown", StatusTone.Neutral);

    /** Terminal statuses don't count toward "open" work. */
    val isTerminal: Boolean get() = this == CLOSED || this == REJECTED || this == SHORT_CLOSED

    /** Statuses in the PO lifecycle (used by the PO Tracker view). */
    val isPoStage: Boolean
        get() = this == PO_PENDING || this == PO_ENTERED || this == L2_RELEASED ||
            this == L4_RELEASED || this == INVOICING

    companion object {
        fun fromKey(key: String): PrStatus = entries.firstOrNull { it.apiKey == key } ?: UNKNOWN

        /** Comma-separated `apiKey`s for a server-side `status=` filter. */
        fun csv(statuses: List<PrStatus>): String = statuses.joinToString(",") { it.apiKey }

        /** "My PRs" tab — active/open PRs the user is still working through. */
        val MY_PRS_FILTER: String = csv(
            listOf(
                DRAFT, PENDING_L1, PENDING_L2, CLARIFICATION,
                APPROVED, PO_PENDING, REJECTED, SLA_BREACHED,
            )
        )

        /** "PO Tracker" tab — PRs that have reached the PO lifecycle through close-out. */
        val PO_TRACKER_FILTER: String = csv(
            listOf(
                PO_ENTERED, L2_RELEASED, L4_RELEASED, INVOICING,
                SHORT_CLOSE_PENDING, SHORT_CLOSED, CLOSED,
            )
        )

        /** Brand Manager approval queue — PRs awaiting the L1 approve/send-back/reject decision. */
        val APPROVALS_FILTER: String = csv(listOf(PENDING_L1))

        /** Category Lead approval queue — PRs awaiting the L2 approve/send-back/reject decision. */
        val L2_APPROVALS_FILTER: String = csv(listOf(PENDING_L2))

        /** PO Creation queue — approved PRs awaiting a PO number. */
        val PO_CREATION_FILTER: String = csv(listOf(PO_PENDING))

        /** Finance PO-release queue — PRs with a PO entered, awaiting the L2 release. */
        val FINANCE_RELEASE_FILTER: String = csv(listOf(PO_ENTERED))

        /** Procurement L4-release queue — L2-released PRs awaiting the final L4 release. */
        val PROCUREMENT_RELEASE_FILTER: String = csv(listOf(L2_RELEASED))
    }
}
