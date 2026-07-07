package com.siteflow.atlas.raisepr.di

import com.siteflow.atlas.raisepr.data.RaisePrApi
import com.siteflow.atlas.raisepr.data.RaisePrRepository
import com.siteflow.atlas.raisepr.domain.RaisePrViewModel
import org.koin.dsl.module

val raisePrModule = module {
    single { RaisePrApi(get()) }
    single { RaisePrRepository(api = get()) }
    factory {
        RaisePrViewModel(
            scope = get(),
            referenceRepository = get(),
            budgetRepository = get(),
            raisePrRepository = get(),
        )
    }
}
