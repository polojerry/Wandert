package com.wandert.feature.chat.presentation

import androidx.lifecycle.ViewModel
import com.wandert.feature.chat.domain.SUGGESTIONS
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Holds the chat: shows what the user sends. No agent answers yet. */
class ChatViewModel : ViewModel() {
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

        updateItems { it + ChatItem.User(UUID.randomUUID().toString(), message) }
    }

    private fun updateItems(change: (List<ChatItem>) -> List<ChatItem>) =
        _state.update { it.copy(items = change(it.items)) }
}
