package com.wandert.feature.chat.presentation.di

import com.wandert.feature.chat.presentation.ChatViewModel
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.koin.dsl.koinApplication

class ChatModuleTest {
    @Test
    fun `the module builds the ChatViewModel`() {
        val koin = koinApplication { modules(chatPresentationModule) }.koin

        assertNotNull(koin.get<ChatViewModel>())
    }
}
