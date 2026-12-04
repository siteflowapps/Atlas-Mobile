package com.siteflow.atlas.di

import com.siteflow.atlas.core.data.auth.IosTokenStorage
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.IosHttpClient
import com.siteflow.atlas.core.data.networking.client.HttpClientProvider
import com.siteflow.atlas.core.domain.FilePicker
import com.siteflow.atlas.core.domain.ImagePicker
import com.siteflow.atlas.core.domain.LocationService
import org.koin.dsl.module

val iosPlatformModule = module {

    // 🔑 REQUIRED for networking
    single<HttpClientProvider> { IosHttpClient() }

    // Existing bindings
    single { LocationService() }
    single { ImagePicker() }
    single { FilePicker() }

    single<TokenStorage> {
        IosTokenStorage()
    }
}
