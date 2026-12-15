package com.wandert.feature.chat.data.hike

import java.time.LocalTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

private fun json(line: String) =
    Json.parseToJsonElement(line).jsonObject

private fun JsonObject.obj(key: String) =
    getValue(key).jsonObject

private fun JsonObject.str(key: String) =
    getValue(key).jsonPrimitive.content

private fun JsonObject.components() =
    obj("updateComponents").getValue("components").jsonArray.map { it.jsonObject }

class FakeWalkTest {
    private val trail = Trail(
        name = "Nasenweg to Leopoldsberg",
        km = 7.0,
        points = listOf(190, 220, 260, 310, 360, 410, 440, 420, 370, 300, 240, 200),
        junctions = listOf("Kahlenbergerdorf", "Nasenweg", "Leopoldsberg"),
    )
    private val now = LocalTime.of(10, 0)

    private fun progress(step: Int): JsonObject {
        val update = json(walkStep(trail, step, now)).obj("updateDataModel")
        assertEquals("progress", update.str("surfaceId"))
        assertEquals("/progress", update.str("path"))
        return update.obj("value")
    }

    @Test
    fun `first step is the trailhead`() {
        val p = progress(0)
        assertEquals(0.0, p.getValue("kmDone").jsonPrimitive.double, 1e-9)
        assertEquals(7.0, p.getValue("kmLeft").jsonPrimitive.double, 1e-9)
        assertEquals(0, p.getValue("positionIndex").jsonPrimitive.int)
        assertEquals("Kahlenbergerdorf", p.str("nextJunction"))
        assertEquals("11:45", p.str("eta")) // 7 km at 4 km/h = 105 min
    }

    @Test
    fun `last step is the end of the route`() {
        val p = progress(trail.points.lastIndex)
        assertEquals(7.0, p.getValue("kmDone").jsonPrimitive.double, 1e-9)
        assertEquals(0.0, p.getValue("kmLeft").jsonPrimitive.double, 1e-9)
        assertEquals(trail.points.lastIndex, p.getValue("positionIndex").jsonPrimitive.int)
        assertEquals("Leopoldsberg", p.str("nextJunction"))
        assertEquals("10:00", p.str("eta"))
    }

    @Test
    fun `distances are rounded to two decimals`() {
        val p = progress(1) // 7 km / 11 steps = 0.6363… km
        assertEquals("0.64", p.getValue("kmDone").toString())
        assertEquals("6.36", p.getValue("kmLeft").toString())
    }

    @Test
    fun `junctions advance in order along the walk`() {
        val seen = trail.points.indices
            .map { progress(it).str("nextJunction") }
            .distinct()
        assertEquals(trail.junctions, seen)
    }

    private fun summaryValue(step: Int, id: String): String =
        json(summary(trail, step)).components().first { it.str("id") == "summary" }.str(id)

    @Test
    fun `the summary counts only the walked part`() {
        // Before the summit: 190 → 310 m in three steps, 120 m up; 7 km × 3/11 = 1.91 km at 4 km/h = 29 min
        assertEquals("1.91 km", summaryValue(3, "distance"))
        assertEquals("0:29 h", summaryValue(3, "time"))
        assertEquals("+120 m", summaryValue(3, "ascent"))
        assertEquals("310 m", summaryValue(3, "highest"))
    }

    @Test
    fun `the summary of the whole route counts no descent as ascent`() {
        assertEquals("1:45 h", summaryValue(trail.points.lastIndex, "time"))
        assertEquals("+250 m", summaryValue(trail.points.lastIndex, "ascent"))
    }
}
