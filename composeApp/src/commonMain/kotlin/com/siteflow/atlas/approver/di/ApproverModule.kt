package com.siteflow.atlas.approver.di

import com.siteflow.atlas.approver.data.ApproverDashboardApi
import com.siteflow.atlas.approver.data.ApproverDashboardRepository
import com.siteflow.atlas.approver.domain.ApproverDashboardViewModel
import org.koin.dsl.module

val approverModule = module {
    single { ApproverDashboardApi(get()) }
    single { ApproverDashboardRepository(api = get()) }
    factory { ApproverDashboardViewModel(scope = get(), repository = get()) }
}
