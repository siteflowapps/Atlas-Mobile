package com.siteflow.atlas.login.di

import com.siteflow.atlas.login.data.LoginApi
import com.siteflow.atlas.login.data.LoginRepository
import org.koin.dsl.module

val loginModule = module {
    single { LoginApi(get()) }
    single { LoginRepository(api = get(), tokenStorage = get()) }
}
