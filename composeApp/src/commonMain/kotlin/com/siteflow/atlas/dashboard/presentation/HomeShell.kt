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
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.savedstate.read
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.siteflow.atlas.budget.presentation.BudgetScreen
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomNavItem
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.dashboard.domain.DashboardViewModel
import com.siteflow.atlas.jobs.domain.JobActionViewModel
import com.siteflow.atlas.jobs.presentation.JobDetailScreen
import com.siteflow.atlas.jobs.presentation.MeJobHandles
import com.siteflow.atlas.jobs.presentation.JobsScreen
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.prs.presentation.PrListScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import com.siteflow.atlas.raisepr.presentation.RaisePrScreen
import org.koin.compose.koinInject

/** Pairs a bottom-nav item with the route it navigates to. */
private data class HomeTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

private fun homeTabs(): List<HomeTab> = listOf(
    HomeTab(AppDestination.Home, AtlasBottomNavItem(AppStrings.NAV_HOME, Icons.Outlined.Home)),
    HomeTab(AppDestination.Jobs, AtlasBottomNavItem(AppStrings.NAV_JOBS, Icons.Outlined.Work)),
    HomeTab(AppDestination.MyPrs, AtlasBottomNavItem(AppStrings.NAV_MY_PRS, Icons.Outlined.Description)),
    HomeTab(AppDestination.PoTracker, AtlasBottomNavItem(AppStrings.NAV_PO_TRACKER, Icons.Outlined.LocalShipping)),
    HomeTab(AppDestination.Budget, AtlasBottomNavItem(AppStrings.NAV_BUDGET, Icons.Outlined.AccountBalanceWallet)),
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

    val openPr: (String) -> Unit = { ref -> navController.navigate(AppDestination.PrDetail.route(ref)) }
    val openJob: (String) -> Unit = { ref -> navController.navigate(AppDestination.JobDetail.route(ref)) }

    // Pushed (non-tab) screens render their own back bar and cover the app chrome:
    // PR/PO detail, Job detail, and Profile (opened from the top-bar avatar).
    val isDetail = currentRoute?.startsWith(AppDestination.PrDetail.PREFIX) == true ||
        currentRoute?.startsWith(AppDestination.JobDetail.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val isRaisePr = currentRoute == AppDestination.RaisePr.route
    val hideChrome = isDetail || isProfile || isRaisePr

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
                hasUnread = dashState.unreadCount > 0,
                onAvatarClick = { navController.navigate(AppDestination.Profile.route) },
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.Home.route,
            ) {
                composable(AppDestination.Home.route) {
                    DashboardScreen(
                        viewModel = dashboardViewModel,
                        onRaisePr = { navController.navigate(AppDestination.RaisePr.route) },
                    )
                }
                composable(AppDestination.RaisePr.route) {
                    RaisePrScreen(
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() },
                    )
                }
                composable(AppDestination.Jobs.route) {
                    JobsScreen(onOpenJob = openJob)
                }
                composable(AppDestination.MyPrs.route) {
                    PrListScreen(onOpenPr = openPr)
                }
                composable(AppDestination.PoTracker.route) {
                    PrListScreen(poOnly = true, onOpenPr = openPr)
                }
                composable(AppDestination.Budget.route) {
                    BudgetScreen()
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
                    PrDetailScreen(prRef = ref, onBack = { navController.popBackStack() })
                }
                composable(
                    route = AppDestination.JobDetail.route,
                    arguments = listOf(navArgument(AppDestination.JobDetail.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.JobDetail.ARG) }
                        .orEmpty()
                    val jobActionViewModel: JobActionViewModel = koinInject()
                    val jobActionState by jobActionViewModel.state.collectAsState()
                    LaunchedEffect(ref) { jobActionViewModel.start(ref) }
                    LaunchedEffect(jobActionState.actionCompleted) {
                        if (jobActionState.actionCompleted) navController.popBackStack()
                    }
                    JobDetailScreen(
                        jobRef = ref,
                        onBack = { navController.popBackStack() },
                        meActions = MeJobHandles(
                            isActing = jobActionState.isActing,
                            actionError = jobActionState.actionError,
                            onConvert = jobActionViewModel::convertToPr,
                            onRejectQuote = jobActionViewModel::rejectQuote,
                            onCancel = jobActionViewModel::cancel,
                            onDismissError = jobActionViewModel::dismissActionError,
                        ),
                    )
                }
            }
        }

        if (!hideChrome) {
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
}
