package com.siteflow.atlas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.siteflow.atlas.core.data.auth.TokenStorage
import com.siteflow.atlas.core.data.networking.util.JwtUtils
import com.siteflow.atlas.core.presentation.design.AppTheme
import com.siteflow.atlas.core.presentation.design.appColors
import com.siteflow.atlas.brandmanager.presentation.BrandManagerShell
import com.siteflow.atlas.categorylead.presentation.CategoryLeadShell
import com.siteflow.atlas.dashboard.presentation.HomeShell
import com.siteflow.atlas.finance.presentation.FinanceShell
import com.siteflow.atlas.login.data.dto.UserRole
import com.siteflow.atlas.login.presentation.LoginScreen
import com.siteflow.atlas.negotiation.presentation.NegotiationShell
import com.siteflow.atlas.pocreation.presentation.PoCreationShell
import com.siteflow.atlas.procurement.presentation.ProcurementShell
import com.siteflow.atlas.splash.SplashScreen
import com.siteflow.atlas.vendor.presentation.VendorShell
import org.koin.compose.koinInject

@Composable
fun App() {
    var isDark by remember { mutableStateOf(true) }
    var splashDone by remember { mutableStateOf(false) }
    var loggedIn by remember { mutableStateOf(false) }

    AppTheme(darkTheme = isDark) {
        when {
            !splashDone -> SplashScreen(onSplashComplete = { splashDone = true })
            !loggedIn -> LoginScreen(
                onLoginSuccess = { loggedIn = true },
                isDarkTheme = isDark,
                onThemeToggle = { isDark = !isDark },
            )
            // Route by role: VENDOR gets the vendor portal, everyone else the ME home.
            else -> RoleGate(onLogout = { loggedIn = false })
        }
    }
}

/**
 * Resolves the signed-in user's role from the stored JWT and shows the matching
 * post-login surface. Renders a blank themed screen for the brief token read.
 */
@Composable
private fun RoleGate(
    onLogout: () -> Unit,
    tokenStorage: TokenStorage = koinInject(),
) {
    val role by produceState<UserRole?>(initialValue = null) {
        value = tokenStorage.getAccessToken()?.let { JwtUtils.extractRole(it) } ?: UserRole.UNKNOWN
    }

    when (role) {
        null -> Box(Modifier.fillMaxSize().background(MaterialTheme.appColors.screenBackground))
        UserRole.VENDOR -> VendorShell(onLogout = onLogout)
        UserRole.BRAND_MANAGER -> BrandManagerShell(onLogout = onLogout)
        UserRole.CATEGORY_LEAD -> CategoryLeadShell(onLogout = onLogout)
        UserRole.PO_CREATION -> PoCreationShell(onLogout = onLogout)
        UserRole.FINANCE -> FinanceShell(onLogout = onLogout)
        UserRole.PROCUREMENT_NEGOTIATION -> NegotiationShell(onLogout = onLogout)
        UserRole.PROCUREMENT_PO_RELEASE -> ProcurementShell(onLogout = onLogout)
        else -> HomeShell(onLogout = onLogout)
    }
}