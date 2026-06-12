package com.siteflow.atlas.core.data.auth

import android.content.Context

class AndroidTokenStorage(context: Context) : TokenStorage {

    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    override suspend fun saveAccessToken(token: String)  { prefs.edit().putString(KEY_ACCESS_TOKEN,  token).apply() }
    override suspend fun getAccessToken(): String?        = prefs.getString(KEY_ACCESS_TOKEN, null)

    override suspend fun saveRefreshToken(token: String) { prefs.edit().putString(KEY_REFRESH_TOKEN, token).apply() }
    override suspend fun getRefreshToken(): String?       = prefs.getString(KEY_REFRESH_TOKEN, null)

    override suspend fun saveUserId(id: String)          { prefs.edit().putString(KEY_USER_ID,       id).apply() }
    override suspend fun getUserId(): String?             = prefs.getString(KEY_USER_ID, null)

    override suspend fun saveUserRole(role: String)      { prefs.edit().putString(KEY_USER_ROLE,     role).apply() }
    override suspend fun getUserRole(): String?           = prefs.getString(KEY_USER_ROLE, null)

    override fun saveEnvironment(key: String)            { prefs.edit().putString(KEY_ENVIRONMENT,   key).apply() }
    override fun getEnvironment(): String?                = prefs.getString(KEY_ENVIRONMENT, null)

    override suspend fun clear() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_ROLE)
            // KEY_ENVIRONMENT intentionally NOT cleared — env choice persists across logout
            .apply()
    }

    companion object {
        private const val KEY_ACCESS_TOKEN  = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID       = "user_id"
        private const val KEY_USER_ROLE     = "user_role"
        private const val KEY_ENVIRONMENT   = "app_environment"
    }
}
