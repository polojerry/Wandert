package com.wandert.di

import com.wandert.core.a2ui.catalog.WANDERT_CATALOG_ID
import com.wandert.core.a2ui.catalog.wandertCatalogSchema
import com.wandert.feature.chat.data.agent.A2uiAgent
import com.wandert.feature.chat.data.agent.GeminiModel
import com.wandert.feature.chat.data.agent.ScriptedAgent
import com.wandert.feature.chat.data.agent.buildSystemInstruction
import com.wandert.feature.chat.data.hike.FakeHikeTracker
import com.wandert.feature.chat.domain.AgentSwitch
import com.wandert.feature.chat.domain.HikeTracker
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

private val SystemInstruction = named("systemInstruction")

/**
 * The chat's agents and hike tracker, each wired from the one it takes. The agents are factories, so every
 * ViewModel gets its own conversation.
 */
val wandertModule =
    module {
        single(SystemInstruction) {
            val context = androidContext()
            buildSystemInstruction(context.assets, wandertCatalogSchema(context))
        }
        factory { GeminiModel(systemInstruction = { get(SystemInstruction) }) }
        factory { A2uiAgent(session = get<GeminiModel>(), catalogId = WANDERT_CATALOG_ID) }
        factory { ScriptedAgent(assets = androidContext().assets, catalogId = WANDERT_CATALOG_ID) }
        factory { AgentSwitch(live = get<A2uiAgent>(), script = get<ScriptedAgent>()) }
        factory<HikeTracker> { FakeHikeTracker(catalogId = WANDERT_CATALOG_ID) }
    }
