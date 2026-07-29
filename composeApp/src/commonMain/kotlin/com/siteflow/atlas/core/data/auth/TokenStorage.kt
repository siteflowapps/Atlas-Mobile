package com.siteflow.atlas.core.data.auth

interface TokenStorage {
    // ── Auth tokens ───────────────────────────────────────
    suspend fun saveAccessToken(token: String)
    suspend fun getAccessToken(): String?
    suspend fun saveRefreshToken(token: String)
    suspend fun getRefreshToken(): String?

    // ── User info ─────────────────────────────────────────
    suspend fun saveUserId(id: String)
    suspend fun getUserId(): String?
    suspend fun saveUserRole(role: String)
    suspend fun getUserRole(): String?

    // ── Environment (sync — survives logout) ──────────────
    fun saveEnvironment(key: String)
    fun getEnvironment(): String?

    suspend fun clear()
}
