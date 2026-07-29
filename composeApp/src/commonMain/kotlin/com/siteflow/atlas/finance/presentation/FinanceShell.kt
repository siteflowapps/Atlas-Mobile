package com.siteflow.atlas.finance.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Receipt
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
import com.siteflow.atlas.invoices.presentation.InvoiceDetailScreen
import com.siteflow.atlas.invoices.presentation.InvoiceListScreen
import com.siteflow.atlas.notifications.data.NotificationRepository
import com.siteflow.atlas.notifications.presentation.NotificationScreen
import com.siteflow.atlas.prs.domain.model.ReleaseLevel
import com.siteflow.atlas.prs.presentation.PrDetailAction
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

private data class FinanceTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

// The web Finance sidebar is broad (dashboard, reports, budget master). Mobile keeps
// the backend-verified surfaces: the role dashboard, the L2 PO-release queue, invoice
// review, and the PO tracker look-up. Reports/budget-master stay web-only (no endpoint).
private fun financeTabs(): List<FinanceTab> = listOf(
    FinanceTab(AppDestination.FinDashboard, AtlasBottomNavItem(AppStrings.NAV_DASHBOARD, Icons.Outlined.Dashboard)),
    FinanceTab(AppDestination.FinRelease, AtlasBottomNavItem(AppStrings.NAV_RELEASES, Icons.Outlined.CheckCircle)),
    FinanceTab(AppDestination.FinInvoices, AtlasBottomNavItem(AppStrings.NAV_INVOICES, Icons.Outlined.Receipt)),
    FinanceTab(AppDestination.PoTracker, AtlasBottomNavItem(AppStrings.NAV_PO_TRACKER, Icons.Outlined.Search)),
)

/**
 * Post-login home surface for the FINANCE role. The PO-release queue lists PRs with
 * a PO entered awaiting the L2 release (`PO_ENTERED`, via [PrListScreen]) with the
 * release panel enabled in detail; the invoice queue reuses the shared invoices
 * feature with the Finance review panel enabled. Mirrors
 * [com.siteflow.atlas.categorylead.presentation.CategoryLeadShell].
 */
@Composable
fun FinanceShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
    notificationRepository: NotificationRepository = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = financeTabs()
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
    val openInvoice: (String) -> Unit = { id -> navController.navigate(AppDestination.InvoiceDetail.route(id)) }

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
    val isInvoiceDetail = currentRoute?.startsWith(AppDestination.InvoiceDetail.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val isNotifications = currentRoute == AppDestination.Notifications.route
    val hideChrome = isPrDetail || isInvoiceDetail || isProfile || isNotifications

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
                startDestination = AppDestination.FinDashboard.route,
            ) {
                composable(AppDestination.FinDashboard.route) {
                    FinanceDashboardScreen(
                        modifier = Modifier.fillMaxSize(),
                        onOpenReleases = { switchTab(AppDestination.FinRelease.route) },
                        onOpenInvoices = { switchTab(AppDestination.FinInvoices.route) },
                    )
                }
                composable(AppDestination.FinRelease.route) {
                    PrListScreen(
                        queue = AppConstants.QueryParam.QUEUE_APPROVALS,
                        statusFilter = PrStatus.FINANCE_RELEASE_FILTER,
                        title = AppStrings.FIN_RELEASE_TITLE,
                        emptyMessage = AppStrings.FIN_RELEASE_EMPTY,
                        emptyDescription = AppStrings.FIN_RELEASE_EMPTY_SUB,
                        onOpenPr = openPr,
                    )
                }
                composable(AppDestination.FinInvoices.route) {
                    InvoiceListScreen(onOpenInvoice = openInvoice)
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
                        // Finance confirms the L2 release at PO_ENTERED.
                        action = PrDetailAction.Release(PrStatus.PO_ENTERED, ReleaseLevel.L2),
                        onActionComplete = { navController.popBackStack() },
                    )
                }
                composable(
                    route = AppDestination.InvoiceDetail.route,
                    arguments = listOf(navArgument(AppDestination.InvoiceDetail.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val id = entry.arguments
                        ?.read { getStringOrNull(AppDestination.InvoiceDetail.ARG) }
                        .orEmpty()
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.INVOICE_DETAIL_TITLE, onBack = { navController.popBackStack() })
                        InvoiceDetailScreen(
                            invoiceId = id,
                            financeReview = true,
                            onActionComplete = { navController.popBackStack() },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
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
