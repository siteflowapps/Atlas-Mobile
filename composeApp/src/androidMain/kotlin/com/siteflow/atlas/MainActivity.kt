package com.siteflow.atlas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.siteflow.atlas.core.domain.FilePicker
import com.siteflow.atlas.core.domain.ImagePicker
import com.siteflow.atlas.core.domain.LocationPermissionHelper
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val imagePicker = ImagePicker().apply {
            bind(this@MainActivity) // ✅ BEFORE setContent
        }

        val filePicker = FilePicker().apply {
            bind(this@MainActivity) // ✅ BEFORE setContent
        }

        val locationPermissionHelper =
            LocationPermissionHelper(this)

        loadKoinModules(
            module {
                single { imagePicker }
                single { filePicker }
                single { locationPermissionHelper }

            }
        )

        setContent {
            App()
        }
    }
}