package com.siteflow.atlas.core.navigation

sealed class AppDestination(val route: String) {

    object Login : AppDestination("login")
    object SelectCampaign : AppDestination("select-campaign")
    object Recce : AppDestination("recce")
    object Installation : AppDestination("installation")
    object Profile : AppDestination("profile")

    // ── Home (ME) bottom-nav destinations ─────────────────
    object Home : AppDestination("home")
    object Jobs : AppDestination("jobs")
    object RaisePr : AppDestination("raise-pr")
    object MyPrs : AppDestination("my-prs")
    object PoTracker : AppDestination("po-tracker")
    object Budget : AppDestination("budget")

    /** PR / PO detail — `prRef` (e.g. "PR-2026-00008") passed on tap. */
    object PrDetail : AppDestination("pr-detail/{prRef}") {
        const val ARG = "prRef"
        const val PREFIX = "pr-detail/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    /** Job detail — `jobRef` (e.g. "JOB-2026-00016") passed on tap. */
    object JobDetail : AppDestination("job-detail/{jobRef}") {
        const val ARG = "jobRef"
        const val PREFIX = "job-detail/"
        fun route(ref: String) = "$PREFIX$ref"
    }

    object AddRecce : AppDestination("recce/add")
    object AddInstallation : AppDestination("installation/add")
    object InstallationReport : AppDestination("installation/report")
    object EditRecceImage : AppDestination("recce/image/edit")

}
