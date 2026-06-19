package com.siteflow.atlas

import androidx.compose.runtime.*
import com.siteflow.atlas.core.presentation.design.AppTheme
import com.siteflow.atlas.dashboard.presentation.HomeShell
import com.siteflow.atlas.login.presentation.LoginScreen
import com.siteflow.atlas.splash.SplashScreen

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
            else -> HomeShell(onLogout = { loggedIn = false })
        }
    }
}