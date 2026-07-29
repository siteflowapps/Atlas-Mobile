package com.siteflow.atlas.jobs.di

import com.siteflow.atlas.jobs.data.JobApi
import com.siteflow.atlas.jobs.data.JobRepository
import com.siteflow.atlas.jobs.domain.JobActionViewModel
import com.siteflow.atlas.jobs.domain.JobDetailViewModel
import com.siteflow.atlas.jobs.domain.JobListViewModel
import org.koin.dsl.module

val jobsModule = module {
    single { JobApi(get()) }
    single { JobRepository(api = get()) }
    factory { JobListViewModel(scope = get(), repository = get()) }
    factory { JobDetailViewModel(scope = get(), repository = get()) }
    factory { JobActionViewModel(scope = get(), repository = get()) }
}
