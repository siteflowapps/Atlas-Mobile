package com.siteflow.atlas.core.navigation

sealed class AppDestination(val route: String) {

    object Login : AppDestination("login")
    object SelectCampaign : AppDestination("select-campaign")
    object Recce : AppDestination("recce")
    object Installation : AppDestination("installation")
    object Profile : AppDestination("profile")

    // ── Home (ME) bottom-nav destinations ─────────────────
    object Home : AppDestination("home")
    object MyPrs : AppDestination("my-prs")
    object PoTracker : AppDestination("po-tracker")
    object Budget : AppDestination("budget")
    object AddRecce : AppDestination("recce/add")
    object AddInstallation : AppDestination("installation/add")
    object InstallationReport : AppDestination("installation/report")
    object EditRecceImage : AppDestination("recce/image/edit")

}
