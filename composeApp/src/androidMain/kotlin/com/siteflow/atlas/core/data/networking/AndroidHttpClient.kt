package com.siteflow.atlas.core.data.networking


import com.siteflow.atlas.core.data.networking.client.HttpClientProvider
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class AndroidHttpClient : HttpClientProvider {

    override fun create(): HttpClient =
        HttpClient(OkHttp) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }

            install(HttpTimeout) {
                requestTimeoutMillis = NetworkConfig.TIMEOUT_MS
            }
        }
}
