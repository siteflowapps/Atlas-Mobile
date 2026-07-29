package com.siteflow.atlas.login.data

import com.siteflow.atlas.login.data.dto.UserRole

data class QaUser(
    val name: String,
    val email: String,
    val role: UserRole,
)

/** Universal QA password — matches Atlas-Frontend MOCK_PASSWORD. */
const val QA_PASSWORD = "atlas123"

/**
 * Mobile-allowed QA users only.
 * Roles excluded from mobile (CMO, CFO, SYSTEM_ADMIN, BUSINESS_ADMIN) are omitted.
 */
val QA_USERS = listOf(
    QaUser("Riya Kapoor",           "me@rcpl.in",           UserRole.MARKETING_EXECUTIVE),
    QaUser("Vikram K.",             "bm@rcpl.in",           UserRole.BRAND_MANAGER),
    QaUser("Anita Sharma",          "cl@rcpl.in",           UserRole.CATEGORY_LEAD),
    QaUser("Ramesh Patel",          "po@rcpl.in",           UserRole.PO_CREATION),
    QaUser("Neha Rao",              "neg@rcpl.in",          UserRole.PROCUREMENT_NEGOTIATION),
    QaUser("Kavita Iyer",           "procurement@rcpl.in",  UserRole.PROCUREMENT_PO_RELEASE),
    QaUser("Amarjeet M.",           "finance@rcpl.in",      UserRole.FINANCE),
    QaUser("MediaCraft Vendor Desk","vendor@rcpl.in",       UserRole.VENDOR),
)
