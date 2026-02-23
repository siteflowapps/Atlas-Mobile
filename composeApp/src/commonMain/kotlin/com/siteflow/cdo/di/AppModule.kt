package com.siteflow.cdo.di

// import com.siteflow.cdo.di.campaignModule
// import com.siteflow.cdo.di.installationModule
import com.siteflow.cdo.login.di.loginModule
// import com.siteflow.cdo.di.profileModule
// import com.siteflow.cdo.di.recceModule

val appModules = listOf(
    coroutineModule,
    viewModelModule,
    loginModule,
//    campaignModule,
//    recceModule,
//    installationModule,
//    profileModule,
    networkModule
)
