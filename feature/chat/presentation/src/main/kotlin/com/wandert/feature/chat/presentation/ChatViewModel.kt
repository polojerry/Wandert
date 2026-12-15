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
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.SUGGESTIONS
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Holds the chat: sends what the user types, and what they tap on a surface, to [agent] and turns
 * the A2UI messages of its reply into surfaces.
 *
 * @param agent The model the chat talks to.
 * @param processor Turns messages into surfaces, using only components from its catalog.
 * @param parser Reads one JSON line into a message for the processor.
 */
class ChatViewModel(
    private val agent: AgentSource,
    private val processor: A2uiMessageProcessor,
    private val parser: A2uiMessageParser<String>,
) : ViewModel() {
    private val _state: MutableStateFlow<ChatState> = MutableStateFlow(ChatState(suggestions = SUGGESTIONS))

    /** Everything the chat screen shows. */
    val state = _state.asStateFlow()

    /** The agent's surfaces alive right now. */
    val surfaces = processor.activeSurfaces

    init {
        viewModelScope.launch(Dispatchers.Default) { processor.collectMessages() }
        viewModelScope.launch {
            processor.outboundEvents.collect(::onOutboundEvent)
        }
    }

    /** Handles a message to send. */
    fun onAction(action: ChatAction) {
        when (action) {
            is ChatAction.OnSend -> sendMessage(action.text)
        }
    }

    private fun sendMessage(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return

        updateItems { it + ChatItem.User(UUID.randomUUID().toString(), message) }
        streamResponse(agent.sendMessage(message))
    }

    /** A tap goes to the agent as wire JSON, like a message but without a user bubble. */
    private fun onOutboundEvent(event: A2uiClientToServerMessage) {
        when (event) {
            is A2uiClientEventMessage -> streamResponse(agent.sendAction(event.toWireJson()))
            // The library already shows the rejected part as its error placeholder; nothing to send yet.
            is A2uiClientErrorMessage -> Unit
        }
    }

    /** Shows each message of the reply. Thinking ends at the first one, or when the reply ends. */
    private fun streamResponse(response: Flow<String>) {
        _state.update { it.copy(isThinking = true) }
        viewModelScope.launch {
            try {
                response.collect { json ->
                    _state.update { it.copy(isThinking = false) }
                    showMessage(json)
                }
            } finally {
                _state.update { it.copy(isThinking = false) }
            }
        }
    }

    /** Hands one A2UI message to the processor. A new surface adds a row to the chat and a deleted one removes it. */
    private fun showMessage(json: String) {
        val message = try {
            parser.parse(json)
        } catch (_: A2uiException) {
            // Parses again, so the library reports the bad line exactly as it always does.
            return processor.processInput(parser, json)
        }
        when (message) {
            // A repeated createSurface moves its row to the end.
            is A2uiCreateSurfaceMessage -> {
                val row = ChatItem.Agent(message.surfaceId)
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
