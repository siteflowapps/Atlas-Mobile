package com.siteflow.atlas.vendor.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Inbox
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
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.navigation.AppDestination
import com.siteflow.atlas.core.presentation.AppStrings
import com.siteflow.atlas.core.presentation.components.appbar.AtlasTopBar
import com.siteflow.atlas.core.presentation.components.appbar.BackTopBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomBar
import com.siteflow.atlas.core.presentation.components.navigation.AtlasBottomNavItem
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.jobs.presentation.JobDetailScreen
import com.siteflow.atlas.prs.presentation.PrDetailScreen
import com.siteflow.atlas.profile.presentation.ProfileScreen
import org.koin.compose.koinInject

/** Pairs a vendor bottom-nav item with its destination. */
private data class VendorTab(
    val destination: AppDestination,
    val item: AtlasBottomNavItem,
)

private fun vendorTabs(): List<VendorTab> = listOf(
    VendorTab(AppDestination.VendorInbox, AtlasBottomNavItem(AppStrings.NAV_INBOX, Icons.Outlined.Inbox)),
    VendorTab(AppDestination.VendorPrs, AtlasBottomNavItem(AppStrings.NAV_VENDOR_PRS, Icons.Outlined.Description)),
)

/**
 * Post-login home surface for the VENDOR role: shared [AtlasTopBar], a nested
 * [NavHost] for the Inbox / PRs tabs, and [AtlasBottomBar] at the bottom. Pushed
 * screens (job detail, quote, PR detail, profile) cover the chrome. Mirrors [com.siteflow.atlas.dashboard.presentation.HomeShell].
 */
@Composable
fun VendorShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    tokenStorage: TokenStorage = koinInject(),
) {
    val colors = MaterialTheme.appColors
    val tabs = vendorTabs()
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val selectedIndex = tabs.indexOfFirst { it.destination.route == currentRoute }.coerceAtLeast(0)

    // Avatar initials come from the signed-in vendor's JWT `name` claim.
    val initials by produceState(initialValue = "") {
        val name = tokenStorage.getAccessToken()?.let { JwtUtils.extractName(it) }
        value = JwtUtils.initialsFromName(name)
    }

    val openJob: (String) -> Unit = { ref -> navController.navigate(AppDestination.JobDetail.route(ref)) }
    val openPr: (String) -> Unit = { ref -> navController.navigate(AppDestination.PrDetail.route(ref)) }

    // Pushed (non-tab) screens render their own back bar and cover the app chrome.
    val isJobDetail = currentRoute?.startsWith(AppDestination.JobDetail.PREFIX) == true
    val isPrDetail = currentRoute?.startsWith(AppDestination.PrDetail.PREFIX) == true
    val isQuote = currentRoute?.startsWith(AppDestination.SubmitQuote.PREFIX) == true
    val isInvoice = currentRoute?.startsWith(AppDestination.SubmitInvoice.PREFIX) == true
    val isProfile = currentRoute == AppDestination.Profile.route
    val hideChrome = isJobDetail || isPrDetail || isQuote || isInvoice || isProfile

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
                onAvatarClick = { navController.navigate(AppDestination.Profile.route) },
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = AppDestination.VendorInbox.route,
            ) {
                composable(AppDestination.VendorInbox.route) {
                    VendorInboxScreen(onOpenJob = openJob)
                }
                composable(AppDestination.VendorPrs.route) {
                    VendorPrsScreen(onOpenPr = openPr)
                }
                composable(AppDestination.Profile.route) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        BackTopBar(title = AppStrings.NAV_PROFILE, onBack = { navController.popBackStack() })
                        ProfileScreen(onLoggedOut = onLogout)
                    }
                }
                composable(
                    route = AppDestination.JobDetail.route,
                    arguments = listOf(navArgument(AppDestination.JobDetail.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.JobDetail.ARG) }
                        .orEmpty()
                    JobDetailScreen(
                        jobRef = ref,
                        onBack = { navController.popBackStack() },
                        onSubmitQuote = { navController.navigate(AppDestination.SubmitQuote.route(ref)) },
                        isVendor = true,
                    )
                }
                composable(
                    route = AppDestination.SubmitQuote.route,
                    arguments = listOf(navArgument(AppDestination.SubmitQuote.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.SubmitQuote.ARG) }
                        .orEmpty()
                    SubmitQuoteScreen(
                        jobRef = ref,
                        onBack = { navController.popBackStack() },
                        // Back to the inbox after a successful submit.
                        onSubmitted = {
                            navController.popBackStack(AppDestination.VendorInbox.route, inclusive = false)
                        },
                    )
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
                        onSubmitInvoice = { navController.navigate(AppDestination.SubmitInvoice.route(ref)) },
                    )
                }
                composable(
                    route = AppDestination.SubmitInvoice.route,
                    arguments = listOf(navArgument(AppDestination.SubmitInvoice.ARG) { type = NavType.StringType }),
                ) { entry ->
                    val ref = entry.arguments
                        ?.read { getStringOrNull(AppDestination.SubmitInvoice.ARG) }
                        .orEmpty()
                    SubmitInvoiceScreen(
                        prRef = ref,
                        onBack = { navController.popBackStack() },
                        // Back to the PRs list after a successful submit.
                        onSubmitted = {
                            navController.popBackStack(AppDestination.VendorPrs.route, inclusive = false)
                        },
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
