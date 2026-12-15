package com.wandert.feature.chat.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.merge

/**
 * The agent the chat talks to: [live] or the canned [script], flipped by the presenter. Each call goes to the one
 * chosen when it starts, and a running reply finishes on its own agent. Errors go to both, so a broken reply is still
 * repaired by the agent that wrote it.
 *
 * @param live The model.
 * @param script The backup that needs no network.
 */
class AgentSwitch(private val live: AgentSource, private val script: AgentSource) : AgentSource {
    /** True while the script answers. The app starts live; the presenter flips to the script if the network fails. */
    val scripted = MutableStateFlow(false)

    private val current get() = if (scripted.value) script else live

    override fun sendMessage(text: String) =
        current.sendMessage(text)

    override fun sendAction(actionJson: String) =
        current.sendAction(actionJson)

    // An error can arrive after the presenter flipped, so both hear it; each ignores a surface that isn't its own.
    override fun sendError(surfaceId: String, errorJson: String): Flow<String> =
        merge(live.sendError(surfaceId, errorJson), script.sendError(surfaceId, errorJson))
}
