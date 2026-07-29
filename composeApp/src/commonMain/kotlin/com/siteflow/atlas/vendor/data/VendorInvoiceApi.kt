package com.siteflow.atlas.vendor.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.domain.IdempotencyKey
import com.siteflow.atlas.vendor.data.dto.SubmitInvoiceRequest
import com.siteflow.atlas.vendor.data.dto.SubmitInvoiceResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class VendorInvoiceApi(private val client: HttpClient) {

    /** `POST /prs/{ref}/invoices` — vendor submits an invoice + proof against a released PR. */
    suspend fun submitInvoice(
        prRef: String,
        request: SubmitInvoiceRequest,
    ): NetworkResult<SubmitInvoiceResponseDto, ApiError> =
        safeRequest(
            block = {
                client.post(
                    NetworkConfig.BASE_URL + AppConstants.Endpoints.PRS +
                        "/" + prRef + AppConstants.Endpoints.PR_INVOICES_SUFFIX
                ) {
                    contentType(ContentType.Application.Json)
                    header(AppConstants.Headers.IDEMPOTENCY_KEY, IdempotencyKey.generate())
                    setBody(request)
                }
            },
        )
}
