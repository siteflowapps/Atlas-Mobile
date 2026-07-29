package com.siteflow.atlas.files.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.PickedFile
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.files.data.dto.toDomain
import com.siteflow.atlas.files.domain.model.UploadedFile

class FileUploadRepository(private val api: FileUploadApi) {

    /** Uploads [file]; returns the assigned [UploadedFile] on success. */
    suspend fun upload(file: PickedFile): NetworkResult<UploadedFile, ApiError> {
        return when (val result = api.upload(file)) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(
                        dto.data.toDomain(
                            fallbackName = file.name,
                            fallbackMime = file.mimeType,
                            fallbackSize = file.sizeBytes,
                        )
                    )
                }
            }
        }
    }
}
