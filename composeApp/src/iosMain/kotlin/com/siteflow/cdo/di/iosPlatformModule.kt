package com.siteflow.cdo.di

import com.siteflow.cdo.core.data.auth.IosTokenStorage
import com.siteflow.cdo.core.data.auth.TokenStorage
import com.siteflow.cdo.core.data.networking.IosHttpClient
import com.siteflow.cdo.core.data.networking.client.HttpClientProvider
import com.siteflow.cdo.core.domain.ImagePicker
import com.siteflow.cdo.core.domain.LocationService
import org.koin.dsl.module

val iosPlatformModule = module {

    // 🔑 REQUIRED for networking
    single<HttpClientProvider> { IosHttpClient() }

    // Existing bindings
    single { LocationService() }
    single { ImagePicker() }

    single<TokenStorage> {
        IosTokenStorage()
    }
}
