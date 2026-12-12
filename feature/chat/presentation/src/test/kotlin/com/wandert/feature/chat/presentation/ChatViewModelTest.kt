package com.wandert.feature.chat.presentation

import com.wandert.feature.chat.domain.SUGGESTIONS
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatViewModelTest {
    private val viewModel = ChatViewModel()
    private val state get() = viewModel.state.value

    /** What each row shows, without the user rows' random ids. */
    private val shown
        get() = state.items.map {
            when (it) {
                is ChatItem.User -> "user: ${it.text}"
            }
        }

    @Test
    fun `the chat starts empty and offers the suggestions`() {
        assertEquals(emptyList<ChatItem>(), state.items)
        assertEquals(SUGGESTIONS, state.suggestions)
    }

    @Test
    fun `send adds a trimmed user bubble`() {
        viewModel.onAction(ChatAction.OnSend("  Kahlenberg or Hermannskogel?\n"))

        assertEquals(listOf("user: Kahlenberg or Hermannskogel?"), shown)
    }

    @Test
    fun `a blank message is ignored`() {
        viewModel.onAction(ChatAction.OnSend(" \n\t "))

        assertEquals(emptyList<ChatItem>(), state.items)
    }

    @Test
    fun `the same message twice is two rows`() {
        repeat(2) { viewModel.onAction(ChatAction.OnSend("Easy hike")) }

        assertEquals(listOf("user: Easy hike", "user: Easy hike"), shown)
        assertEquals(
            2,
            state.items
                .map { it.id }
                .distinct()
                .size,
        )
    }
}
