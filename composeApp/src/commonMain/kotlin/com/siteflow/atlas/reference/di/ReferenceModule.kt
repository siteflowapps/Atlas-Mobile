package com.siteflow.atlas.reference.di

import com.siteflow.atlas.reference.data.ReferenceApi
import com.siteflow.atlas.reference.data.ReferenceRepository
import org.koin.dsl.module

val referenceModule = module {
    single { ReferenceApi(get()) }
    single { ReferenceRepository(api = get()) }
}
