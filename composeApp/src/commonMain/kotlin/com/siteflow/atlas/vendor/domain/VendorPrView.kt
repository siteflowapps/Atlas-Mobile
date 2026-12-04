package com.siteflow.atlas.vendor.domain

import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.pill.StatusTone

/**
 * Vendor-facing reframing of a PR status. The vendor only cares about three
 * questions: is RCPL still reviewing, do I have work to do (upload proof), and
 * is the money in? Mirrors the web `vendor-pr-status.ts`.
 */
data class VendorPrView(
    val label: String,
    val tone: StatusTone,
    /** True only when the vendor has work to do (submit proof / invoice). */
    val actionable: Boolean,
) {
    companion object {
        fun of(status: PrStatus): VendorPrView = when (status) {
            PrStatus.DRAFT,
            PrStatus.PENDING_L1,
            PrStatus.PENDING_L2,
            PrStatus.CLARIFICATION,
            PrStatus.SLA_BREACHED,
            PrStatus.SHORT_CLOSE_PENDING ->
                VendorPrView(AppStrings.VPR_REVIEW, StatusTone.Info, false)

            PrStatus.APPROVED,
            PrStatus.PO_PENDING,
            PrStatus.PO_ENTERED ->
                VendorPrView(AppStrings.VPR_PO_CREATING, StatusTone.Info, false)

            PrStatus.L2_RELEASED ->
                VendorPrView(AppStrings.VPR_AWAITING_L4, StatusTone.Success, false)

            // Row-level fallback: L4-released PRs are "action needed" until the
            // detail confirms an invoice/proof has been submitted.
            PrStatus.L4_RELEASED ->
                VendorPrView(AppStrings.VPR_ACTION_NEEDED, StatusTone.Warning, true)

            PrStatus.INVOICING ->
                VendorPrView(AppStrings.VPR_WITH_FINANCE, StatusTone.Info, false)

            PrStatus.CLOSED,
            PrStatus.SHORT_CLOSED ->
                VendorPrView(AppStrings.VPR_PAID, StatusTone.Neutral, false)

            PrStatus.REJECTED ->
                VendorPrView(AppStrings.VPR_REJECTED, StatusTone.Danger, false)

            PrStatus.UNKNOWN ->
                VendorPrView(status.label, StatusTone.Neutral, false)
        }
    }
}

/** Filter buckets on the vendor PR list — matches the web VendorPRs page. */
enum class VendorPrFilter(val label: String) {
    ALL(AppStrings.VPR_FILTER_ALL),
    ACTION_NEEDED(AppStrings.VPR_FILTER_ACTION_NEEDED),
    IN_REVIEW(AppStrings.VPR_FILTER_IN_REVIEW),
    SUBMITTED(AppStrings.VPR_FILTER_SUBMITTED),
    PAID(AppStrings.VPR_FILTER_PAID);

    fun matches(status: PrStatus): Boolean {
        val view = VendorPrView.of(status)
        return when (this) {
            ALL -> true
            ACTION_NEEDED -> view.actionable
            IN_REVIEW -> !view.actionable &&
                (view.label == AppStrings.VPR_REVIEW ||
                    view.label == AppStrings.VPR_PO_CREATING ||
                    view.label == AppStrings.VPR_AWAITING_L4)
            SUBMITTED -> view.label == AppStrings.VPR_WITH_FINANCE
            PAID -> view.label == AppStrings.VPR_PAID
        }
    }
}
