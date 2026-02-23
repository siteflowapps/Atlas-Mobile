package com.siteflow.cdo.core.navigation

import org.jetbrains.compose.resources.DrawableResource
import cdo.composeapp.generated.resources.Res
import cdo.composeapp.generated.resources.ic_email as ic_recce
import cdo.composeapp.generated.resources.ic_lock as ic_installation
import cdo.composeapp.generated.resources.ic_password as ic_profile

data class BottomTab(
    val destination: AppDestination,
    val title: String,
    val icon: DrawableResource
)

val BottomTabs = listOf(
    BottomTab(
        destination = AppDestination.Recce,
        title = "Recce",
        icon = Res.drawable.ic_recce
    ),
    BottomTab(
        destination = AppDestination.Installation,
        title = "Installation",
        icon = Res.drawable.ic_installation
    ),
    BottomTab(
        destination = AppDestination.Profile,
        title = "Profile",
        icon = Res.drawable.ic_profile
    )
)
