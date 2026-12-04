package com.siteflow.atlas.prs.domain.model

/** A single page of `/prs` results plus the pagination metadata the list needs. */
data class PrPage(
    val items: List<PrSummary>,
    val page: Int,
    val totalPages: Int,
    val totalElements: Int,
    val isLastPage: Boolean,
)