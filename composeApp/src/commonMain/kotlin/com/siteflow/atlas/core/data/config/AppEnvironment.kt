package com.siteflow.atlas.core.data.config

enum class AppEnvironment(
    val displayName: String,
    val apiHost: String,
    val badgeLabel: String,
) {
    QA(
        displayName  = "QA",
        apiHost      = "https://qa.atlas.siteflow.tech",
        badgeLabel   = "QA",
    ),
    PROD(
        displayName  = "Production",
        apiHost      = "https://api.atlas.siteflow.tech",
        badgeLabel   = "PROD",
    );

    val baseUrl: String get() = "$apiHost/api/v1"

    companion object {
        fun fromKey(key: String): AppEnvironment =
            entries.firstOrNull { it.name == key } ?: QA
    }
}
