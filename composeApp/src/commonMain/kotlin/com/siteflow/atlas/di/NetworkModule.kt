package com.siteflow.atlas.di

import com.siteflow.atlas.core.data.auth.AuthInterceptor
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.config.AppEnvironment
import com.siteflow.atlas.core.data.config.EnvironmentManager
import com.siteflow.atlas.core.data.networking.client.HttpClientProvider
import com.siteflow.atlas.core.domain.AuthRepository
import com.siteflow.atlas.core.domain.SessionManager
import com.siteflow.atlas.core.logger.ReceeLogger
import io.ktor.client.HttpClient
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders
import org.koin.dsl.module

private const val API_LOG_TAG = "ApiLog"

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

                // Logs every request/response (line, headers, body) to logcat
                // (Android Log.d) / NSLog (iOS) under the "ApiLog" tag. The
                // Authorization token value is masked so it never lands in logs.
                install(Logging) {
                    logger = object : Logger {
                        override fun log(message: String) {
                            ReceeLogger.d(API_LOG_TAG, message)
                        }
                    }
                    level = LogLevel.ALL
                    sanitizeHeader { header -> header == HttpHeaders.Authorization }
                }
            }
    }
}
