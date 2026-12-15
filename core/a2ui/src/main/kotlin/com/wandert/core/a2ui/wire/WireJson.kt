package com.wandert.core.a2ui.wire

import androidx.a2ui.model.protocol.A2uiClientErrorMessage
import androidx.a2ui.model.protocol.A2uiClientEventMessage
import androidx.a2ui.model.protocol.A2uiClientToServerMessage
import java.time.Instant
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Serializes an outbound message to its v0.9.1 wire JSON. alpha02 exposes no encoder,
 * so the spec shape is built here as plain maps and turned into JSON once.
 *
 * @return One line of JSON: `{"version":"v0.9.1","action":{…}}` or `{"version":"v0.9.1","error":{…}}`.
 */
fun A2uiClientToServerMessage.toWireJson(): String {
    val body = when (this) {
        is A2uiClientEventMessage -> "action" to buildMap {
            put("name", type)
            put("surfaceId", surfaceId)
            put("sourceComponentId", componentId)
            // The spec wants ISO 8601; alpha02 keeps epoch milliseconds.
            put("timestamp", Instant.ofEpochMilli(timestamp).toString())
            put("context", context)
        }
        is A2uiClientErrorMessage -> "error" to buildMap {
            putAll(context)
            put("code", code)
            put("surfaceId", surfaceId)
            put("message", message)
        }
    }
    return mapOf("version" to "v0.9.1", body).toJsonElement().toString()
}

/** A resolved context value (maps, lists, strings, numbers, booleans, null) as JSON; anything else as its text. */
private fun Any?.toJsonElement(): JsonElement =
    when (this) {
        null -> JsonNull
        is JsonElement -> this
        is String -> JsonPrimitive(this)
        is Number -> JsonPrimitive(this)
        is Boolean -> JsonPrimitive(this)
        is Map<*, *> -> JsonObject(
            entries.associate { (key, value) -> key.toString() to value.toJsonElement() },
        )
        is Iterable<*> -> JsonArray(map { it.toJsonElement() })
        is Array<*> -> JsonArray(map { it.toJsonElement() })
        else -> JsonPrimitive(toString())
    }
