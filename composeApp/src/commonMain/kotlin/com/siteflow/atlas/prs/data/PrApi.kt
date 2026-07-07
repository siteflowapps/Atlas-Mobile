package com.siteflow.atlas.prs.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.prs.data.dto.PrListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class PrApi(private val client: HttpClient) {

    /**
     * `GET /api/v1/prs?queue={queue}&status={status}&page={page}&limit={limit}`.
     *
     * [queue] defaults to [AppConstants.QueryParam.QUEUE_MINE] (the signed-in
     * user's own PRs). [status] is an optional comma-separated server-side filter
     * (e.g. [PrStatus.MY_PRS_FILTER]); omitted when null. Pages are 0-indexed to
     * match the backend envelope.
     */
    suspend fun getPrs(
        queue: String = AppConstants.QueryParam.QUEUE_MINE,
        status: String? = null,
        page: Int = 0,
        limit: Int = AppConstants.Pagination.DEFAULT_PAGE_SIZE,
    ): NetworkResult<PrListResponseDto, ApiError> =
        safeRequest<PrListResponseDto>(
            block = {
                client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.PRS) {
                    parameter(AppConstants.QueryParam.QUEUE, queue)
                    status?.let { parameter(AppConstants.QueryParam.STATUS, it) }
                    parameter(AppConstants.QueryParam.PAGE, page)
                    parameter(AppConstants.QueryParam.LIMIT, limit)
                }
            }
        )
}
