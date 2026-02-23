package com.siteflow.cdo.di


import com.siteflow.cdo.login.domain.LoginViewModel
import org.koin.dsl.module

val viewModelModule = module {
    factory { LoginViewModel(get(), get(), authRepository = get()) }


}
