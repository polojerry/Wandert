package com.wandert.feature.chat.presentation

import androidx.a2ui.model.processor.A2uiMessageParser
import androidx.a2ui.model.processor.A2uiMessageProcessor
import androidx.a2ui.model.processor.processInput
import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import androidx.a2ui.model.protocol.A2uiClientToServerMessage
import androidx.a2ui.model.protocol.A2uiCreateSurfaceMessage
import androidx.a2ui.model.protocol.A2uiDeleteSurfaceMessage
import androidx.a2ui.model.protocol.A2uiException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wandert.core.a2ui.wire.toWireJson
import com.wandert.feature.chat.domain.AgentSwitch
import com.wandert.feature.chat.domain.END_HIKE
import com.wandert.feature.chat.domain.HikeTracker
import com.wandert.feature.chat.domain.PAUSE_HIKE
import com.wandert.feature.chat.domain.START_HIKE
import com.wandert.feature.chat.domain.SUGGESTIONS
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Holds the chat: sends what the user types, and what they tap on a surface, to [agent] and turns
 * the A2UI messages of its reply into surfaces.
 *
 * @param agent The model or its scripted backup, whichever the presenter picked.
 * @param hikeTracker Draws and walks a hike when a surface starts one.
 * @param processor Turns messages into surfaces, using only components from its catalog.
 * @param parser Reads one JSON line into a message for the processor.
 */
class ChatViewModel(
    private val agent: AgentSwitch,
    private val hikeTracker: HikeTracker,
    private val processor: A2uiMessageProcessor,
    private val parser: A2uiMessageParser<String>,
) : ViewModel() {
    private val _state: MutableStateFlow<ChatState> = MutableStateFlow(ChatState(suggestions = SUGGESTIONS))

    /** Everything the chat screen shows. */
    val state = _state.asStateFlow()

    /** True while the scripted agent answers, not the model. */
    val scripted = agent.scripted.asStateFlow()

    /** The agent's surfaces alive right now. */
    val surfaces = processor.activeSurfaces

    /** The running walk. Only one hike runs at a time. */
    private var walkJob: Job? = null

    /** The replies whose first message hasn't arrived. */
    private val waiting = mutableSetOf<Flow<String>>()

    init {
        viewModelScope.launch(Dispatchers.Default) { processor.collectMessages() }
        viewModelScope.launch {
            processor.outboundEvents.collect(::onOutboundEvent)
        }
    }

    /** Handles a message to send or a flip of the script | live switch. */
    fun onAction(action: ChatAction) {
        when (action) {
            is ChatAction.OnSend -> sendMessage(action.text)
            is ChatAction.OnScriptedChange -> agent.scripted.value = action.scripted
        }
    }

    private fun sendMessage(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return

        updateItems { it + ChatItem.User(UUID.randomUUID().toString(), message) }
        streamResponse(agent.sendMessage(message))
    }

    /**
     * Logs the event on the wire, then only routes: a hike that can be walked, paused or ended goes to the tracker;
     * any other tap, and every error, to the agent as wire JSON, without a user bubble.
     */
    private fun onOutboundEvent(event: A2uiClientToServerMessage) {
        _state.update { it.copy(wire = it.wire.sent(event.toWireJson())) }
        when (event) {
            // A walk is the app's job, not the agent's: GPS would drive it in a real app.
            is A2uiClientEventMessage -> {
                when (event.type) {
                    PAUSE_HIKE -> {
                        hikeTracker.togglePause()
                    }
                    END_HIKE -> {
                        hikeTracker.end()
                    }
                    START_HIKE -> {
                        val walk = hikeTracker.track(event.context)
                        if (walk != null) startWalk(walk) else forwardToAgent(event)
                    }
                    else -> {
                        forwardToAgent(event)
                    }
                }
            }
            is A2uiClientErrorMessage -> {
                streamResponse(agent.sendError(event.surfaceId, event.toWireJson()))
            }
        }
    }

    /** Sends a tap the app doesn't handle itself to the agent. */
    private fun forwardToAgent(event: A2uiClientEventMessage) =
        streamResponse(agent.sendAction(event.toWireJson()))

    /** Stops the running walk, whose surface the new one replaces. A walk isn't a reply: no thinking. */
    private fun startWalk(walk: Flow<String>) {
        walkJob?.cancel()
        walkJob = viewModelScope.launch { walk.collect(::showMessage) }
    }

    /**
     * Shows each message of the reply. It stops waiting at the first one, or when the reply ends; thinking ends
     * when no reply is waited for.
     */
    private fun streamResponse(response: Flow<String>) {
        fun stopWaiting() {
            waiting -= response
            _state.update { it.copy(isThinking = waiting.isNotEmpty()) }
        }

        waiting += response
        _state.update { it.copy(isThinking = true) }
        viewModelScope.launch {
            try {
                response.collect { json ->
                    stopWaiting()
                    showMessage(json)
                }
            } finally {
                stopWaiting()
            }
        }
    }

    /**
     * Logs one A2UI message on the wire and hands it to the processor. A new surface adds a row
     * to the chat and a deleted one removes it.
     */
    private fun showMessage(json: String) {
        _state.update { it.copy(wire = it.wire.received(json)) }
        val message = try {
            parser.parse(json)
        } catch (_: A2uiException) {
            // Parses again, so the library reports the bad line exactly as it always does.
            return processor.processInput(parser, json)
        }
        when (message) {
            // A repeated createSurface (a restarted walk) replaces the old surface and
            // moves its row to the end.
            is A2uiCreateSurfaceMessage -> {
                val row = ChatItem.Agent(message.surfaceId)
                if (row in _state.value.items) {
                    processor.processMessage(
                        A2uiDeleteSurfaceMessage(message.surfaceId),
                    )
                }
                updateItems { it - row + row }
            }
            is A2uiDeleteSurfaceMessage -> {
                updateItems { it - ChatItem.Agent(message.surfaceId) }
            }
            else -> {
                Unit
            }
        }
        processor.processMessage(message)
    }

    private fun updateItems(change: (List<ChatItem>) -> List<ChatItem>) =
        _state.update { it.copy(items = change(it.items)) }
}
