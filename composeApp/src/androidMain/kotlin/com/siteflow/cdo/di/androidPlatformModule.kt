package com.siteflow.cdo.di

import com.siteflow.cdo.core.data.auth.AndroidTokenStorage
import com.siteflow.cdo.core.data.auth.TokenStorage
import com.siteflow.cdo.core.data.networking.AndroidHttpClient
import com.siteflow.cdo.core.data.networking.client.HttpClientProvider
import com.siteflow.cdo.core.domain.LocationService
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidPlatformModule = module {

    // 🔑 THIS IS THE MISSING PIECE
    single<HttpClientProvider> { AndroidHttpClient() }

    single {
        LocationService(
            context = androidContext(),
            permissionHelper = get()
        )
    }

    single<TokenStorage> {
        AndroidTokenStorage(androidContext())
    }
}
