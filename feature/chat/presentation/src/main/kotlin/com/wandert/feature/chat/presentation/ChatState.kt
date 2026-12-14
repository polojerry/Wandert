package com.wandert.feature.chat.presentation

import androidx.compose.runtime.Stable

/**
 * Everything the chat screen shows.
 *
 * @property items The chat, oldest first.
 * @property suggestions Example requests shown as chips, in display order.
 * @property isThinking The agent is working on a reply that hasn't started to show yet.
 */
@Stable
data class ChatState(
    val items: List<ChatItem> = emptyList(),
    val suggestions: List<String> = emptyList(),
    val isThinking: Boolean = false,
)

/** One row of the chat. */
sealed interface ChatItem {
    /** Keys the row in the list: a random UUID, or the surface id for an agent row. */
    val id: String

    /**
     * What the user said.
     *
     * @property id A random UUID, so two equal messages are still two rows.
     * @property text The message, trimmed.
     */
    data class User(override val id: String, val text: String) : ChatItem

    /** The agent's reply: the A2UI surface with this id, which the processor draws. */
    data class Agent(val surfaceId: String) : ChatItem {
        override val id get() = surfaceId
    }
}

/** What the user can do on the chat screen. */
sealed interface ChatAction {
    /** Sends [text], typed or picked from a suggestion chip. */
    data class OnSend(val text: String) : ChatAction
}
