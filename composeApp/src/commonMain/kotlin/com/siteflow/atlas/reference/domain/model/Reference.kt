
package com.siteflow.atlas.reference.domain.model

/** Master/reference data used by the Raise PR form dropdowns. */

data class Category(val id: String, val name: String)

data class Brand(val id: String, val name: String, val categoryId: String)

data class Vendor(
    val id: String,
    val name: String,
    val sapCode: String?,
    val categoryIds: List<String>,
)

data class Activity(
    val id: String,
    val budgetType: String,   // ATL / BTL
    val nature: String,
) {
    /** e.g. "ATL · Creative Production — Film" */
    val label: String get() = listOf(budgetType, nature).filter { it.isNotBlank() }.joinToString(" · ")
}

data class Location(
    val id: String,
    val region: String,
    val state: String,
    val city: String,
) {
    val label: String get() = listOf(city, state).filter { it.isNotBlank() }.joinToString(", ")
}

/** A brand manager who can be selected as the L1 approver for a job, per brand. */
data class BrandManager(
    val id: String,
    val name: String,
    val email: String?,
    val budgetTypes: List<String>,
)
