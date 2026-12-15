package com.wandert.feature.chat.data.hike

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private fun json(line: String) =
    Json.parseToJsonElement(line).jsonObject

private fun JsonObject.obj(key: String) =
    getValue(key).jsonObject

private fun JsonObject.str(key: String) =
    getValue(key).jsonPrimitive.content

private fun value(line: String) =
    json(line).obj("updateDataModel").obj("value")

/** The component [id] in an updateComponents [line]. */
private fun component(line: String, id: String): JsonObject =
    json(line)
        .obj("updateComponents")
        .getValue("components")
        .jsonArray
        .map { it.jsonObject }
        .first { it.str("id") == id }

private fun children(line: String, id: String): List<String> =
    component(line, id).getValue("children").jsonArray.map { it.jsonPrimitive.content }

private fun action(line: String, id: String): String =
    component(line, id).obj("action").obj("event").str("name")

@OptIn(ExperimentalCoroutinesApi::class)
class FakeHikeTrackerTest {
    private val tracker = FakeHikeTracker("test-catalog")
    private val hike = mapOf(
        "name" to "Leopoldsberg",
        "km" to 6.5,
        "points" to listOf(170, 300.4, 425),
        "junctions" to listOf("Nasenweg", "Burg"),
    )

    private fun track(vararg changes: Pair<String, Any?>) =
        tracker.track(mapOf("trail" to hike + changes))

    /** The walk's data updates, between the three lines that draw the progress surface and the summary. */
    private suspend fun steps(context: Map<String, Any?>) =
        tracker
            .track(context)!!
            .toList()
            .drop(3)
            .dropLast(1)

    /** Starts the walk and collects its lines: the surface (3) and the first step at once, then a step a second. */
    private fun TestScope.walk(lines: MutableList<String>) =
        backgroundScope.launch { track()!!.toList(lines) }.also { runCurrent() }

    @Test
    fun `the progress surface is drawn with the trail before the walk`() =
        runTest {
            val (create, components, trail) = track()!!.toList().map(::json)
            val surface = create.obj("createSurface")
            assertEquals("progress", surface.str("surfaceId"))
            assertEquals("test-catalog", surface.str("catalogId"))
            assertEquals("progress", components.obj("updateComponents").str("surfaceId"))
            val data = trail.obj("updateDataModel")
            assertEquals("/trail", data.str("path"))
            val value = data.obj("value")
            assertEquals("Leopoldsberg", value.str("name"))
            assertEquals(listOf(170, 300, 425), value.getValue("points").jsonArray.map { it.jsonPrimitive.int })
        }

    @Test
    fun `a hike is walked one step per elevation point`() =
        runTest {
            assertEquals(3, steps(mapOf("trail" to hike)).size)
        }

    @Test
    fun `the walk takes a second per step`() =
        runTest {
            track()!!.toList()
            assertEquals(3_000L, currentTime) // three points, then the summary
        }

    @Test
    fun `the progress surface has Pause and End hike buttons`() =
        runTest {
            val components = track()!!.toList()[1]
            assertTrue("controls" in children(components, "root"))
            assertEquals(listOf("pause", "end"), children(components, "controls"))
            assertEquals("pause_hike", action(components, "pause"))
            assertEquals("end_hike", action(components, "end"))
            assertEquals("Pause", component(components, "pauseLabel").str("text"))
        }

    @Test
    fun `pause holds the walk until it is resumed`() =
        runTest {
            val lines = mutableListOf<String>()
            walk(lines)

            tracker.togglePause()
            runCurrent()
            assertEquals("Resume", component(lines.last(), "pauseLabel").str("text"))
            val paused = lines.size
            advanceTimeBy(10_000)
            assertEquals(paused, lines.size)

            tracker.togglePause()
            runCurrent()
            assertEquals("Pause", component(lines.last(), "pauseLabel").str("text"))
            advanceTimeBy(1_001)
            assertEquals(1, value(lines.last()).getValue("positionIndex").jsonPrimitive.int)
        }

    @Test
    fun `pausing and resuming does not hurry the walk`() =
        runTest {
            val lines = mutableListOf<String>()
            walk(lines)

            repeat(10) {
                tracker.togglePause()
                runCurrent()
            }

            assertEquals(1, lines.count { "positionIndex" in it && "updateDataModel" in it })
        }

    @Test
    fun `ending mid-walk shows the summary of what was walked and stops`() =
        runTest {
            val lines = mutableListOf<String>()
            val job = walk(lines)
            advanceTimeBy(1_001) // the second of three points

            tracker.end()
            runCurrent()

            assertEquals(listOf("summary", "profile"), children(lines.last(), "root"))
            assertEquals("3.25 km", component(lines.last(), "summary").str("distance"))
            assertTrue(job.isCompleted)
        }

    @Test
    fun `a paused walk can be ended`() =
        runTest {
            val lines = mutableListOf<String>()
            val job = walk(lines)
            tracker.togglePause()
            runCurrent()

            tracker.end()
            runCurrent()

            assertEquals(listOf("summary", "profile"), children(lines.last(), "root"))
            assertTrue(job.isCompleted)
        }

    @Test
    fun `the end of the route shows the summary of the whole hike`() =
        runTest {
            val summary = component(track()!!.toList().last(), "summary")
            assertEquals("HikeSummary", summary.str("component"))
            assertEquals("Leopoldsberg", summary.str("name"))
            assertEquals("6.5 km", summary.str("distance"))
        }

    @Test
    fun `ending on the last step shows the summary at once`() =
        runTest {
            val lines = mutableListOf<String>()
            val job = walk(lines)
            advanceTimeBy(2_001)

            tracker.end()
            runCurrent()

            assertEquals("6.5 km", component(lines.last(), "summary").str("distance"))
            assertTrue(job.isCompleted)
        }

    @Test
    fun `a hike started after an ended one walks`() =
        runTest {
            walk(mutableListOf())
            tracker.end()
            runCurrent()

            assertEquals(3, steps(mapOf("trail" to hike)).size)
        }

    @Test
    fun `names with quotes or line breaks stay valid JSON`() =
        runTest {
            val name = "Nasenweg \"steep\"\nLeopoldsberg"
            val lines = track("name" to name, "junctions" to listOf(name))!!.toList()
            assertEquals(name, value(lines[2]).str("name"))
            assertEquals(name, value(lines[3]).str("nextJunction"))
            assertEquals(name, component(lines.last(), "summary").str("name"))
        }

    @Test
    fun `without a hike there is no walk`() {
        assertNull(tracker.track(emptyMap()))
        assertNull(tracker.track(mapOf("trailId" to "kahlenberg")))
    }

    @Test
    fun `a generated hike is walked along its own data`() =
        runTest {
            val steps = steps(
                mapOf("trail" to hike),
            ).map(::value)
            assertEquals(listOf(0.0, 3.25, 6.5), steps.map { it.getValue("kmDone").jsonPrimitive.double })
            assertEquals(listOf("Nasenweg", "Nasenweg", "Burg"), steps.map { it.str("nextJunction") })
        }

    @Test
    fun `a broken generated hike has no walk`() {
        assertNotNull(track())
        listOf(
            "km" to null,
            "km" to "6.5",
            "km" to 0,
            "km" to -3,
            "km" to 1000,
            "km" to Double.NaN,
            "points" to null,
            "points" to listOf(200),
            "points" to List(41) { 200 },
            "points" to listOf(200, "300"),
            "points" to listOf(200, Double.NaN),
            "points" to listOf(200, Double.POSITIVE_INFINITY),
            "junctions" to null,
            "junctions" to emptyList<String>(),
            "junctions" to listOf(" "),
            "junctions" to listOf(1),
        ).forEach { assertNull("$it", track(it)) }
        assertNull(tracker.track(mapOf("trail" to "kahlenberg")))
    }
}
