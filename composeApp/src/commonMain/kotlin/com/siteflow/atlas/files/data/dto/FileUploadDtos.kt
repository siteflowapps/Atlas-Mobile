package com.siteflow.atlas.files.data.dto

import com.siteflow.atlas.files.domain.model.UploadedFile
import kotlinx.serialization.Serializable

/** Response for `POST /files/upload` — `ApiResponseFileUploadResponse`. */
@Serializable
data class FileUploadResponseDto(
    val success: Boolean = false,
    val data: FileUploadDataDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class FileUploadDataDto(
    val fileId: String,
    val fileName: String? = null,
    val mimeType: String? = null,
    val sizeBytes: Long? = null,
)

fun FileUploadDataDto.toDomain(fallbackName: String, fallbackMime: String, fallbackSize: Long) =
    UploadedFile(
        fileId = fileId,
        fileName = fileName ?: fallbackName,
        mimeType = mimeType ?: fallbackMime,
        sizeBytes = sizeBytes ?: fallbackSize,
    )
