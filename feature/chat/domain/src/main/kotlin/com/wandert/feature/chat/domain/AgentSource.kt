package com.wandert.feature.chat.domain

import kotlinx.coroutines.flow.Flow

/** The agent the chat talks to. */
interface AgentSource {
    /**
     * Sends what the user typed and streams the reply.
     *
     * @return The reply as plain text, in chunks as the model writes it. Fails if the agent can't answer.
     */
    fun sendMessage(text: String): Flow<String>
}
