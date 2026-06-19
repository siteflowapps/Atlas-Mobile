package com.siteflow.atlas.core

object AppConstants {

    object Network {
        // BASE_URL is no longer static — use NetworkConfig.BASE_URL which reads from EnvironmentManager
        // Environment-specific hosts live in AppEnvironment.kt
        const val TIMEOUT_MS = 30_000L
        const val MAX_RETRIES = 3
        const val RETRY_BACKOFF_MS = 500L
    }

    object Endpoints {
        const val LOGIN = "/auth/login"
        const val REFRESH_TOKEN = "/auth/refresh"

        // Base URL already includes "/api/v1" (see AppEnvironment.baseUrl).
        const val DASHBOARD              = "/dashboard"
        const val AUTH_ME                = "/auth/me"
        const val BUDGET_WALLET          = "/budget/wallet"
        const val PRS                    = "/prs"
        const val NOTIFICATIONS_IN_APP   = "/notifications/in-app"
        const val NOTIFICATIONS_UNREAD   = "/notifications/in-app/unread-count"
    }

    object HttpStatus {
        const val SUCCESS_START = 200
        const val SUCCESS_END = 299
        const val UNAUTHORIZED = 401
        const val TOO_MANY_REQUESTS = 429
    }

    object ErrorCode {
        const val NETWORK_ERROR = -100
        const val UNKNOWN_ERROR = -1
    }

    object Validation {
        const val PASSWORD_MIN_LENGTH = 6
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }

    object Storage {
        const val ACCESS_TOKEN = "access_token"
        const val REFRESH_TOKEN = "refresh_token"
        const val USER_ID = "user_id"
        const val IS_LOGGED_IN = "is_logged_in"
    }

    object Pagination {
        const val DEFAULT_PAGE_SIZE = 20
        const val FIRST_PAGE = 1
    }

    object DateFormat {
        const val DISPLAY_DATE = "dd MMM yyyy"
        const val DISPLAY_DATE_TIME = "dd MMM yyyy, HH:mm"
        const val API_DATE = "yyyy-MM-dd"
        const val API_DATE_TIME = "yyyy-MM-dd'T'HH:mm:ss'Z'"
    }
}