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
        const val JOBS                   = "/jobs"
        const val JOB_QUOTE_SUFFIX       = "/quote"       // "$JOBS/{ref}/quote" — vendor submits quote
        const val FILES_UPLOAD           = "/files/upload" // multipart upload → { fileId }
        const val PRS                    = "/prs"
        const val INVOICES               = "/invoices"
        // Reference / master data (Raise PR form)
        const val CATEGORIES             = "/categories"
        const val BRANDS                 = "/brands"
        const val BRAND_MANAGERS_SUFFIX  = "/managers"   // "$BRANDS/{id}/managers"
        const val VENDORS                = "/vendors"
        const val ACTIVITIES             = "/activities"
        const val LOCATIONS              = "/locations"
        // PR detail sub-resources — appended to "$PRS/{ref}".
        const val PR_INVOICES_SUFFIX     = "/invoices"
        const val PR_SHORT_CLOSE_SUFFIX  = "/short-close/summary"
        // PR approval actions (Brand Manager L1) — appended to "$PRS/{ref}".
        const val PR_APPROVE_SUFFIX      = "/approve"            // POST { comment }
        const val PR_REJECT_SUFFIX       = "/reject"             // POST { reason }
        const val PR_CLARIFY_SUFFIX      = "/ask-clarification"  // POST { message } — "send back"
        const val NOTIFICATIONS_IN_APP   = "/notifications/in-app"
        const val NOTIFICATIONS_UNREAD   = "/notifications/in-app/unread-count"
    }

    /** Query-parameter names + well-known values for list endpoints. */
    object QueryParam {
        const val QUEUE = "queue"
        const val STATUS = "status"
        const val PAGE = "page"
        const val LIMIT = "limit"

        /** `/prs` queue scoped to the signed-in user's own PRs. */
        const val QUEUE_MINE = "mine"

        /** `/prs` queue scoped to PRs awaiting the signed-in approver (Brand Manager L1). */
        const val QUEUE_APPROVALS = "approvals"
    }

    object Headers {
        /** Required on all mutating (POST/PUT/PATCH) requests. */
        const val IDEMPOTENCY_KEY = "Idempotency-Key"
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