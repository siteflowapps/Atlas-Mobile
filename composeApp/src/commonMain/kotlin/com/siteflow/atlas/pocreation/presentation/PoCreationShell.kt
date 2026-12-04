package com.siteflow.atlas.pocreation.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Inbox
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
import com.siteflow.atlas.prs.presentation.PrDetailAction
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

private data class PoCreationTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

// The web PO Creation sidebar is PO entry queue + PO tracker + All PRs. Mobile keeps
// the two action surfaces: the PO entry queue and the PO tracker look-up.
private fun poCreationTabs(): List<PoCreationTab> = listOf(
    PoCreationTab(AppDestination.PoQueue, AtlasBottomNavItem(AppStrings.NAV_PO_QUEUE, Icons.Outlined.Inbox)),
    PoCreationTab(AppDestination.PoTracker, AtlasBottomNavItem(AppStrings.NAV_PO_TRACKER, Icons.Outlined.Search)),
)

/**
 * Post-login home surface for the PO_CREATION role. The PO entry queue lists
 * approved PRs awaiting a PO number (`PO_PENDING`, via the shared [PrListScreen]);
 * PR detail shows the PO-number entry panel at that status. Mirrors
 * [com.siteflow.atlas.categorylead.presentation.CategoryLeadShell].
 */
@Composable
fun PoCreationShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
    notificationRepository: NotificationRepository = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = poCreationTabs()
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
                startDestination = AppDestination.PoQueue.route,
            ) {
                composable(AppDestination.PoQueue.route) {
                    PrListScreen(
                        queue = AppConstants.QueryParam.QUEUE_APPROVALS,
                        statusFilter = PrStatus.PO_CREATION_FILTER,
                        title = AppStrings.PO_QUEUE_TITLE,
                        emptyMessage = AppStrings.PO_QUEUE_EMPTY,
                        emptyDescription = AppStrings.PO_QUEUE_EMPTY_SUB,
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
                        // PO Creation records the SAP PO number at PO_PENDING.
                        action = PrDetailAction.EnterPo(PrStatus.PO_PENDING),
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
