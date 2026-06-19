package com.siteflow.atlas.prs.di

import com.siteflow.atlas.prs.data.PrApi
import com.siteflow.atlas.prs.data.PrRepository
import com.siteflow.atlas.prs.domain.PrListViewModel
import org.koin.dsl.module

val prsModule = module {
    single { PrApi(get()) }
    single { PrRepository(api = get()) }
    factory { PrListViewModel(scope = get(), repository = get()) }
}
