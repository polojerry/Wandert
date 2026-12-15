package com.wandert.feature.chat.data.hike

import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.currentTime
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
import org.junit.Test

private fun json(line: String) =
    Json.parseToJsonElement(line).jsonObject

private fun JsonObject.obj(key: String) =
    getValue(key).jsonObject

private fun JsonObject.str(key: String) =
    getValue(key).jsonPrimitive.content

private fun value(line: String) =
    json(line).obj("updateDataModel").obj("value")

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

    /** The walk's data updates, after the three lines that draw the progress surface. */
    private suspend fun steps(context: Map<String, Any?>) =
        tracker
            .track(context)!!
            .toList()
            .drop(3)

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
            assertEquals(2_000L, currentTime) // three points, two seconds between them
        }

    @Test
    fun `names with quotes or line breaks stay valid JSON`() =
        runTest {
            val name = "Nasenweg \"steep\"\nLeopoldsberg"
            val lines = track("name" to name, "junctions" to listOf(name))!!.toList()
            assertEquals(name, value(lines[2]).str("name"))
            assertEquals(name, value(lines[3]).str("nextJunction"))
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
