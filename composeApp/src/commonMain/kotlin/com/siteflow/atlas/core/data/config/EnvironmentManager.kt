package com.siteflow.atlas.core.data.config

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Singleton that tracks the active [AppEnvironment].
 * Loaded from persistent storage once at app start via [initialize].
 * [NetworkConfig.BASE_URL] reads from here at request time — no Ktor
 * client recreation needed when the environment switches.
 */
object EnvironmentManager {

    private val _currentEnv = MutableStateFlow(AppEnvironment.QA)
    val currentEnv: StateFlow<AppEnvironment> = _currentEnv.asStateFlow()

    fun initialize(saved: AppEnvironment) {
        _currentEnv.value = saved
    }

    fun switch(env: AppEnvironment, persist: (String) -> Unit) {
        _currentEnv.value = env
        persist(env.name)
    }

    val baseUrl: String get() = _currentEnv.value.baseUrl
}
