package com.siteflow.atlas.core.domain

/**
 * Pure-Kotlin (KMP-safe) currency helpers.
 *
 * [formatInr] formats a whole-rupee amount using the Indian digit-grouping
 * convention (last 3 digits, then groups of 2): e.g. 4280000 -> "₹42,80,000".
 */
object CurrencyUtils {

    private const val RUPEE = "₹"

    fun formatInr(amount: Long): String {
        if (amount < 0) return "-" + formatInr(-amount)

        val digits = amount.toString()
        if (digits.length <= 3) return "$RUPEE$digits"

        val last3 = digits.takeLast(3)
        var rest = digits.dropLast(3)

        val grouped = StringBuilder()
        while (rest.length > 2) {
            grouped.insert(0, "," + rest.takeLast(2))
            rest = rest.dropLast(2)
        }
        grouped.insert(0, rest)

        return "$RUPEE$grouped,$last3"
    }
}
