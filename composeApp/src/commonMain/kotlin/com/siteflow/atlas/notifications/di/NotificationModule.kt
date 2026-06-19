package com.siteflow.atlas.notifications.di

import com.siteflow.atlas.notifications.data.NotificationApi
import com.siteflow.atlas.notifications.data.NotificationRepository
import org.koin.dsl.module

val notificationModule = module {
    single { NotificationApi(get()) }
    single { NotificationRepository(api = get()) }
}
