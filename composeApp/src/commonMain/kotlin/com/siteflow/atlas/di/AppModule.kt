package com.siteflow.atlas.di

// import com.siteflow.atlas.di.campaignModule
// import com.siteflow.atlas.di.installationModule
import com.siteflow.atlas.login.di.loginModule
// import com.siteflow.atlas.di.profileModule
// import com.siteflow.atlas.di.recceModule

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
