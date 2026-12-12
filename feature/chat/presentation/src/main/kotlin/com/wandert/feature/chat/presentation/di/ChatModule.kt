package com.wandert.feature.chat.presentation.di

import com.wandert.feature.chat.presentation.ChatViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** The chat ViewModel. */
val chatPresentationModule =
    module {
        viewModelOf(::ChatViewModel)
    }
