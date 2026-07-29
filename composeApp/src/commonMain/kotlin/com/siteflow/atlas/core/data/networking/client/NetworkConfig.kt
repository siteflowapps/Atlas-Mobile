package com.siteflow.atlas.core.data.networking.client

import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.config.EnvironmentManager

object NetworkConfig {
    /** Reads from EnvironmentManager at request time — no client recreation needed on env switch. */
    val BASE_URL: String get() = EnvironmentManager.baseUrl
    val TIMEOUT_MS get() = AppConstants.Network.TIMEOUT_MS
}
