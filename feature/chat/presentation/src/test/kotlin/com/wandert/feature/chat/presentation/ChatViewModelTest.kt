package com.wandert.feature.chat.presentation

import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.SUGGESTIONS
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatViewModelTest {
    /** Each sent message gets the next reply; the test feeds its chunks, then closes it. */
    private class FakeAgent : AgentSource {
        val sent = mutableListOf<String>()
        val replies = ArrayDeque<Channel<String>>()

        fun nextReply() =
            Channel<String>(Channel.UNLIMITED).also { replies += it }

        override fun sendMessage(text: String): Flow<String> {
            sent += text
            return replies.removeFirst().consumeAsFlow()
        }
    }

    private val agent = FakeAgent()
    private lateinit var viewModel: ChatViewModel
    private val state get() = viewModel.state.value

    /** What each row shows, without its random id. */
    private val shown
        get() = state.items.map {
            when (it) {
                is ChatItem.User -> "user: ${it.text}"
                is ChatItem.AgentText -> "agent: ${it.text}"
                is ChatItem.Unavailable -> "unavailable"
            }
        }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = ChatViewModel(agent)
    }

    @After
    fun tearDown() =
        Dispatchers.resetMain()

    @Test
    fun `the chat starts empty and offers the suggestions`() {
        assertEquals(emptyList<ChatItem>(), state.items)
        assertEquals(SUGGESTIONS, state.suggestions)
        assertFalse(state.isThinking)
    }

    @Test
    fun `send adds a trimmed user bubble and sends the trimmed text`() {
        agent.nextReply()
        viewModel.onAction(ChatAction.OnSend("  Kahlenberg or Hermannskogel?\n"))

        assertEquals(listOf("user: Kahlenberg or Hermannskogel?"), shown)
        assertEquals(listOf("Kahlenberg or Hermannskogel?"), agent.sent)
    }

    @Test
    fun `a blank message is ignored and not sent`() {
        viewModel.onAction(ChatAction.OnSend(" \n\t "))

        assertEquals(emptyList<ChatItem>(), state.items)
        assertEquals(emptyList<String>(), agent.sent)
    }

    @Test
    fun `chunks stream into one row and thinking stops at the first one`() {
        val reply = agent.nextReply()
        viewModel.onAction(ChatAction.OnSend("Easy hike"))
        assertTrue(state.isThinking)

        reply.trySend("Try ")
        assertFalse(state.isThinking)
        reply.trySend("Kahlenberg.")
        reply.close()

        assertEquals(listOf("user: Easy hike", "agent: Try Kahlenberg."), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a failure before any chunk shows the fallback and stops thinking`() {
        agent.nextReply().close(IOException("offline"))
        viewModel.onAction(ChatAction.OnSend("Easy hike"))

        assertEquals(listOf("user: Easy hike", "unavailable"), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a failure mid-reply replaces the partial text with the fallback`() {
        val reply = agent.nextReply()
        viewModel.onAction(ChatAction.OnSend("Easy hike"))
        reply.trySend("Try ")
        reply.close(IOException("timeout"))

        assertEquals(listOf("user: Easy hike", "unavailable"), shown)
    }

    @Test
    fun `a blank reply shows the fallback`() {
        agent.nextReply().apply {
            trySend(" \n")
            close()
        }
        viewModel.onAction(ChatAction.OnSend("Easy hike"))

        assertEquals(listOf("user: Easy hike", "unavailable"), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a reply that finishes after a later message keeps its own row`() {
        val slow = agent.nextReply()
        agent.nextReply().apply {
            trySend("fast answer")
            close()
        }
        viewModel.onAction(ChatAction.OnSend("slow"))
        viewModel.onAction(ChatAction.OnSend("fast"))
        slow.trySend("slow answer")
        slow.close()

        assertEquals(listOf("user: slow", "user: fast", "agent: fast answer", "agent: slow answer"), shown)
        assertEquals(
            "every row has its own id",
            4,
            state.items
                .map { it.id }
                .toSet()
                .size,
        )
    }
}
