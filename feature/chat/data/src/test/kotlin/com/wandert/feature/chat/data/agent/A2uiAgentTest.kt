package com.wandert.feature.chat.data.agent

import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val CATALOG = "test-catalog"

class A2uiAgentTest {
    /** Every turn the model was sent. */
    private val turns = mutableListOf<String>()

    /** Answers the nth message with the nth of [answers]. */
    private fun agent(vararg answers: Flow<String>): A2uiAgent {
        val next = answers.iterator()
        return A2uiAgent(
            session = object : ChatSession {
                override fun send(message: String) =
                    next.next().also { turns += message }
            },
            catalogId = CATALOG,
        )
    }

    private fun error(id: String) =
        """{"version":"v0.9.1","error":{"code":"VALIDATION_FAILED","surfaceId":"$id","message":"Malformed JSON"}}"""

    private fun delete(id: String) =
        """{"version":"v0.9.1","deleteSurface":{"surfaceId":"$id"}}"""

    private fun create(id: String, catalog: String = CATALOG) =
        """{"version":"v0.9.1","createSurface":{"surfaceId":"$id","catalogId":"$catalog"}}"""

    private fun text(id: String) =
        """{"version":"v0.9.1","updateComponents":{"surfaceId":"$id",""" +
            """"components":[{"id":"root","component":"Text","text":"Hi"}]}}"""

    private fun unavailable(id: String) =
        listOf(
            create(id),
            """{"version":"v0.9.1","updateComponents":{"surfaceId":"$id","components":[""" +
                """{"id":"root","component":"Text",""" +
                """"text":"Agent unavailable. Check the connection and ask again."}]}}""",
        )

    private val model = flowOf("```json\n" + create("<SURFACE_ID>", "<CATALOG_ID>") + "\n", text("x") + "\n```")

    @Test
    fun `each reply gets its own surface id and the app's catalog id`() =
        runTest {
            val agent = agent(model, model)
            assertEquals(listOf(create("reply1"), text("reply1")), agent.sendMessage("a").toList())
            assertEquals(listOf(create("reply2"), text("reply2")), agent.sendMessage("b").toList())
        }

    @Test
    fun `an action goes to the model as it is and gets the next reply surface`() =
        runTest {
            val sent = mutableListOf<String>()
            val agent = A2uiAgent(
                session = object : ChatSession {
                    override fun send(message: String) =
                        model.also { sent += message }
                },
                catalogId = CATALOG,
            )
            val action = """{"version":"v0.9.1","action":{"name":"select_hike"}}"""

            assertEquals(listOf(create("reply1"), text("reply1")), agent.sendAction(action).toList())
            assertEquals(listOf(action), sent)
        }

    @Test
    fun `a failure before any message shows the unavailable surface`() =
        runTest {
            val agent = agent(flow { throw IOException("offline") })
            assertEquals(unavailable("unavailable1"), agent.sendMessage("a").toList())
        }

    @Test
    fun `a failure mid-reply deletes the partial surface first`() =
        runTest {
            val agent = agent(
                flow {
                    emit(create("x") + "\n" + text("x").take(30))
                    throw IOException("timeout")
                },
            )
            assertEquals(
                listOf(create("reply1"), """{"version":"v0.9.1","deleteSurface":{"surfaceId":"reply1"}}""") +
                    unavailable("unavailable1"),
                agent.sendMessage("a").toList(),
            )
        }

    @Test
    fun `a reply without JSON shows the unavailable surface`() =
        runTest {
            val agent = agent(flowOf("I only help with trails."))
            assertEquals(unavailable("unavailable1"), agent.sendMessage("a").toList())
        }

    @Test
    fun `an error goes to the model once and its fix replaces the same reply`() =
        runTest {
            val agent = agent(model, model)
            agent.sendMessage("a").toList()

            assertEquals(listOf(create("reply1"), text("reply1")), agent.sendError("reply1", error("reply1")).toList())
            assertEquals(listOf("a", error("reply1")), turns)
        }

    @Test
    fun `an error after the fix replaces the reply with the unavailable surface, once`() =
        runTest {
            val agent = agent(model, model)
            agent.sendMessage("a").toList()
            agent.sendError("reply1", error("reply1")).toList()

            assertEquals(
                listOf(delete("reply1")) + unavailable("unavailable1"),
                agent.sendError("reply1", error("reply1")).toList(),
            )
            assertEquals(emptyList<String>(), agent.sendError("reply1", error("reply1")).toList())
            assertEquals(2, turns.size)
        }

    @Test
    fun `more errors of the same broken answer before its fix arrives are ignored`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val agent = agent(
                model,
                flow {
                    gate.await()
                    emitAll(model)
                },
            )
            agent.sendMessage("a").toList()
            val fix = async(UnconfinedTestDispatcher(testScheduler)) {
                agent.sendError("reply1", error("reply1")).toList()
            }

            assertEquals(emptyList<String>(), agent.sendError("reply1", error("reply1")).toList())
            gate.complete(Unit)
            assertEquals(listOf(create("reply1"), text("reply1")), fix.await())
            assertEquals(2, turns.size)
        }

    @Test
    fun `a parse error on __global__ goes to the latest reply`() =
        runTest {
            val agent = agent(model, model, model)
            agent.sendMessage("a").toList()
            agent.sendMessage("b").toList()

            assertEquals(create("reply2"), agent.sendError("__global__", error("__global__")).toList().first())
        }

    @Test
    fun `a parse error on __global__ skips a reply still waiting for its turn`() =
        runTest {
            val restOfAnswer = CompletableDeferred<Unit>()
            val agent = agent(
                flow {
                    emit(create("x"))
                    restOfAnswer.await()
                },
                model,
                model,
            )
            val scope = UnconfinedTestDispatcher(testScheduler)
            async(scope) { agent.sendMessage("a").toList() }
            async(scope) { agent.sendMessage("b").toList() }
            val fix = async(scope) { agent.sendError("__global__", error("__global__")).toList() }
            restOfAnswer.complete(Unit)

            assertEquals(listOf(create("reply1"), text("reply1")), fix.await())
        }

    @Test
    fun `an error on the app's own surface is ignored`() =
        runTest {
            val agent = agent(model)
            agent.sendMessage("a").toList()

            assertEquals(emptyList<String>(), agent.sendError("progress", error("progress")).toList())
            assertEquals(listOf("a"), turns)
        }

    @Test
    fun `an object left open at the end still goes to the app, so it can report it`() =
        runTest {
            val open = create("x").dropLast(1) + text("x")
            val agent = agent(flowOf(open))
            assertEquals(listOf(open.replace("\"x\"", "\"reply1\"")), agent.sendMessage("a").toList())
        }

    @Test
    fun `the rest of a broken answer doesn't count as its fix`() =
        runTest {
            val restOfAnswer = CompletableDeferred<Unit>()
            val fixReady = CompletableDeferred<Unit>()
            val agent = agent(
                flow {
                    emit(create("x"))
                    restOfAnswer.await()
                    emit(text("x"))
                },
                flow {
                    fixReady.await()
                    emitAll(model)
                },
            )
            val answer = async(UnconfinedTestDispatcher(testScheduler)) { agent.sendMessage("a").toList() }
            val fix = async(UnconfinedTestDispatcher(testScheduler)) {
                agent.sendError("reply1", error("reply1")).toList()
            }
            restOfAnswer.complete(Unit)
            answer.await()

            assertEquals(emptyList<String>(), agent.sendError("reply1", error("reply1")).toList())
            fixReady.complete(Unit)
            assertEquals(listOf(create("reply1"), text("reply1")), fix.await())
        }

    @Test
    fun `an error waiting for an answer that then fails is dropped`() =
        runTest {
            val fail = CompletableDeferred<Unit>()
            val agent = agent(
                flow {
                    emit(create("x"))
                    fail.await()
                    throw IOException("offline")
                },
                model,
            )
            val answer = async(UnconfinedTestDispatcher(testScheduler)) { agent.sendMessage("a").toList() }
            val fix = async(UnconfinedTestDispatcher(testScheduler)) {
                agent.sendError("reply1", error("reply1")).toList()
            }
            fail.complete(Unit)

            assertEquals(listOf(create("reply1"), delete("reply1")) + unavailable("unavailable1"), answer.await())
            assertEquals(emptyList<String>(), fix.await())
            assertEquals(listOf("a"), turns)
        }

    @Test
    fun `an error while the fix streams gives up and drops the rest of the fix`() =
        runTest {
            val restOfFix = CompletableDeferred<Unit>()
            val agent = agent(
                model,
                flow {
                    emit(create("x"))
                    restOfFix.await()
                    emit(text("x"))
                },
            )
            agent.sendMessage("a").toList()
            val fix = async(UnconfinedTestDispatcher(testScheduler)) {
                agent.sendError("reply1", error("reply1")).toList()
            }

            assertEquals(
                listOf(delete("reply1")) + unavailable("unavailable1"),
                agent.sendError("reply1", error("reply1")).toList(),
            )
            restOfFix.complete(Unit)
            assertEquals(listOf(create("reply1")), fix.await())
        }
}
