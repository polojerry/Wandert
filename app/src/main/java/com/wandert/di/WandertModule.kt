package com.wandert.di

import com.wandert.core.a2ui.catalog.WANDERT_CATALOG_ID
import com.wandert.core.a2ui.catalog.wandertCatalogSchema
import com.wandert.feature.chat.data.agent.A2uiAgent
import com.wandert.feature.chat.data.agent.GeminiModel
import com.wandert.feature.chat.data.agent.buildSystemInstruction
import com.wandert.feature.chat.data.hike.FakeHikeTracker
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.HikeTracker
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val SystemInstruction = named("systemInstruction")

/**
 * The chat's agent, wired from the model it talks to, and its hike tracker. The agent is a factory, so every
 * ViewModel gets its own conversation.
 */
val wandertModule =
    module {
        single(SystemInstruction) {
            val context = androidContext()
            buildSystemInstruction(context.assets, wandertCatalogSchema(context))
        }
        factory { GeminiModel(systemInstruction = get(SystemInstruction)) }
        factory<AgentSource> { A2uiAgent(session = get<GeminiModel>(), catalogId = WANDERT_CATALOG_ID) }
        factory<HikeTracker> { FakeHikeTracker(catalogId = WANDERT_CATALOG_ID) }
    }
