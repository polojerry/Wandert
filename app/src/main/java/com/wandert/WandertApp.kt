package com.wandert

import android.app.Application
import com.wandert.di.wandertModule
import com.wandert.feature.chat.presentation.di.chatPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Sets up App Check and Koin. */
class WandertApp : Application() {
    override fun onCreate() {
        super.onCreate()
        installAppCheck(this)
        startKoin {
            androidContext(this@WandertApp)
            modules(wandertModule, chatPresentationModule)
        }
    }
}
