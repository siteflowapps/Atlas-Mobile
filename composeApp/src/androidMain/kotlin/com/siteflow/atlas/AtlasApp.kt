package com.siteflow.atlas

import android.app.Application
import com.siteflow.atlas.di.androidPlatformModule
import com.siteflow.atlas.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AtlasApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@AtlasApp)
            modules(
                appModules +
                        androidPlatformModule
            )
        }
    }
}