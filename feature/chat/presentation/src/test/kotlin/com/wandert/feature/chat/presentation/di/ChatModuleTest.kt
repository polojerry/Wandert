package com.wandert.feature.chat.presentation.di

import android.app.Application
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.AgentSwitch
import com.wandert.feature.chat.domain.HikeTracker
import com.wandert.feature.chat.presentation.ChatViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module

class ChatModuleTest {
    private val agent =
        object : AgentSource {
            override fun sendMessage(text: String): Flow<String> =
                emptyFlow()

            override fun sendAction(actionJson: String): Flow<String> =
                emptyFlow()

            override fun sendError(surfaceId: String, errorJson: String): Flow<String> =
                emptyFlow()
        }

    private val tracker =
        object : HikeTracker {
            override fun track(context: Map<String, Any?>): Flow<String>? =
                null

            override fun togglePause() =
                Unit

            override fun end() =
                Unit
        }

    @Test
    fun `the module builds the ChatViewModel from the app's bindings`() {
        val koin =
            koinApplication {
                androidContext(Application())
                modules(
                    chatPresentationModule,
                    module {
                        factory { AgentSwitch(agent, agent) }
                        factory<HikeTracker> { tracker }
                    },
                )
            }.koin

        assertNotNull(koin.get<ChatViewModel>())
    }
}
