package com.siteflow.atlas.core.presentation

object AppStrings {

    // ── App ───────────────────────────────────────────────
    const val APP_NAME     = "Atlas"
    const val APP_SUBTITLE = "SITEFLOW · FIELD OPERATIONS"
    const val APP_VERSION  = "v1.0"

    // ── Login ─────────────────────────────────────────────
    const val LOGIN_TITLE                = "Welcome Back"
    const val LOGIN_HEADING              = "Sign in to continue."
    const val LOGIN_SUBTITLE             = "Sign in to your account"
    const val LOGIN_DESCRIPTION          = "Use your account to access Atlas."
    const val LOGIN_EMAIL_LABEL          = "Email"
    const val LOGIN_EMAIL_PLACEHOLDER    = "Enter your email"
    const val LOGIN_EMAIL_VALID          = "Valid email address"
    const val LOGIN_EMAIL_INVALID        = "Please enter a valid email address"
    const val LOGIN_PASSWORD_LABEL       = "Password"
    const val LOGIN_PASSWORD_PLACEHOLDER = "Enter your password"
    const val LOGIN_PASSWORD_SHOW        = "Show password"
    const val LOGIN_PASSWORD_HIDE        = "Hide password"
    const val LOGIN_FORGOT_PASSWORD      = "Forgot Password?"
    const val LOGIN_BUTTON               = "Sign In"
    const val LOGIN_ROLE_NOT_PERMITTED   = "This account is not permitted on the mobile app"
    const val LOGIN_FAILED               = "Login failed. Please try again."

    // ── Bottom Navigation ─────────────────────────────────
    const val NAV_RECCE        = "Recce"
    const val NAV_INSTALLATION = "Installation"
    const val NAV_PROFILE      = "Profile"
    const val NAV_HOME         = "Home"
    const val NAV_MY_PRS       = "My PRs"
    const val NAV_PO_TRACKER   = "PO Tracker"
    const val NAV_BUDGET       = "Budget"

    // ── Dashboard (ME — Home) ─────────────────────────────
    const val DASH_GREETING_PREFIX = "Welcome back"

    const val DASH_JOBS_TITLE          = "My Jobs"
    const val DASH_JOBS_AWAITING_VENDOR = "Awaiting vendor"
    const val DASH_JOBS_READY_REVIEW    = "Ready to review"
    const val DASH_JOBS_CONVERTED       = "Converted"

    const val DASH_PRS_TITLE      = "My PRs"
    const val DASH_PRS_BY_STATUS  = "By status"
    const val DASH_PRS_OPEN       = "Open"
    const val DASH_PRS_TOTAL      = "Total"

    // Quick actions (static navigation — not data-backed)
    const val DASH_ACTION_RAISE_PR        = "Raise PR"
    const val DASH_ACTION_RAISE_PR_SUB    = "New requisition"
    const val DASH_ACTION_SUBMIT_INVOICE     = "Submit Invoice"
    const val DASH_ACTION_SUBMIT_INVOICE_SUB = "Against a released PO"

    const val DASH_EMPTY_PRS = "No PRs yet"

    const val DASH_SPEND_TITLE      = "MY BUDGET"
    const val DASH_AVAILABLE        = "Available"
    const val DASH_SANCTIONED       = "Sanctioned"
    const val DASH_LEGEND_COMMITTED = "Committed"
    const val DASH_LEGEND_ACTUALS   = "Actuals"
    const val DASH_LEGEND_AVAILABLE = "Available"
    const val DASH_RECENT_ACTIVITY  = "Recent Activity"

    // ── Budget screen ─────────────────────────────────────
    const val BUDGET_TITLE          = "Budget Wallet"
    const val BUDGET_FY             = "FY"
    const val BUDGET_COMMITTED      = "Committed"
    const val BUDGET_ACTUALS        = "Actuals"
    const val BUDGET_AVAILABLE      = "Available"
    const val BUDGET_SANCTIONED     = "Sanctioned"
    const val BUDGET_MONTHLY        = "Monthly breakup"

    // ── PRs screen ────────────────────────────────────────
    const val PRS_TITLE        = "My PRs"
    const val PRS_EMPTY        = "No purchase requests yet"
    const val PO_TRACKER_TITLE = "PO Tracker"
    const val PO_TRACKER_EMPTY = "No POs in progress"

    // ── Profile screen ────────────────────────────────────
    const val PROFILE_TITLE     = "Profile"
    const val PROFILE_ROLE      = "Role"
    const val PROFILE_EMAIL     = "Email"
    const val PROFILE_BUSINESS  = "Business"
    const val PROFILE_REPORTS_TO = "Reports to"
    const val PROFILE_LOGOUT    = "Log out"

    // Coming-soon placeholder tabs
    const val COMING_SOON_TITLE = "Coming soon"
    const val COMING_SOON_DESC  = "This section is not available yet."

    // ── Common Field Labels ───────────────────────────────
    const val FIELD_NAME        = "Name"
    const val FIELD_EMAIL       = "Email"
    const val FIELD_PHONE       = "Phone"
    const val FIELD_PASSWORD    = "Password"
    const val FIELD_SEARCH      = "Search"
    const val FIELD_DESCRIPTION = "Description"
    const val FIELD_REMARKS     = "Remarks"
    const val FIELD_DATE        = "Date"
    const val FIELD_LOCATION    = "Location"

    // ── Common Placeholders ───────────────────────────────
    const val PLACEHOLDER_NAME        = "Enter name"
    const val PLACEHOLDER_EMAIL       = "Enter email address"
    const val PLACEHOLDER_PHONE       = "Enter phone number"
    const val PLACEHOLDER_PASSWORD    = "Enter password"
    const val PLACEHOLDER_SEARCH      = "Search..."
    const val PLACEHOLDER_DESCRIPTION = "Enter description"
    const val PLACEHOLDER_REMARKS     = "Add remarks"
    const val PLACEHOLDER_DATE        = "DD / MM / YYYY"
    const val PLACEHOLDER_LOCATION    = "Enter location"

    // ── Validation Errors ─────────────────────────────────
    const val ERROR_REQUIRED        = "This field is required"
    const val ERROR_INVALID_EMAIL   = "Please enter a valid email address"
    const val ERROR_INVALID_PHONE   = "Please enter a valid phone number"
    const val ERROR_INVALID_FORMAT  = "Invalid format"
    const val ERROR_TOO_SHORT       = "Too short"
    const val ERROR_TOO_LONG        = "Too long"
    const val ERROR_PASSWORDS_MATCH = "Passwords do not match"
    const val ERROR_GENERIC         = "Something went wrong. Please try again."
    const val ERROR_NO_INTERNET     = "No internet connection"
    const val ERROR_SESSION_EXPIRED = "Session expired. Please log in again."

    // ── Common Buttons ────────────────────────────────────
    const val BTN_SAVE      = "Save"
    const val BTN_CANCEL    = "Cancel"
    const val BTN_CONFIRM   = "Confirm"
    const val BTN_DELETE    = "Delete"
    const val BTN_RETRY     = "Retry"
    const val BTN_SUBMIT    = "Submit"
    const val BTN_CONTINUE  = "Continue"
    const val BTN_BACK      = "Back"
    const val BTN_DONE      = "Done"
    const val BTN_ADD       = "Add"
    const val BTN_EDIT      = "Edit"

    // ── Common States ─────────────────────────────────────
    const val STATE_LOADING  = "Loading..."
    const val STATE_NO_DATA  = "No data found"
    const val STATE_SUCCESS  = "Done!"
}
