package com.wandert

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import com.wandert.di.imageModule
import com.wandert.di.wandertModule
import com.wandert.feature.chat.presentation.di.chatPresentationModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/** Sets up App Check and Koin. Coil asks Koin for its image loader, once, on first use. */
class WandertApp :
    Application(),
    SingletonImageLoader.Factory {
    override fun onCreate() {
        super.onCreate()
        installAppCheck(this)
        startKoin {
            androidContext(this@WandertApp)
            modules(wandertModule, imageModule, chatPresentationModule)
        }
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        get()
}
