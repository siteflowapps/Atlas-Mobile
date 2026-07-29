package com.siteflow.atlas.notifications.data.dto

import com.siteflow.atlas.notifications.domain.model.ActivityTone
import com.siteflow.atlas.notifications.domain.model.AppNotification
import kotlinx.serialization.Serializable

/** `GET /api/v1/notifications/in-app` — paged envelope. */
@Serializable
data class NotificationListResponseDto(
    val success: Boolean = false,
    val data: NotificationPageDto? = null,
    val error: String? = null,
    val errorCode: String? = null,
)

@Serializable
data class NotificationPageDto(
    val content: List<NotificationDto> = emptyList(),
)

@Serializable
data class NotificationDto(
    val id: String = "",
    val alertKey: String = "",
    val title: String = "",
    val body: String = "",
    val link: String? = null,
    val at: String = "",
    val readAt: String? = null,
)

/** `GET /api/v1/notifications/in-app/unread-count`. */
@Serializable
data class UnreadCountResponseDto(
    val success: Boolean = false,
    val data: UnreadCountDto? = null,
)

@Serializable
data class UnreadCountDto(val unread: Int = 0)

fun NotificationDto.toDomain(): AppNotification = AppNotification(
    id = id,
    title = title,
    at = at,
    isRead = readAt != null,
    tone = alertKey.toTone(),
)

/** Derive a tone from the alert key (e.g. INVOICE_APPROVED -> Success). */
private fun String.toTone(): ActivityTone {
    val k = uppercase()
    return when {
        "REJECT" in k -> ActivityTone.Danger
        "CLARIFICATION" in k || "PENDING" in k || "BREACH" in k -> ActivityTone.Warning
        "APPROVED" in k || "RELEASED" in k || "CLOSED" in k || "CONVERTED" in k -> ActivityTone.Success
        else -> ActivityTone.Info
    }
}
