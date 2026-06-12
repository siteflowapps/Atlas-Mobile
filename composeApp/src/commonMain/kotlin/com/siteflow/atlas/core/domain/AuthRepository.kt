package com.siteflow.atlas.core.domain

import com.siteflow.atlas.core.data.auth.TokenStorage

class AuthRepository(
    private val tokenStorage: TokenStorage
) {

    suspend fun saveAccessToken(token: String) {
        tokenStorage.saveAccessToken(token)
    }

    suspend fun logout() {
        tokenStorage.clear()
    }

    suspend fun getAccessToken(): String? {
        return tokenStorage.getAccessToken()
    }

    suspend fun isLoggedIn(): Boolean {
        return tokenStorage.getAccessToken() != null
    }
}