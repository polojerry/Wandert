package com.wandert.feature.chat.domain

import kotlinx.coroutines.flow.Flow

/** The agent the chat talks to. */
interface AgentSource {
    /**
     * Sends what the user typed and streams the reply.
     *
     * @return The reply as A2UI JSON messages, one per emission. Fails if the agent can't answer.
     */
    fun sendMessage(text: String): Flow<String>
}

/** Start of the surface id of every reply the model writes: `reply1`, `reply2`, … */
const val REPLY_SURFACE_PREFIX = "reply"
