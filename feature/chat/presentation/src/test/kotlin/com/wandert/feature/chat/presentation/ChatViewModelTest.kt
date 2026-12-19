package com.wandert.feature.chat.presentation

import androidx.a2ui.compose.runtime.A2uiMessageProcessor
import androidx.a2ui.compose.ui.A2uiCatalog
import androidx.a2ui.model.processor.A2uiMessageParser
import androidx.a2ui.model.processor.A2uiMessageProcessor as Processor
import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import androidx.a2ui.model.protocol.A2uiClientToServerMessage
import androidx.a2ui.model.protocol.A2uiCreateSurfaceMessage
import androidx.a2ui.model.protocol.A2uiDeleteSurfaceMessage
import androidx.a2ui.model.protocol.A2uiException
import com.wandert.core.a2ui.catalog.WANDERT_CATALOG_ID
import com.wandert.core.a2ui.wire.toWireJson
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.AgentSwitch
import com.wandert.feature.chat.domain.HikeTracker
import com.wandert.feature.chat.domain.SUGGESTIONS
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ChatViewModelTest {
    /** Each sent message or action gets the next reply; the test feeds its lines, then closes it. */
    private class FakeAgent : AgentSource {
        val sent = mutableListOf<String>()
        val actions = mutableListOf<String>()
        val replies = ArrayDeque<Channel<String>>()

        fun nextReply() =
            Channel<String>(Channel.UNLIMITED).also { replies += it }

        override fun sendMessage(text: String): Flow<String> {
            sent += text
            return replies.removeFirst().consumeAsFlow()
        }

        override fun sendAction(actionJson: String): Flow<String> {
            actions += actionJson
            return replies.removeFirst().consumeAsFlow()
        }

        val errors = mutableListOf<Pair<String, String>>()

        /** The next reply, or none if the test opened none. */
        override fun sendError(surfaceId: String, errorJson: String): Flow<String> {
            errors += surfaceId to errorJson
            return replies.removeFirstOrNull()?.consumeAsFlow() ?: emptyFlow()
        }
    }

    private val agent = FakeAgent()
    private val script = FakeAgent()

    private fun switch() =
        AgentSwitch(live = agent, script = script)

    /** Walks a trail named "walkable" along the next walk the test opened; anything else can't be walked. */
    private class FakeTracker : HikeTracker {
        val walks = ArrayDeque<Channel<String>>()

        fun nextWalk() =
            Channel<String>(Channel.UNLIMITED).also { walks += it }

        override fun track(context: Map<String, Any?>) =
            if (context["trail"] == "walkable") walks.removeFirst().consumeAsFlow() else null

        val controls = mutableListOf<String>()

        override fun togglePause() {
            controls += "pause"
        }

        override fun end() {
            controls += "end"
        }
    }

    private val tracker = FakeTracker()

    // An empty catalog under our id: enough to create surfaces, and needs no Android context.
    private val processor = A2uiMessageProcessor(catalogs = listOf(A2uiCatalog(WANDERT_CATALOG_ID, emptyList())))
    private lateinit var viewModel: ChatViewModel
    private val state get() = viewModel.state.value

    /** What each row shows, without the user rows' random ids. */
    private val shown
        get() = state.items.map {
            when (it) {
                is ChatItem.User -> "user: ${it.text}"
                is ChatItem.Agent -> "surface: ${it.surfaceId}"
            }
        }

    private fun create(id: String) =
        "create $id"

    private fun delete(id: String) =
        "delete $id"

    /**
     * Reads the lines [create] and [delete] write. The library's parser can't run in JVM tests: it uses Android's
     * JsonReader, which is only a stub there.
     */
    private val parser = A2uiMessageParser<String> { line ->
        val (verb, id) = line.split(" ").takeIf { it.size == 2 } ?: listOf("", "")
        when (verb) {
            "create" -> A2uiCreateSurfaceMessage(id, WANDERT_CATALOG_ID)
            "delete" -> A2uiDeleteSurfaceMessage(id)
            else -> throw A2uiException.A2uiValidationException("Malformed JSON message", "/")
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = ChatViewModel(switch(), tracker, processor, parser)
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
    fun `createSurface adds a row and thinking stops at the first message`() {
        val reply = agent.nextReply()
        viewModel.onAction(ChatAction.OnSend("Easy hike"))
        assertTrue(state.isThinking)

        reply.trySend(create("reply1"))

        assertEquals(listOf("user: Easy hike", "surface: reply1"), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `deleteSurface removes its row`() {
        agent.nextReply().apply {
            trySend(create("reply1"))
            trySend(delete("reply1"))
            close()
        }
        viewModel.onAction(ChatAction.OnSend("Easy hike"))

        assertEquals(listOf("user: Easy hike"), shown)
    }

    @Test
    fun `a repeated createSurface keeps one row`() {
        agent.nextReply().apply {
            trySend(create("reply1"))
            trySend(create("reply1"))
            close()
        }
        viewModel.onAction(ChatAction.OnSend("Easy hike"))

        assertEquals(listOf("user: Easy hike", "surface: reply1"), shown)
    }

    @Test
    fun `an empty reply stops thinking`() {
        agent.nextReply().close()
        viewModel.onAction(ChatAction.OnSend("Easy hike"))

        assertFalse(state.isThinking)
    }

    @Test
    fun `a line that isn't A2UI adds no row and is reported by the processor`() =
        runBlocking {
            val error = async(start = CoroutineStart.UNDISPATCHED) {
                withTimeout(5_000) { processor.outboundEvents.first() }
            }
            agent.nextReply().apply {
                trySend("not json")
                close()
            }
            viewModel.onAction(ChatAction.OnSend("Easy hike"))

            assertEquals(listOf("user: Easy hike"), shown)
            assertTrue(error.await() is A2uiClientErrorMessage)
        }

    @Test
    fun `the chat starts live and the switch picks who gets the next message`() {
        assertFalse(viewModel.scripted.value)
        agent.nextReply()
        viewModel.onAction(ChatAction.OnSend("live"))

        script.nextReply()
        viewModel.onAction(ChatAction.OnScriptedChange(true))
        assertTrue(viewModel.scripted.value)
        viewModel.onAction(ChatAction.OnSend("canned"))

        assertEquals(listOf("live"), agent.sent)
        assertEquals(listOf("canned"), script.sent)
    }

    /** The real processor, with outbound events the test emits itself, as a tap on a surface would. */
    private class TappableProcessor(real: Processor) : Processor by real {
        override val outboundEvents = MutableSharedFlow<A2uiClientToServerMessage>(extraBufferCapacity = 1)
    }

    private fun tappableViewModel() =
        TappableProcessor(processor).also {
            viewModel = ChatViewModel(switch(), tracker, it, parser)
        }

    @Test
    fun `a tap calls sendAction with the wire JSON and shows thinking, without a user row`() {
        val taps = tappableViewModel()
        agent.nextReply()
        val tap = A2uiClientEventMessage("select_hike", "reply1", "pick", 42L, mapOf("trail" to "Leopoldsberg"), null)

        assertTrue(taps.outboundEvents.tryEmit(tap))

        assertEquals(listOf(tap.toWireJson()), agent.actions)
        assertTrue(state.isThinking)
        assertEquals(emptyList<ChatItem>(), state.items)
    }

    @Test
    fun `the reply to a tap shows as a new surface`() {
        val taps = tappableViewModel()
        val reply = agent.nextReply()

        taps.outboundEvents.tryEmit(A2uiClientEventMessage("select_hike", "reply1", "pick", 42L, emptyMap(), null))
        reply.trySend(create("reply2"))

        assertEquals(listOf("surface: reply2"), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a processor error goes to sendError with its surface and wire JSON, and its fix shows`() {
        val taps = tappableViewModel()
        val fix = agent.nextReply()
        val error = A2uiClientErrorMessage("VALIDATION_FAILED", "reply1", "Malformed JSON", mapOf("path" to "/"))

        assertTrue(taps.outboundEvents.tryEmit(error))
        assertTrue(state.isThinking)
        fix.trySend(create("reply1"))

        assertEquals(listOf("reply1" to error.toWireJson()), agent.errors)
        assertEquals(emptyList<String>(), agent.actions)
        assertEquals(listOf("surface: reply1"), shown)
        assertFalse(state.isThinking)
    }

    @Test
    fun `an ignored error keeps thinking while the fix is on its way`() {
        val taps = tappableViewModel()
        val fix = agent.nextReply()
        val error = A2uiClientErrorMessage("VALIDATION_FAILED", "reply1", "Malformed JSON", mapOf("path" to "/"))

        taps.outboundEvents.tryEmit(error)
        taps.outboundEvents.tryEmit(error) // no reply left: ignored

        assertTrue(state.isThinking)
        fix.trySend(create("reply1"))
        assertFalse(state.isThinking)
    }

    private fun startHike(trail: String) =
        A2uiClientEventMessage("start_hike", "reply1", "start", 42L, mapOf("trail" to trail), null)

    @Test
    fun `a walkable start_hike shows the walk without the agent or thinking`() {
        val taps = tappableViewModel()
        val walk = tracker.nextWalk()

        assertTrue(taps.outboundEvents.tryEmit(startHike("walkable")))
        walk.trySend(create("progress"))

        assertEquals(listOf("surface: progress"), shown)
        assertEquals(emptyList<String>(), agent.actions)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a start_hike that can't be walked goes to the agent`() {
        val taps = tappableViewModel()
        agent.nextReply()
        val tap = startHike("broken")

        assertTrue(taps.outboundEvents.tryEmit(tap))

        assertEquals(listOf(tap.toWireJson()), agent.actions)
    }

    @Test
    fun `pause_hike and end_hike go to the tracker, not the agent`() {
        val taps = tappableViewModel()
        agent.nextReply() // open, so a tap sent to the agent fails the asserts below
        agent.nextReply()

        taps.outboundEvents.tryEmit(A2uiClientEventMessage("pause_hike", "progress", "pause", 1L, emptyMap(), null))
        taps.outboundEvents.tryEmit(A2uiClientEventMessage("end_hike", "progress", "end", 2L, emptyMap(), null))

        assertEquals(listOf("pause", "end"), tracker.controls)
        assertEquals(emptyList<String>(), agent.actions)
        assertFalse(state.isThinking)
    }

    @Test
    fun `a new hike stops the old walk and keeps one progress row`() {
        val taps = tappableViewModel()
        val first = tracker.nextWalk()
        val second = tracker.nextWalk()
        taps.outboundEvents.tryEmit(startHike("walkable"))
        first.trySend(create("progress"))

        taps.outboundEvents.tryEmit(startHike("walkable"))
        second.trySend(create("progress"))

        assertEquals(listOf("surface: progress"), shown)
        // Cancelling the collector cancels the channel it consumed.
        assertFalse(first.trySend(create("stale")).isSuccess)
    }

    /** Each wire entry as `↓ line` or `↑ json`. */
    private val wire get() = state.wire.entries.map { "${if (it.outbound) "↑" else "↓"} ${it.json}" }

    @Test
    fun `the wire logs every line in and every event out, in order, but not the app's own deletes`() {
        val taps = tappableViewModel()
        val reply = agent.nextReply()
        val walk = tracker.nextWalk()
        val error = A2uiClientErrorMessage("RUNTIME_ERROR", "reply1", "boom", emptyMap())
        val start = startHike("walkable")

        viewModel.onAction(ChatAction.OnSend("Easy hike"))
        reply.trySend(create("reply1"))
        reply.trySend("not json")
        taps.outboundEvents.tryEmit(error)
        taps.outboundEvents.tryEmit(start)
        walk.trySend(create("progress"))
        walk.trySend(create("progress"))

        assertEquals(
            listOf(
                "↓ create reply1",
                "↓ not json",
                "↑ ${error.toWireJson()}",
                "↑ ${start.toWireJson()}",
                "↓ create progress",
                "↓ create progress",
            ),
            wire,
        )
    }
}
