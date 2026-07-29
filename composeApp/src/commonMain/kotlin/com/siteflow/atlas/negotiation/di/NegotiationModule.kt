package com.siteflow.atlas.negotiation.di

import com.siteflow.atlas.negotiation.data.NegotiationApi
import com.siteflow.atlas.negotiation.data.NegotiationRepository
import com.siteflow.atlas.negotiation.domain.NegotiationActionViewModel
import com.siteflow.atlas.negotiation.domain.NegotiationJobsViewModel
import org.koin.dsl.module

val negotiationModule = module {
    single { NegotiationApi(get()) }
    // Reuses the jobs feature's JobRepository to hydrate each ref.
    single { NegotiationRepository(api = get(), jobRepository = get()) }
    factory { NegotiationJobsViewModel(scope = get(), repository = get()) }
    factory { NegotiationActionViewModel(scope = get(), repository = get(), uploadRepository = get()) }
}
