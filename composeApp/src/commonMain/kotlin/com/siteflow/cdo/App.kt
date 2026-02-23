package com.siteflow.cdo

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.siteflow.cdo.login.presentation.LoginScreen

@Composable
fun App() {
    MaterialTheme {
        LoginScreen(
            onLoginSuccess = {
                // TODO: Navigate to Home
            }
        )
    }
}