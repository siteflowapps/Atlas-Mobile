package com.siteflow.atlas.brandmanager.di

import com.siteflow.atlas.brandmanager.data.BrandDashboardApi
import com.siteflow.atlas.brandmanager.data.BrandDashboardRepository
import com.siteflow.atlas.brandmanager.domain.BrandDashboardViewModel
import org.koin.dsl.module

val brandManagerModule = module {
    single { BrandDashboardApi(get()) }
    single { BrandDashboardRepository(api = get()) }
    factory { BrandDashboardViewModel(scope = get(), repository = get()) }
}
