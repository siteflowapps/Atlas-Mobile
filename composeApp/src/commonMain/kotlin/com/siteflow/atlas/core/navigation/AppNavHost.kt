package com.siteflow.atlas.core.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.siteflow.atlas.core.domain.AppStartViewModel
import com.siteflow.atlas.core.domain.SessionEvent
import com.siteflow.atlas.core.domain.SessionManager
import com.siteflow.atlas.core.presentation.design.AppColors
// import com.siteflow.atlas.installation.presentation.InstallationScreen
// import com.siteflow.atlas.installation.presentation.InstallationTopAppBar
// import com.siteflow.atlas.installation.presentation.add.AddInstallationScreen
// import com.siteflow.atlas.installation.presentation.add.AddInstallationTopAppBar
// import com.siteflow.atlas.installation.presentation.report.InstallationReportScreen
// import com.siteflow.atlas.installation.presentation.report.InstallationReportTopAppBar
// import com.siteflow.atlas.campaign.presentation.SelectCampaignScreen
// import com.siteflow.atlas.campaign.presentation.SelectCampaignTopAppBar
import com.siteflow.atlas.login.presentation.LoginScreen
// import com.siteflow.atlas.profile.presentation.ProfileScreenRoute
// import com.siteflow.atlas.profile.presentation.ProfileTopAppBar
// import com.siteflow.atlas.recce.presentation.RecceScreen
// import com.siteflow.atlas.recce.presentation.RecceTopAppBar
// import com.siteflow.atlas.recce.presentation.add.AddRecceScreen
// import com.siteflow.atlas.recce.presentation.add.AddRecceTopAppBar
// import com.siteflow.atlas.recce.presentation.edit.ImageEditScreen
// import com.siteflow.atlas.recce.presentation.edit.ImageEditTopAppBar
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    viewModel: AppStartViewModel = koinInject()
) {
    val startDestination by viewModel.startDestination.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.resolveStartDestination()
    }

    // ⛔ DO NOT create NavHost until startDestination is known
    if (startDestination == null) return

    val navController = rememberNavController()

    // 🔐 Global 401 handler - Navigate to login on session expiry
    LaunchedEffect(Unit) {
        SessionManager.events.collectLatest { event ->
            when (event) {
                SessionEvent.SessionExpired -> {
                    navController.navigate(AppDestination.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    /* ---------------- VISIBILITY RULES ---------------- */

    val previousRoute = navController.previousBackStackEntry?.destination?.route
    val showTopBar = when (currentRoute) {
        AppDestination.Login.route -> false
        AppDestination.SelectCampaign.route -> previousRoute == AppDestination.Profile.route
        else -> true
    }

    val showBottomBar = when (currentRoute) {
        AppDestination.Recce.route,
        AppDestination.Installation.route,
        AppDestination.Profile.route -> true
        else -> false
    }

    AppScaffold(
        title = null,
        showTopBar = showTopBar,
        showBottomBar = showBottomBar,

        /* ---------------- TOP BAR ---------------- */
        topBar = {
            when (currentRoute) {
//                AppDestination.Recce.route -> RecceTopAppBar()
//
//                AppDestination.Installation.route -> InstallationTopAppBar()
//
//                AppDestination.InstallationReport.route -> InstallationReportTopAppBar(
//                    onBack = { navController.popBackStack() }
//                )
//
//                AppDestination.Profile.route -> ProfileTopAppBar(
//                    onBack = { navController.popBackStack() }
//                )
//
//                AppDestination.SelectCampaign.route -> {
//                    if (previousRoute == AppDestination.Profile.route) {
//                        SelectCampaignTopAppBar(
//                            onBack = { navController.popBackStack() }
//                        )
//                    }
//                }
//
//                AppDestination.AddRecce.route -> AddRecceTopAppBar(
//                    onBack = { navController.popBackStack() }
//                )
//
//                AppDestination.AddInstallation.route -> AddInstallationTopAppBar(
//                    onBack = { navController.popBackStack() }
//                )
//
//                AppDestination.EditRecceImage.route -> ImageEditTopAppBar(
//                    onBack = { navController.popBackStack() }
//                )
            }
        },

        /* ---------------- FAB ---------------- */
        floatingActionButton = {
//            if (currentRoute == AppDestination.Recce.route) {
//                FloatingActionButton(
//                    onClick = {
//                        // ✅ FAB = NEW Recce (no taskId)
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.remove<String>("recceTaskId")
//
//                        // 🔑 Signal fresh entry to reset form
//                        navController.navigate(AppDestination.AddRecce.route)
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("shouldResetAddRecce", true)
//                    },
//                    containerColor = AppColors.blueEB
//                ) {
//                    Icon(
//                        imageVector = Icons.Default.Add,
//                        contentDescription = "Add Recce",
//                        tint = Color.White
//                    )
//                }
//            }
        },

        /* ---------------- BOTTOM BAR ---------------- */
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(
                        color = AppColors.greyEB,
                        thickness = 1.dp
                    )
//                    BottomNavBar(navController)
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = modifier.padding(paddingValues)
        ) {
            /* ---------------- LOGIN ---------------- */
            composable(AppDestination.Login.route) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(AppDestination.SelectCampaign.route) {
                            popUpTo(AppDestination.Login.route) { inclusive = true }
                        }
                    }
                )
            }

            /* ---------------- SELECT CAMPAIGN ---------------- */
//            composable(AppDestination.SelectCampaign.route) {
//                SelectCampaignScreen(
//                    onContinue = {
//                        navController.navigate(AppDestination.Recce.route) {
//                            popUpTo(AppDestination.SelectCampaign.route) { inclusive = true }
//                        }
//                    }
//                )
//            }

            /* ---------------- RECCE LIST ---------------- */
//            composable(AppDestination.Recce.route) {
//                RecceScreen(
//                    onTaskOpen = { taskId ->
//                        // ✅ SAFE: store taskId
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("recceTaskId", taskId)
//
//                        // 🔑 Signal fresh entry to reset form
//                        navController.navigate(AppDestination.AddRecce.route)
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("shouldResetAddRecce", true)
//                    }
//                )
//            }

            /* ---------------- ADD / VIEW RECCE ---------------- */
//            composable(AppDestination.AddRecce.route) {
//
//                // 🔑 read edited image if coming back from editor
//                val editedImagePath =
//                    navController.currentBackStackEntry
//                        ?.savedStateHandle
//                        ?.remove<String>("finalImagePath")
//
//                // 🔑 Check if we should reset (fresh entry, not from image edit)
//                val shouldReset =
//                    navController.currentBackStackEntry
//                        ?.savedStateHandle
//                        ?.remove<Boolean>("shouldResetAddRecce") ?: false
//
//                AddRecceScreen(
//                    onSuccess = {
//                        navController.popBackStack()
//                    },
//                    onOpenImageEditor = { imagePath ->
//                        // pass image path to editor
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("imagePath", imagePath)
//
//                        navController.navigate(AppDestination.EditRecceImage.route)
//                    },
//                    onImageEdited = editedImagePath,
//                    shouldReset = shouldReset
//                )
//            }


            /* ---------------- INSTALLATION LIST ---------------- */
//            composable(AppDestination.Installation.route) {
//                InstallationScreen(
//                    onTaskOpen = { taskId, address ->
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("installationTaskId", taskId)
//
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("installationAddress", address)
//
//                        navController.navigate(AppDestination.AddInstallation.route)
//                    },
//                    onViewReportOpen = { taskId ->
//                        navController.currentBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("installationTaskId", taskId)
//
//                        navController.navigate(AppDestination.InstallationReport.route)
//                    }
//                )
//            }

            /* ---------------- ADD INSTALLATION ---------------- */
//            composable(AppDestination.AddInstallation.route) {
//                val taskId = navController.previousBackStackEntry
//                    ?.savedStateHandle
//                    ?.get<String>("installationTaskId")
//                    ?: return@composable
//
//                val address = navController.previousBackStackEntry
//                    ?.savedStateHandle
//                    ?.get<String>("installationAddress")
//                    ?: ""
//
//                AddInstallationScreen(
//                    taskId = taskId,
//                    prefilledAddress = address,
//                    onSuccess = { navController.popBackStack() }
//                )
//            }

            /* ---------------- PROFILE ---------------- */
//            composable(AppDestination.Profile.route) {
//                ProfileScreenRoute(
//                    onBack = { navController.popBackStack() },
//                    onChangeCampaign = {
//                        navController.navigate(AppDestination.SelectCampaign.route)
//                    },
//                    onSignOut = {
//                        navController.navigate(AppDestination.Login.route) {
//                            popUpTo(0) { inclusive = true }
//                        }
//                    }
//                )
//            }

            /* ---------------- INSTALLATION REPORT ---------------- */
//            composable(AppDestination.InstallationReport.route) {
//                val taskId = navController.previousBackStackEntry
//                    ?.savedStateHandle
//                    ?.get<String>("installationTaskId")
//                    ?: return@composable
//
//                InstallationReportScreen(
//                    taskId = taskId,
//                    onBack = { navController.popBackStack() }
//                )
//            }

            /* ---------------- EDIT RECCE IMAGE ---------------- */
//            composable(AppDestination.EditRecceImage.route) {
//                val imagePath = navController.previousBackStackEntry
//                    ?.savedStateHandle
//                    ?.get<String>("imagePath")
//                    ?: return@composable
//
//                ImageEditScreen(
//                    imagePath = imagePath,
//                    onDone = { finalImagePath ->
//                        navController.previousBackStackEntry
//                            ?.savedStateHandle
//                            ?.set("finalImagePath", finalImagePath)
//
//                        navController.popBackStack()
//                    }
//                )
//            }
        }
    }
}
