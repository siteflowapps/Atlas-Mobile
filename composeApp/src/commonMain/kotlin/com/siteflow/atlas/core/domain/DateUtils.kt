package com.siteflow.atlas.core.domain

/**
 * Pure-Kotlin (KMP-safe) date helpers for ISO-8601 timestamps returned by the
 * API (e.g. "2026-06-19T13:44:33.925678Z"). No kotlinx-datetime dependency —
 * we only need lightweight display formatting, so we parse the leading
 * `yyyy-MM-dd` by hand.
 */
object DateUtils {

    private val MONTHS = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
    )

    /** "2026-06-19T13:44:33Z" -> "19 Jun 2026". Falls back to the raw input. */
    fun isoToDisplayDate(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return try {
            val datePart = iso.substringBefore('T')          // 2026-06-19
            val (y, m, d) = datePart.split("-")
            val month = MONTHS.getOrElse(m.toInt() - 1) { m }
            "${d.toInt()} $month $y"
        } catch (e: Exception) {
            iso
        }
    }
}
