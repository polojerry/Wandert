package com.wandert

import android.app.Application
import com.wandert.feature.chat.presentation.di.chatPresentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Sets up Koin. */
class WandertApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@WandertApp)
            modules(chatPresentationModule)
        }
    }
}
