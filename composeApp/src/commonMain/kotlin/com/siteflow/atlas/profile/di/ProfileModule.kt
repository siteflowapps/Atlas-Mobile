package com.siteflow.atlas.profile.di

import com.siteflow.atlas.profile.data.ProfileApi
import com.siteflow.atlas.profile.data.ProfileRepository
import com.siteflow.atlas.profile.domain.ProfileViewModel
import org.koin.dsl.module

val profileModule = module {
    single { ProfileApi(get()) }
    single { ProfileRepository(api = get()) }
    factory { ProfileViewModel(scope = get(), repository = get(), authRepository = get()) }
}
