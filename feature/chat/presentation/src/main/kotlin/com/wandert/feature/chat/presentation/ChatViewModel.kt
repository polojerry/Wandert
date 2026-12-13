package com.wandert.feature.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.SUGGESTIONS
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Holds the chat: sends what the user types to [agent] and shows the reply as it streams in.
 *
 * @param agent The model the chat talks to.
 */
class ChatViewModel(private val agent: AgentSource) : ViewModel() {
    private val _state: MutableStateFlow<ChatState> = MutableStateFlow(ChatState(suggestions = SUGGESTIONS))

    /** Everything the chat screen shows. */
    val state = _state.asStateFlow()

    /** Handles a message to send. */
    fun onAction(action: ChatAction) {
        when (action) {
            is ChatAction.OnSend -> sendMessage(action.text)
        }
    }

    private fun sendMessage(text: String) {
        val message = text.trim()
        if (message.isEmpty()) return

        updateItems { it + ChatItem.User(newId(), message) }
        streamResponse(agent.sendMessage(message))
    }

    /**
     * Grows one row with the reply's chunks. Thinking ends at the first chunk, or when the reply ends.
     * A failed, empty or blank reply ends as [ChatItem.Unavailable], even after some chunks showed.
     */
    private fun streamResponse(response: Flow<String>) {
        val id = newId()
        _state.update { it.copy(isThinking = true) }
        viewModelScope.launch {
            val reply = StringBuilder()
            try {
                response
                    // A failure drops the partial text.
                    .catch { reply.clear() }
                    .collect { chunk ->
                        reply.append(chunk)
                        showItem(ChatItem.AgentText(id, reply.toString()))
                    }
                if (reply.isBlank()) showItem(ChatItem.Unavailable(id))
            } finally {
                _state.update { it.copy(isThinking = false) }
            }
        }
    }

    /** Replaces the row with [item]'s id, or appends [item] if there is none yet. Ends thinking. */
    private fun showItem(item: ChatItem) {
        _state.update { state ->
            val index = state.items.indexOfFirst { it.id == item.id }
            val items = if (index < 0) state.items + item else state.items.toMutableList().apply { set(index, item) }
            state.copy(items = items, isThinking = false)
        }
    }

    private fun updateItems(change: (List<ChatItem>) -> List<ChatItem>) =
        _state.update { it.copy(items = change(it.items)) }

    private fun newId() =
        UUID.randomUUID().toString()
}
