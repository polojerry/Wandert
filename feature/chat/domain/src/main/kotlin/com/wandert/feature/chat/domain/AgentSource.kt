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

    /**
     * Sends a tap on one of the agent's surfaces and streams the reply like [sendMessage].
     *
     * @param actionJson The tap as v0.9.1 action JSON.
     * @return The reply as A2UI JSON messages, one per emission.
     */
    fun sendAction(actionJson: String): Flow<String>

    /**
     * Reports that the app rejected part of a surface the agent wrote.
     *
     * @param surfaceId The surface the error is about.
     * @param errorJson The error as v0.9.1 error JSON.
     * @return The corrected surface as A2UI JSON messages, or nothing if the agent won't fix that surface.
     */
    fun sendError(surfaceId: String, errorJson: String): Flow<String>
}

/** Start of the surface id of every reply the model writes: `reply1`, `reply2`, … */
const val REPLY_SURFACE_PREFIX = "reply"
