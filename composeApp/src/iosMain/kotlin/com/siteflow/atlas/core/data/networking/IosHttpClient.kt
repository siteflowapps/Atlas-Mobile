package com.siteflow.atlas.core.data.networking


import com.siteflow.atlas.core.data.networking.client.HttpClientProvider
import com.siteflow.atlas.core.data.networking.client.NetworkConfig
import io.ktor.client.*
import io.ktor.client.engine.darwin.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class IosHttpClient : HttpClientProvider {

    override fun create(): HttpClient =
        HttpClient(Darwin) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }

            install(HttpTimeout) {
                requestTimeoutMillis = NetworkConfig.TIMEOUT_MS
            }
        }
}
