package com.siteflow.atlas.notifications.domain.model

/** Tone of an activity/notification dot. */
enum class ActivityTone { Success, Warning, Info, Danger, Neutral }

/** An in-app notification (used as the Home "Recent Activity" feed). */
data class AppNotification(
    val id: String,
    val title: String,
    val at: String,
    val isRead: Boolean,
    val tone: ActivityTone,
)
