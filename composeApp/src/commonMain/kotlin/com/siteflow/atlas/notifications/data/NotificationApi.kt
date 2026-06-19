package com.siteflow.atlas.notifications.data

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.request.safeRequest
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.notifications.data.dto.NotificationListResponseDto
import com.siteflow.atlas.notifications.data.dto.UnreadCountResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class NotificationApi(private val client: HttpClient) {

    suspend fun getNotifications(): NetworkResult<NotificationListResponseDto, ApiError> =
        safeRequest<NotificationListResponseDto>(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.NOTIFICATIONS_IN_APP) }
        )

    suspend fun getUnreadCount(): NetworkResult<UnreadCountResponseDto, ApiError> =
        safeRequest<UnreadCountResponseDto>(
            block = { client.get(NetworkConfig.BASE_URL + AppConstants.Endpoints.NOTIFICATIONS_UNREAD) }
        )
}
