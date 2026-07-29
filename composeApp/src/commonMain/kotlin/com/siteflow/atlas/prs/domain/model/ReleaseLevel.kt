package com.siteflow.atlas.prs.domain.model

/**
 * Which PO release confirmation a role performs on a PR that has a PO entered.
 * Finance confirms the L2 release (`PO_ENTERED → L2_RELEASED`); Procurement
 * confirms the final L4 release (`L2_RELEASED → L4_RELEASED`).
 */
enum class ReleaseLevel { L2, L4 }
