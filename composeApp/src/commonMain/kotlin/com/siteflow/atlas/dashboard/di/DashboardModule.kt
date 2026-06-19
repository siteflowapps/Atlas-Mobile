package com.siteflow.atlas.dashboard.di

import com.siteflow.atlas.dashboard.data.DashboardApi
import com.siteflow.atlas.dashboard.data.DashboardRepository
import com.siteflow.atlas.dashboard.domain.DashboardViewModel
import org.koin.dsl.module

val dashboardModule = module {
    single { DashboardApi(get()) }
    single { DashboardRepository(api = get()) }
    factory {
        DashboardViewModel(
            scope = get(),
            dashboardRepository = get(),
            budgetRepository = get(),
            notificationRepository = get(),
        )
    }
}
