package com.siteflow.atlas.core.data.auth

import platform.Foundation.NSUserDefaults

class IosTokenStorage : TokenStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun saveAccessToken(token: String)  { defaults.setObject(token, forKey = KEY_ACCESS_TOKEN)  }
    override suspend fun getAccessToken(): String?        = defaults.stringForKey(KEY_ACCESS_TOKEN)

    override suspend fun saveRefreshToken(token: String) { defaults.setObject(token, forKey = KEY_REFRESH_TOKEN) }
    override suspend fun getRefreshToken(): String?       = defaults.stringForKey(KEY_REFRESH_TOKEN)

    override suspend fun saveUserId(id: String)          { defaults.setObject(id,    forKey = KEY_USER_ID)       }
    override suspend fun getUserId(): String?             = defaults.stringForKey(KEY_USER_ID)

    override suspend fun saveUserRole(role: String)      { defaults.setObject(role,  forKey = KEY_USER_ROLE)     }
    override suspend fun getUserRole(): String?           = defaults.stringForKey(KEY_USER_ROLE)

    override fun saveEnvironment(key: String)            { defaults.setObject(key,   forKey = KEY_ENVIRONMENT)   }
    override fun getEnvironment(): String?                = defaults.stringForKey(KEY_ENVIRONMENT)

    override suspend fun clear() {
        defaults.removeObjectForKey(KEY_ACCESS_TOKEN)
        defaults.removeObjectForKey(KEY_REFRESH_TOKEN)
        defaults.removeObjectForKey(KEY_USER_ID)
        defaults.removeObjectForKey(KEY_USER_ROLE)
        // KEY_ENVIRONMENT intentionally NOT cleared — env choice persists across logout
    }

    companion object {
        private const val KEY_ACCESS_TOKEN  = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID       = "user_id"
        private const val KEY_USER_ROLE     = "user_role"
        private const val KEY_ENVIRONMENT   = "app_environment"
    }
}
