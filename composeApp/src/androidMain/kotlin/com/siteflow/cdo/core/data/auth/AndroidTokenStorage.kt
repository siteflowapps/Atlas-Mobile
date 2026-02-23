package com.siteflow.cdo.core.data.auth

import android.content.Context

class AndroidTokenStorage(
    context: Context
) : TokenStorage {

    private val prefs = context.getSharedPreferences(
        "auth_prefs",
        Context.MODE_PRIVATE
    )

    override suspend fun saveAccessToken(token: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, token)
            .apply()
    }

    override suspend fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    override suspend fun clear() {
        prefs.edit().clear().apply()
    }



    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
    }
}
