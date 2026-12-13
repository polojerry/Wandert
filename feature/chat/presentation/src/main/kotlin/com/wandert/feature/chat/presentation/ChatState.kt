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
    /** A random UUID. Keys the row in the list and lets a reply replace its own row. */
    val id: String

    /**
     * What the user said.
     *
     * @property id A random UUID, so two equal messages are still two rows.
     * @property text The message, trimmed.
     */
    data class User(override val id: String, val text: String) : ChatItem

    /** The agent's reply as plain text, growing while it streams in. */
    data class AgentText(override val id: String, val text: String) : ChatItem

    /** The agent couldn't answer: no connection, no Firebase setup, a timeout, or an empty reply. */
    data class Unavailable(override val id: String) : ChatItem
}

/** What the user can do on the chat screen. */
sealed interface ChatAction {
    /** Sends [text], typed or picked from a suggestion chip. */
    data class OnSend(val text: String) : ChatAction
}
