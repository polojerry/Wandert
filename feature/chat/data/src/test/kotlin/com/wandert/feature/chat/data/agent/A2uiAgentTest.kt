package com.wandert.feature.chat.data.agent

import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private const val CATALOG = "test-catalog"

class A2uiAgentTest {
    /** Answers the nth message with the nth of [answers]. */
    private fun agent(vararg answers: Flow<String>): A2uiAgent {
        val next = answers.iterator()
        return A2uiAgent(
            session = object : ChatSession {
                override fun send(message: String) =
                    next.next()
            },
            catalogId = CATALOG,
        )
    }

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
}
