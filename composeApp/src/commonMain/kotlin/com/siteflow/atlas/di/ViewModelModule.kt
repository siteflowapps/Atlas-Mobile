package com.siteflow.atlas.di


import com.siteflow.atlas.login.domain.LoginViewModel
import org.koin.dsl.module

val viewModelModule = module {
    factory { LoginViewModel(get(), get(), authRepository = get()) }


}
