package com.siteflow.atlas.di

import com.siteflow.atlas.core.data.auth.AuthInterceptor
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.config.AppEnvironment
import com.siteflow.atlas.core.data.config.EnvironmentManager
import com.siteflow.atlas.core.data.networking.client.HttpClientProvider
import com.siteflow.atlas.core.domain.AuthRepository
import com.siteflow.atlas.core.domain.SessionManager
import io.ktor.client.HttpClient
import org.koin.dsl.module

val networkModule = module {

    single { AuthInterceptor(get()) }

    single {
        // Restore saved environment before any network call is made
        val tokenStorage = get<TokenStorage>()
        val savedEnv = AppEnvironment.fromKey(tokenStorage.getEnvironment() ?: "")
        EnvironmentManager.initialize(savedEnv)

        AuthRepository(get()).also { authRepo ->
            SessionManager.initialize(authRepo)
        }
    }

    single<HttpClient> {
        get<HttpClientProvider>()
            .create()
            .config {
                install(get<AuthInterceptor>().plugin)
            }
    }
}
