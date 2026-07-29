package com.siteflow.atlas.procurement.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.savedstate.read
import com.siteflow.atlas.core.AppConstants
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomNavItem
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.notifications.data.NotificationRepository
import com.siteflow.atlas.notifications.presentation.NotificationScreen
import com.siteflow.atlas.prs.domain.model.ReleaseLevel
import com.siteflow.atlas.prs.presentation.PrDetailAction
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

private data class ProcurementTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

// Narrow role: the web Procurement sidebar is just L4 release + My PRs + PO tracker.
// Mobile keeps the two primary surfaces — the L4 release queue and PO tracker.
private fun procurementTabs(): List<ProcurementTab> = listOf(
    ProcurementTab(AppDestination.ProcRelease, AtlasBottomNavItem(AppStrings.NAV_RELEASES, Icons.Outlined.CheckCircle)),
    ProcurementTab(AppDestination.PoTracker, AtlasBottomNavItem(AppStrings.NAV_PO_TRACKER, Icons.Outlined.Search)),
)

/**
 * Post-login home surface for the PROCUREMENT role (L4 release). Mirrors
 * [com.siteflow.atlas.categorylead.presentation.CategoryLeadShell]: the L4 release
 * queue (`L2_RELEASED` PRs, via the shared [PrListScreen]) and the PO tracker,
 * with PR detail's release panel enabled at `L2_RELEASED`.
 */
@Composable
fun ProcurementShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
    notificationRepository: NotificationRepository = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = procurementTabs()
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = tabs.indexOfFirst { it.destination.route == currentRoute }.coerceAtLeast(0)

    val initials by produceState(initialValue = "") {
        val name = tokenStorage.getAccessToken()?.let { JwtUtils.extractName(it) }
        value = JwtUtils.initialsFromName(name)
    }

    val hasUnread by produceState(initialValue = false) {
        value = (notificationRepository.getUnreadCount() as? com.siteflow.atlas.core.data.networking.result.NetworkResult.Success)
            ?.data?.let { it > 0 } ?: false
    }

    val openPr: (String) -> Unit = { ref -> navController.navigate(AppDestination.PrDetail.route(ref)) }

    val switchTab: (String) -> Unit = { target ->
        if (target != currentRoute) {
            navController.navigate(target) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val isPrDetail = currentRoute?.startsWith(AppDestination.PrDetail.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val isNotifications = currentRoute == AppDestination.Notifications.route
    val hideChrome = isPrDetail || isProfile || isNotifications

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        if (!hideChrome) {
            AtlasTopBar(
                avatarInitials = initials,
                hasUnread = hasUnread,
                onBellClick = { navController.navigate(AppDestination.Notifications.route) },
                onAvatarClick = { navController.navigate(AppDestination.Profile.route) },
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.ProcRelease.route,
            ) {
                composable(AppDestination.ProcRelease.route) {
                    PrListScreen(
                        queue = AppConstants.QueryParam.QUEUE_APPROVALS,
                        statusFilter = PrStatus.PROCUREMENT_RELEASE_FILTER,
                        title = AppStrings.PROC_RELEASE_TITLE,
                        emptyMessage = AppStrings.PROC_RELEASE_EMPTY,
                        emptyDescription = AppStrings.PROC_RELEASE_EMPTY_SUB,
                        onOpenPr = openPr,
                    )
                }
                composable(AppDestination.PoTracker.route) {
                    PrListScreen(
                        poOnly = true,
                        emptyDescription = AppStrings.PO_TRACKER_EMPTY_SUB,
                        onOpenPr = openPr,
                    )
                }
                composable(AppDestination.Notifications.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.NOTIFICATIONS_TITLE, onBack = { navController.popBackStack() })
                        NotificationScreen(modifier = Modifier.fillMaxSize())
                    }
                }
                composable(AppDestination.Profile.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.NAV_PROFILE, onBack = { navController.popBackStack() })
                        ProfileScreen(onLoggedOut = onLogout)
                    }
                }
                composable(
                    route = AppDestination.PrDetail.route,
                    arguments = listOf(navArgument(AppDestination.PrDetail.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.PrDetail.ARG) }
                        .orEmpty()
                    PrDetailScreen(
                        prRef = ref,
                        onBack = { navController.popBackStack() },
                        // Procurement confirms the final L4 release at L2_RELEASED.
                        action = PrDetailAction.Release(PrStatus.L2_RELEASED, ReleaseLevel.L4),
                        onActionComplete = { navController.popBackStack() },
                    )
                }
            }
        }

        if (!hideChrome) {
            AtlasBottomBar(
                items = tabs.map { it.item },
                selectedIndex = selectedIndex,
                onSelect = { index -> switchTab(tabs[index].destination.route) },
            )
        }
    }
}
