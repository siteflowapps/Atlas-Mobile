package com.siteflow.atlas

import androidx.compose.runtime.*
import com.siteflow.atlas.core.presentation.design.AppTheme
import com.siteflow.atlas.login.presentation.LoginScreen
import com.siteflow.atlas.splash.SplashScreen

@Composable
fun App() {
    var isDark by remember { mutableStateOf(true) }
    var splashDone by remember { mutableStateOf(false) }

    AppTheme(darkTheme = isDark) {
        if (!splashDone) {
            SplashScreen(onSplashComplete = { splashDone = true })
        } else {
            LoginScreen(
                onLoginSuccess = { /* TODO: Navigate to Home */ },
                isDarkTheme = isDark,
                onThemeToggle = { isDark = !isDark },
            )
        }
    }
}