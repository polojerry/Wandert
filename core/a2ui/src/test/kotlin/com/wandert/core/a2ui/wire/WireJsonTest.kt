package com.wandert.core.a2ui.wire

import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WireJsonTest {
    private fun JsonObject.obj(key: String) =
        getValue(key).jsonObject

    private fun JsonObject.str(key: String) =
        getValue(key).jsonPrimitive.content

    @Test
    fun `an action carries its name, source, ISO timestamp and resolved context`() {
        val json = A2uiClientEventMessage("select_hike", "reply1", "pick", 42L, mapOf("trail" to "Leopoldsberg"), null)
            .toWireJson()

        val o = Json.parseToJsonElement(json).jsonObject
        assertEquals("v0.9.1", o.str("version"))
        val action = o.obj("action")
        assertEquals("select_hike", action.str("name"))
        assertEquals("reply1", action.str("surfaceId"))
        assertEquals("pick", action.str("sourceComponentId"))
        assertEquals("1970-01-01T00:00:00.042Z", action.str("timestamp"))
        assertEquals("Leopoldsberg", action.obj("context").str("trail"))
    }

    @Test
    fun `a nested context keeps its arrays, objects and numbers`() {
        val hike = mapOf("name" to "Leopoldsberg", "km" to 6.5, "points" to listOf(170, 300), "open" to true)
        val json = A2uiClientEventMessage("start_hike", "reply1", "go", 0L, mapOf("trail" to hike), null).toWireJson()

        val trail = Json
            .parseToJsonElement(json)
            .jsonObject
            .obj("action")
            .obj("context")
            .obj("trail")
        assertEquals(listOf(170, 300), trail.getValue("points").jsonArray.map { it.jsonPrimitive.int })
        assertEquals("6.5", trail.getValue("km").toString())
        assertEquals("true", trail.getValue("open").toString())
        assertEquals("Leopoldsberg", trail.str("name"))
    }

    @Test
    fun `an error keeps code, surface, message and flattens its context`() {
        val json = A2uiClientErrorMessage(
            "VALIDATION_FAILED",
            "reply2",
            "Component type 'Map' not found",
            mapOf("path" to "/components/map"),
        ).toWireJson()

        val error = Json.parseToJsonElement(json).jsonObject.obj("error")
        assertEquals("VALIDATION_FAILED", error.str("code"))
        assertEquals("reply2", error.str("surfaceId"))
        assertEquals("Component type 'Map' not found", error.str("message"))
        assertEquals("/components/map", error.str("path"))
        assertFalse("\\/" in json) // slashes stay as sent
    }
}
