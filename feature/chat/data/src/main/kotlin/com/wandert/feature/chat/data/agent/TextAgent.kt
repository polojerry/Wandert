package com.wandert.feature.chat.data.agent

import com.wandert.feature.chat.domain.AgentSource
import kotlinx.coroutines.flow.Flow

/**
 * The naive agent: the model answers in plain text, and the app can only show it as a wall of text.
 *
 * @param session The conversation with the model, told [TEXT_AGENT_INSTRUCTION].
 */
class TextAgent(private val session: ChatSession) : AgentSource {
    override fun sendMessage(text: String): Flow<String> =
        session.send(text)
}

/** What the model is told before the first message: a short hiking guide for Vienna, trails only. */
const val TEXT_AGENT_INSTRUCTION = """
You are Wandert, a hiking guide for day hikes in and around Vienna, Austria.
Suggest real trails, say how long they take, how to get there by public transport, and
whether dogs are allowed.

Keep answers short.
Scope: you help with trails and routes, not gear. If asked about anything else,
answer exactly: "I only help with trails and routes."
"""
