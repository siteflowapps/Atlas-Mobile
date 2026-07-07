package com.siteflow.atlas.profile.domain.model

/** Signed-in user profile from `/auth/me`. */
data class UserProfile(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val businessName: String,
    val businessCode: String,
    val reportsToId: String?,
    val reportsToName: String?,
    val reportsToRole: String?,
) {
    /** "MARKETING_EXECUTIVE" -> "Marketing Executive". */
    val roleLabel: String
        get() = role.split("_")
            .filter { it.isNotBlank() }
            .joinToString(" ") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }

    val initials: String
        get() {
            val parts = name.trim().split(" ").filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> ""
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
            }
        }
}
