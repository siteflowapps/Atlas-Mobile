package com.siteflow.atlas.brandmanager.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.siteflow.atlas.approver.presentation.ApproverDashboardScreen
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.domain.model.PrStatus
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomNavItem
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.budget.presentation.BudgetScreen
import com.siteflow.atlas.notifications.data.NotificationRepository
import com.siteflow.atlas.notifications.presentation.NotificationScreen
import com.siteflow.atlas.prs.presentation.PrDetailAction
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

/** Pairs a Brand Manager bottom-nav item with its destination. */
private data class BrandManagerTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

// Primary nav mirrors the web BM sidebar's top section (Home/Approvals/My PRs).
// The web "View" group (Budget wallet, PO tracker, Invoices) is reached from the
// Dashboard's View cards instead, and Notifications from the top-bar bell.
private fun brandManagerTabs(): List<BrandManagerTab> = listOf(
    BrandManagerTab(AppDestination.BrandDashboard, AtlasBottomNavItem(AppStrings.NAV_DASHBOARD, Icons.Outlined.Dashboard)),
    BrandManagerTab(AppDestination.BrandApprovals, AtlasBottomNavItem(AppStrings.NAV_APPROVALS, Icons.Outlined.FactCheck)),
    BrandManagerTab(AppDestination.BrandPrs, AtlasBottomNavItem(AppStrings.NAV_BRAND_PRS, Icons.Outlined.Description)),
)

/**
 * Post-login home surface for the BRAND_MANAGER role: shared [AtlasTopBar], a
 * nested [NavHost] for the Approvals / Brand PRs / PO Tracker tabs, and
 * [AtlasBottomBar]. The approval queue and Brand PRs both reuse [PrListScreen]
 * (via [BrandManagerPrsScreen]); PR detail reuses the shared [PrDetailScreen]
 * with the L1 approve / send-back / reject panel enabled. Mirrors
 * [com.siteflow.atlas.vendor.presentation.VendorShell].
 */
@Composable
fun BrandManagerShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
    notificationRepository: NotificationRepository = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = brandManagerTabs()
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = tabs.indexOfFirst { it.destination.route == currentRoute }.coerceAtLeast(0)

    val initials by produceState(initialValue = "") {
        val name = tokenStorage.getAccessToken()?.let { JwtUtils.extractName(it) }
        value = JwtUtils.initialsFromName(name)
    }

    // Bell dot: best-effort unread count (0 on any failure).
    val hasUnread by produceState(initialValue = false) {
        value = (notificationRepository.getUnreadCount() as? com.siteflow.atlas.core.data.networking.result.NetworkResult.Success)
            ?.data?.let { it > 0 } ?: false
    }

    val openPr: (String) -> Unit = { ref -> navController.navigate(AppDestination.PrDetail.route(ref)) }

    // Switch to a top-level tab (used by both the bottom bar and the dashboard quick-nav cards).
    val switchTab: (String) -> Unit = { target ->
        if (target != currentRoute) {
            navController.navigate(target) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    // Pushed (non-tab) screens render their own back bar and cover the app chrome.
    // The web "View" items (Budget wallet, PO tracker, Invoices) are pushed from
    // the Dashboard rather than being bottom tabs.
    val isPrDetail = currentRoute?.startsWith(AppDestination.PrDetail.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val isNotifications = currentRoute == AppDestination.Notifications.route
    val isViewScreen = currentRoute == AppDestination.PoTracker.route ||
        currentRoute == AppDestination.Budget.route
    val hideChrome = isPrDetail || isProfile || isNotifications || isViewScreen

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
                startDestination = AppDestination.BrandDashboard.route,
            ) {
                composable(AppDestination.BrandDashboard.route) {
                    ApproverDashboardScreen(
                        title = AppStrings.BM_DASH_TITLE,
                        modifier = Modifier.fillMaxSize(),
                        onOpenApprovals = { switchTab(AppDestination.BrandApprovals.route) },
                        onOpenPurchaseRequests = { switchTab(AppDestination.BrandPrs.route) },
                        onOpenPurchaseOrders = { navController.navigate(AppDestination.PoTracker.route) },
                        onOpenBudget = { navController.navigate(AppDestination.Budget.route) },
                    )
                }
                composable(AppDestination.BrandApprovals.route) {
                    BrandManagerPrsScreen(mode = BrandManagerPrMode.Approvals, onOpenPr = openPr)
                }
                composable(AppDestination.BrandPrs.route) {
                    BrandManagerPrsScreen(mode = BrandManagerPrMode.MyPrs, onOpenPr = openPr)
                }
                // "View" screens — pushed from the Dashboard; a back arrow sits above
                // each screen's own heading.
                composable(AppDestination.PoTracker.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = "", onBack = { navController.popBackStack() })
                        PrListScreen(
                            poOnly = true,
                            emptyDescription = AppStrings.PO_TRACKER_EMPTY_SUB,
                            onOpenPr = openPr,
                        )
                    }
                }
                composable(AppDestination.Budget.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = "", onBack = { navController.popBackStack() })
                        BudgetScreen(modifier = Modifier.fillMaxSize())
                    }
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
                        // BM is the L1 approver: the decision panel shows at PENDING_L1.
                        action = PrDetailAction.Approve(PrStatus.PENDING_L1),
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
