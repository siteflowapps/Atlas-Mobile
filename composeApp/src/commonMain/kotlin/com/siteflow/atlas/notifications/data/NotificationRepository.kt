package com.siteflow.atlas.notifications.data

import com.siteflow.atlas.core.data.networking.error.ApiError
import com.siteflow.atlas.core.data.networking.result.NetworkResult
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.notifications.data.dto.toDomain
import com.siteflow.atlas.notifications.domain.model.AppNotification

class NotificationRepository(private val api: NotificationApi) {

    suspend fun getNotifications(): NetworkResult<List<AppNotification>, ApiError> {
        return when (val result = api.getNotifications()) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> {
                val dto = result.data
                if (!dto.success || dto.data == null) {
                    NetworkResult.Error(
                        ApiError(-1, dto.error ?: dto.errorCode ?: AppStrings.ERROR_GENERIC)
                    )
                } else {
                    NetworkResult.Success(dto.data.content.map { it.toDomain() })
                }
            }
        }
    }

    suspend fun getUnreadCount(): NetworkResult<Int, ApiError> {
        return when (val result = api.getUnreadCount()) {
            is NetworkResult.Error -> result
            is NetworkResult.Success -> NetworkResult.Success(result.data.data?.unread ?: 0)
        }
    }
}
