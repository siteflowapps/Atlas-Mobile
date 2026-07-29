package com.siteflow.atlas.finance.di

import com.siteflow.atlas.finance.data.FinanceDashboardApi
import com.siteflow.atlas.finance.data.FinanceDashboardRepository
import com.siteflow.atlas.finance.domain.FinanceDashboardViewModel
import org.koin.dsl.module

val financeModule = module {
    single { FinanceDashboardApi(get()) }
    single { FinanceDashboardRepository(api = get()) }
    factory { FinanceDashboardViewModel(scope = get(), repository = get()) }
}
