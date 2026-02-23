package com.siteflow.cdo.core.data.auth


import platform.Foundation.NSUserDefaults

class IosTokenStorage : TokenStorage {

    private val defaults = NSUserDefaults.standardUserDefaults

    override suspend fun saveAccessToken(token: String) {
        defaults.setObject(token, forKey = KEY_ACCESS_TOKEN)
    }

    override suspend fun getAccessToken(): String? =
        defaults.stringForKey(KEY_ACCESS_TOKEN)

    override suspend fun clear() {
        defaults.removeObjectForKey(KEY_ACCESS_TOKEN)
        // clearCampaignSelection() // TODO: Implement once core-ui is fixed
    }




    companion object {
        private const val KEY_ACCESS_TOKEN = "access_token"
    }
}
