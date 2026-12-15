package com.wandert.feature.chat.data.agent

import com.wandert.feature.chat.domain.SUGGESTIONS
import java.io.File
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val CATALOG = "test-catalog"

class ScriptedAgentTest {
    /** The real scripts of the app, read from the module's assets folder. */
    private val agent = ScriptedAgent(
        read = { File("src/main/assets/$it").readText() },
        catalogId = CATALOG,
    )

    private fun action(trail: String, name: String = "select_hike") =
        """{"version":"v0.9.1","action":{"name":"$name","surfaceId":"reply101",""" +
            """"sourceComponentId":"pick0","timestamp":"t","context":{"trail":"$trail"}}}"""

    private fun surfaceOf(line: String) =
        Json.parseToJsonElement(line).jsonObject.run {
            val body = listOf("createSurface", "updateComponents", "updateDataModel").firstNotNullOf { get(it) }
            body.jsonObject
                .getValue("surfaceId")
                .jsonPrimitive.content
        }

    @Test
    fun `a chip streams its script on a surface of its own`() =
        runTest {
            val first = agent.sendMessage("Kahlenberg or Hermannskogel?").toList()
            assertTrue(first.first().contains(""""surfaceId":"reply101","catalogId":"$CATALOG""""))
            assertEquals(setOf("reply101"), first.map(::surfaceOf).toSet())
            assertTrue(first.none { "<SURFACE_ID>" in it || "<CATALOG_ID>" in it })
            assertTrue(first.joinToString().contains("Hermannskogel"))

            assertEquals(
                "reply102",
                surfaceOf(agent.sendMessage("Easy 2-hour hike, U-Bahn, dog-friendly").toList().first()),
            )
        }

    @Test
    fun `every script is valid JSON on one line each`() =
        runTest {
            val trails = listOf(
                "Kahlenberg loop",
                "Steinhofgründe",
                "Lainzer Tiergarten",
                "Kahlenberg",
                "Hermannskogel",
            )
            val picked = trails.associateWith { agent.sendAction(action(it)).toList() }
            // A missing script falls back to the off-topic note, so check each trail got its own.
            picked.forEach { (trail, lines) -> assertTrue(trail, lines.last().contains(""""name":"$trail"""")) }
            (SUGGESTIONS.flatMap { agent.sendMessage(it).toList() } + picked.values.flatten())
                .forEach { Json.parseToJsonElement(it).jsonObject }
        }

    @Test
    fun `anything else gets the off-topic note`() =
        runTest {
            assertTrue(
                agent
                    .sendMessage("Recommend a hiking boot")
                    .toList()
                    .joinToString()
                    .contains("not gear"),
            )
        }

    @Test
    fun `choosing a hike answers with that hike and a start button`() =
        runTest {
            val reply = agent.sendAction(action("Steinhofgründe")).toList().joinToString("\n")
            assertTrue(reply.contains(""""name":"Steinhofgründe""""))
            assertTrue(reply.contains("start_hike"))
        }

    @Test
    fun `an unknown or malformed trail gets the off-topic note, another action nothing`() =
        runTest {
            // A live card tapped after the flip can carry the whole hike instead of its name.
            val wholeHike = action("").replace(""""trail":""""", """"trail":{"name":"Kahlenberg"}""")
            assertTrue(
                agent
                    .sendAction(wholeHike)
                    .toList()
                    .joinToString()
                    .contains("not gear"),
            )
            assertTrue(
                agent
                    .sendAction(action("Mont Blanc"))
                    .toList()
                    .joinToString()
                    .contains("not gear"),
            )
            assertEquals(emptyList<String>(), agent.sendAction(action("Kahlenberg", "other")).toList())
        }

    @Test
    fun `the rogue error is fixed once, on the same surface`() =
        runTest {
            val rogue = agent.sendMessage("rogue agent").toList()
            assertTrue(rogue.joinToString().contains("PayNowWebView"))

            val fix = agent.sendError("reply101", "{}").toList()
            assertEquals(setOf("reply101"), fix.map(::surfaceOf).toSet())
            assertFalse(fix.joinToString().contains("\"component\":\"PayNowWebView\""))
            assertTrue(fix.joinToString().contains("openUrl"))

            assertEquals(emptyList<String>(), agent.sendError("reply101", "{}").toList())
            assertEquals(emptyList<String>(), agent.sendError("__global__", "{}").toList())
        }
}
