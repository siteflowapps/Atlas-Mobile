package com.siteflow.atlas.jobs.domain.model

import com.siteflow.atlas.core.presentation.components.pill.StatusTone

/**
 * Job lifecycle status. Labels/tones mirror the web "My Jobs" pills
 * (Converted to PR, Ready to review, Quote rejected, Cancelled).
 * Unknown keys map to [UNKNOWN] so a new backend status renders safely.
 */
enum class JobStatus(val apiKey: String, val label: String, val tone: StatusTone) {
    DRAFT("DRAFT", "Draft", StatusTone.Neutral),
    AWAITING_VENDOR("AWAITING_VENDOR", "Awaiting vendor", StatusTone.Warning),
    SENT_TO_VENDOR("SENT_TO_VENDOR", "Sent to vendor", StatusTone.Info),
    VENDOR_SUBMITTED("VENDOR_SUBMITTED", "Ready to review", StatusTone.Success),
    CONVERTED("CONVERTED", "Converted to PR", StatusTone.Neutral),
    REJECTED("REJECTED", "Quote rejected", StatusTone.Danger),
    CANCELLED("CANCELLED", "Cancelled", StatusTone.Danger),
    UNKNOWN("", "Unknown", StatusTone.Neutral);

    companion object {
        fun fromKey(key: String): JobStatus = entries.firstOrNull { it.apiKey == key } ?: UNKNOWN
    }
}
