package com.wandert.feature.chat.presentation.di

import androidx.a2ui.compose.runtime.A2uiMessageParser
import androidx.a2ui.compose.runtime.A2uiMessageProcessor
import androidx.a2ui.compose.ui.A2uiCatalog
import androidx.a2ui.model.processor.A2uiMessageParser
import com.wandert.core.a2ui.catalog.wandertCatalog
import com.wandert.feature.chat.presentation.ChatViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/**
 * The chat ViewModel and the A2UI pieces it takes. Its agent and hike tracker come from the app module, and each
 * ViewModel gets its own processor and parser, since a processor keeps the surfaces of one chat.
 */
val chatPresentationModule =
    module {
        single { wandertCatalog(androidContext()) }
        factory { A2uiMessageProcessor(catalogs = listOf(get<A2uiCatalog>())) }
        factory<A2uiMessageParser<String>> { A2uiMessageParser() }
        viewModelOf(::ChatViewModel)
    }
