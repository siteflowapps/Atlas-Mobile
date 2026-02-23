package com.siteflow.cdo.di

import com.siteflow.cdo.core.data.auth.AuthInterceptor
import com.siteflow.cdo.core.data.networking.client.HttpClientProvider
import com.siteflow.cdo.core.domain.AuthRepository
import com.siteflow.cdo.core.domain.SessionManager
import io.ktor.client.HttpClient
import org.koin.dsl.module

val networkModule = module {

    single { AuthInterceptor(get()) }
    single { 
        AuthRepository(get()).also { authRepo ->
            // Initialize SessionManager with AuthRepository
            SessionManager.initialize(authRepo)
        }
    }

    single<HttpClient> {
        get<HttpClientProvider>()
            .create()
            .config {
                // 🔐 Bearer token auto-attach
                install(get<AuthInterceptor>().plugin)
            }
    }
}
