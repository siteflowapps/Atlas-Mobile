package com.siteflow.atlas.raisepr.data.dto

import kotlinx.serialization.Serializable

/** Request body for `POST /api/v1/jobs`. */
@Serializable
data class CreateJobRequest(
    val jobName: String,
    val jobDescription: String,
    val categoryId: String,
    val brandId: String,
    val budgetType: String,        // ATL / BTL (from the chosen activity)
    val activityId: String,
    val activityLabel: String,
    val vendorId: String,
    val brandManagerId: String,
    val locationIds: List<String>,
    val jobType: String,           // ARC / NON_ARC / AGREEMENT
)

@Serializable
data class CreateJobResponseDto(
    val success: Boolean = false,
    val data: CreatedJobDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class CreatedJobDto(
    val id: String = "",
    val ref: String = "",
    val status: String = "",
)
