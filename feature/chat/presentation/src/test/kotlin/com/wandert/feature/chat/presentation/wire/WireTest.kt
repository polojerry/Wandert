package com.wandert.feature.chat.presentation.wire

import org.junit.Assert.assertEquals
import org.junit.Test

class WireTest {
    private val create = """{"version":"v0.9.1","createSurface":{"surfaceId":"reply1","catalogId":"c"}}"""
    private val action = """{"version":"v0.9.1","action":{"name":"start_hike","surfaceId":"reply1","context":{}}}"""
    private val error = """{"version":"v0.9.1","error":{"code":"VALIDATION_FAILED","surfaceId":"reply1","path":"/a"}}"""

    @Test
    fun `entries keep their order and direction, and are counted`() {
        val wire = Wire().received(create).sent(action).received(create)
        assertEquals(listOf(false, true, false), wire.entries.map { it.outbound })
        assertEquals(listOf(create, action, create), wire.entries.map { it.json })
        assertEquals(2, wire.inCount)
        assertEquals(1, wire.outCount)
    }

    @Test
    fun `a summary names the kind, the action or error, and the surface`() {
        val summaries = Wire()
            .received(create)
            .sent(action)
            .sent(error)
            .entries
            .map { it.summary }
        assertEquals(
            listOf("createSurface reply1", "action start_hike reply1", "error VALIDATION_FAILED reply1"),
            summaries,
        )
    }

    @Test
    fun `text that isn't a message is its own summary`() {
        assertEquals(
            "not json",
            Wire()
                .received("not json")
                .entries
                .single()
                .summary,
        )
    }

    @Test
    fun `pretty json indents each level and keeps strings exactly as sent`() {
        val json =
            """{"version":"v0.9.1","action":{"name":"a, b: {c}","url":"https://x.at/\"q\"",""" +
                """"context":{},"ids":[1, 2],"none":[]}}"""
        assertEquals(
            """
            {
              "version": "v0.9.1",
              "action": {
                "name": "a, b: {c}",
                "url": "https://x.at/\"q\"",
                "context": {},
                "ids": [
                  1,
                  2
                ],
                "none": []
              }
            }
            """.trimIndent(),
            prettyJson(json),
        )
    }

    @Test
    fun `text that isn't a json object is shown as it is`() {
        assertEquals(
            "not json",
            Wire()
                .received("not json")
                .entries
                .single()
                .pretty,
        )
    }

    @Test
    fun `stray closing brackets don't crash it`() {
        assertEquals("{}\n}\n]", prettyJson("{}}]"))
    }
}
