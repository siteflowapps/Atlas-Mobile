package com.siteflow.atlas.core.data.networking.client

import io.ktor.client.HttpClient

interface HttpClientProvider {
    fun create(): HttpClient
}

