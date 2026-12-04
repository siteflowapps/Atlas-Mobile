package com.siteflow.atlas.jobs.data.dto

import kotlinx.serialization.Serializable

/** `GET /api/v1/jobs/{ref}`. */
@Serializable
data class JobDetailResponseDto(
    val success: Boolean = false,
    val data: JobDetailDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class JobDetailDto(
    val id: String = "",
    val ref: String = "",
    val status: String = "",
    val jobType: String = "",
    val jobName: String = "",
    val jobDescription: String? = null,
    val category: String = "",
    val brand: String = "",
    val budgetType: String = "",
    val natureSubType: String? = null,
    val activityLabel: String = "",
    val vendor: JobVendorDto? = null,
    val locations: List<JobLocationDto> = emptyList(),
    val createdAt: String? = null,
    val sentToVendorAt: String? = null,
    val cancellation: JobCancellationDto? = null,
    val rejection: JobCancellationDto? = null,
    val convertedToPrRef: String? = null,
    val vendorSubmission: JobVendorSubmissionDto? = null,
)

@Serializable
data class JobVendorDto(
    val name: String = "",
    val sapCode: String? = null,
    val trade: String? = null,
)

@Serializable
data class JobLocationDto(
    val region: String = "",
    val state: String = "",
    val city: String = "",
    val pincode: String = "",
)

@Serializable
data class JobCancellationDto(
    val reason: String? = null,
    val at: String? = null,
)

@Serializable
data class JobVendorSubmissionDto(
    val quotedAmount: Double? = null,
    val notes: String? = null,
    val submittedAt: String? = null,
    val proformaInvoiceUrl: String? = null,
    val scopeBreakdownUrl: String? = null,
    val siteRecceUrls: List<String> = emptyList(),
)
