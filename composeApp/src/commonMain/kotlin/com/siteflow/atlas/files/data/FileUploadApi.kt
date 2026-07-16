package com.siteflow.atlas.files.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.core.domain.PickedFile
import com.siteflow.atlas.files.data.dto.FileUploadResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders

class FileUploadApi(private val client: HttpClient) {

    /** `POST /files/upload` — multipart, field `file`. Returns `{ fileId, ... }`. */
    suspend fun upload(file: PickedFile): NetworkResult<FileUploadResponseDto, ApiError> =
        safeRequest(
            block = {
                client.submitFormWithBinaryData(
                    url = NetworkConfig.BASE_URL + AppConstants.Endpoints.FILES_UPLOAD,
                    formData = formData {
                        append(
                            key = "file",
                            value = file.bytes,
                            headers = io.ktor.http.Headers.build {
                                append(HttpHeaders.ContentType, file.mimeType)
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "filename=\"${file.name}\"",
                                )
                            },
                        )
                    },
                ) {
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                }
            },
        )
}
