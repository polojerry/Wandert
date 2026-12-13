package com.wandert.di

import com.wandert.feature.chat.data.agent.GeminiModel
import com.wandert.feature.chat.data.agent.TEXT_AGENT_INSTRUCTION
import com.wandert.feature.chat.data.agent.TextAgent
import com.wandert.feature.chat.domain.AgentSource
import org.koin.dsl.module

/** The chat's agent, wired from the model it talks to. A factory, so every ViewModel gets its own conversation. */
val wandertModule =
    module {
        factory { GeminiModel(systemInstruction = TEXT_AGENT_INSTRUCTION) }
        factory<AgentSource> { TextAgent(session = get<GeminiModel>()) }
    }
