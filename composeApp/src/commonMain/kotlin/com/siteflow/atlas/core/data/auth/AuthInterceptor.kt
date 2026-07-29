package com.siteflow.atlas.core.data.auth

import io.ktor.client.plugins.api.*
import io.ktor.client.request.*
import io.ktor.http.*

class AuthInterceptor(
    private val tokenStorage: TokenStorage
) {

    val plugin = createClientPlugin("AuthInterceptor") {

        onRequest { request, _ ->
            tokenStorage.getAccessToken()?.let { token ->
                request.headers.append(
                    HttpHeaders.Authorization,
                    "Bearer $token"
                )
            }
        }
    }
}
