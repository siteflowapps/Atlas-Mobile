package com.siteflow.cdo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.siteflow.cdo.core.domain.ImagePicker
import com.siteflow.cdo.core.domain.LocationPermissionHelper
import org.koin.core.context.loadKoinModules
import org.koin.dsl.module

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val imagePicker = ImagePicker().apply {
            bind(this@MainActivity) // ✅ BEFORE setContent
        }

        val locationPermissionHelper =
            LocationPermissionHelper(this)

        loadKoinModules(
            module {
                single { imagePicker }
                single { locationPermissionHelper }

            }
        )

        setContent {
            App()
        }
    }
}