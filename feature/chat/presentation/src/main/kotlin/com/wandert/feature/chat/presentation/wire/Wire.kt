package com.wandert.feature.chat.presentation.wire

import androidx.compose.runtime.Immutable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Every message that went over the wire, oldest first: lines in from the agent or the
 * walk (↓), surface events out (↑).
 *
 * @property entries The messages, oldest first.
 */
@Immutable
data class Wire(val entries: List<Entry> = emptyList()) {
    /**
     * One message exactly as it was sent.
     *
     * @property outbound True for an event the app sent (↑), false for a line it received (↓).
     * @property json The message as it went over the wire, unparseable text included.
     */
    data class Entry(val outbound: Boolean, val json: String) {
        /**
         * The message kind plus its name and surface, such as `updateComponents reply1` or
         * `action start_hike reply1`.
         */
        val summary: String by lazy { summarize(json) }

        /** [json] indented for reading, worked out the first time a row is expanded. */
        val pretty: String by lazy { prettyJson(json) }
    }

    /** How many messages the app sent. */
    val outCount: Int get() = entries.count { it.outbound }

    /** How many messages the app received. */
    val inCount: Int get() = entries.size - outCount

    /** This log with [json], a line from the agent or the walk, added at the end. */
    fun received(json: String) =
        copy(entries = entries + Entry(outbound = false, json = json))

    /** This log with [json], an event the app sent, added at the end. */
    fun sent(json: String) =
        copy(entries = entries + Entry(outbound = true, json = json))
}

/** The message kind plus its action name, error code and surface of [json], or the raw text if it isn't a message. */
private fun summarize(json: String): String =
    runCatching {
        val message = Json.parseToJsonElement(json).jsonObject
        val key = message.keys.first { it != "version" }
        val body = message.getValue(key).jsonObject
        val fields = listOf("name", "code", "surfaceId").map { body[it]?.jsonPrimitive?.contentOrNull.orEmpty() }
        (listOf(key) + fields).filter { it.isNotEmpty() }.joinToString(" ")
    }.getOrDefault(json)

/**
 * Indents [json] two spaces per level and puts one value per line. Only whitespace outside strings
 * changes, so every key, value and escape stays exactly as sent. Empty objects and arrays
 * stay `{}` and `[]`.
 *
 * @param json One wire message.
 * @return The indented JSON; text that isn't a JSON object, such as a line the agent garbled, as it is.
 */
@Suppress("CyclomaticComplexMethod") // one pass over the characters; split up, the string state scatters
internal fun prettyJson(json: String): String = if (!json.trimStart().startsWith('{')) {
    json
} else {
    buildString {
        var depth = 0
        var inString = false
        var escaped = false

        fun newline() =
            append('\n').append("  ".repeat(depth))
        for ((i, c) in json.withIndex()) {
            when {
                escaped -> {
                    escaped = false
                    append(c)
                }
                inString -> {
                    if (c == '\\') {
                        escaped = true
                    } else if (c == '"') {
                        inString = false
                    }
                    append(c)
                }
                c.isWhitespace() -> {
                    Unit
                }
                c == '"' -> {
                    inString = true
                    append(c)
                }
                c == '{' || c == '[' -> {
                    append(c)
                    var next = i + 1
                    while (next < json.length && json[next].isWhitespace()) next++
                    if (json.getOrNull(next) != '}' && json.getOrNull(next) != ']') {
                        depth++
                        newline()
                    }
                }
                c == '}' || c == ']' -> {
                    if (lastOrNull() != '{' && lastOrNull() != '[') {
                        depth = maxOf(0, depth - 1)
                        newline()
                    }
                    append(c)
                }
                c == ',' -> {
                    append(c)
                    newline()
                }
                c == ':' -> {
                    append(": ")
                }
                else -> {
                    append(c)
                }
            }
        }
    }
}
