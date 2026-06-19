package com.siteflow.atlas.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.siteflow.atlas.budget.presentation.BudgetScreen
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomNavItem
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.dashboard.domain.DashboardViewModel
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

/** Pairs a bottom-nav item with the route it navigates to. */
private data class HomeTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

private fun homeTabs(): List<HomeTab> = listOf(
    HomeTab(AppDestination.Home, AtlasBottomNavItem(AppStrings.NAV_HOME, Icons.Outlined.Home)),
    HomeTab(AppDestination.MyPrs, AtlasBottomNavItem(AppStrings.NAV_MY_PRS, Icons.Outlined.Description)),
    HomeTab(AppDestination.PoTracker, AtlasBottomNavItem(AppStrings.NAV_PO_TRACKER, Icons.Outlined.LocalShipping)),
    HomeTab(AppDestination.Budget, AtlasBottomNavItem(AppStrings.NAV_BUDGET, Icons.Outlined.AccountBalanceWallet)),
    HomeTab(AppDestination.Profile, AtlasBottomNavItem(AppStrings.NAV_PROFILE, Icons.Outlined.Person)),
)

/**
 * Post-login home surface: shared [AtlasTopBar] on top, a nested [NavHost] for
 * the bottom-nav destinations in the middle, and [AtlasBottomBar] at the bottom.
 * Each tab is a real navigation destination wired to its feature screen.
 */
@Composable
fun HomeShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    dashboardViewModel: DashboardViewModel = koinInject(),
    tokenStorage: TokenStorage = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = homeTabs()
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = tabs.indexOfFirst { it.destination.route == currentRoute }.coerceAtLeast(0)

    // Avatar initials come from the signed-in user's JWT `name` claim.
    val initials by produceState(initialValue = "") {
        val name = tokenStorage.getAccessToken()?.let { JwtUtils.extractName(it) }
        value = JwtUtils.initialsFromName(name)
    }
    val dashState by dashboardViewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.screenBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AtlasTopBar(
            avatarInitials = initials,
            hasUnread = dashState.unreadCount > 0,
        )

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.Home.route,
            ) {
                composable(AppDestination.Home.route) {
                    DashboardScreen(viewModel = dashboardViewModel)
                }
                composable(AppDestination.MyPrs.route) {
                    PrListScreen()
                }
                composable(AppDestination.PoTracker.route) {
                    PrListScreen(poOnly = true)
                }
                composable(AppDestination.Budget.route) {
                    BudgetScreen()
                }
                composable(AppDestination.Profile.route) {
                    ProfileScreen(onLoggedOut = onLogout)
                }
            }
        }

        AtlasBottomBar(
            items = tabs.map { it.item },
            selectedIndex = selectedIndex,
            onSelect = { index ->
                val target = tabs[index].destination.route
                if (target != currentRoute) {
                    navController.navigate(target) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
        )
    }
}
