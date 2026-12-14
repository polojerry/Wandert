package com.wandert.feature.chat.data.agent

import org.junit.Assert.assertEquals
import org.junit.Test

class JsonObjectsTest {
    private fun split(vararg chunks: String) =
        JsonObjects().run { chunks.flatMap { feed(it) } }

    @Test
    fun `one object per line`() =
        assertEquals(listOf("""{"a":1}""", """{"b":2}"""), split("{\"a\":1}\n{\"b\":2}\n"))

    @Test
    fun `an object cut at every character comes out whole`() {
        val line = """{"a":{"b":"} \" { \\"},"c":[{}]}"""
        assertEquals(listOf(line), split(*line.map { it.toString() }.toTypedArray()))
    }

    @Test
    fun `an object is returned as soon as it is complete`() {
        val objects = JsonObjects()
        assertEquals(emptyList<String>(), objects.feed("""{"a":"""))
        assertEquals(listOf("""{"a":1}"""), objects.feed("""1} {"b":"""))
        assertEquals(listOf("""{"b":2}"""), objects.feed("2}"))
    }

    @Test
    fun `prose, fences and array brackets around objects are dropped`() =
        assertEquals(listOf("""{"a":1}""", """{"b":2}"""), split("Here's \"it:\n```json\n[{\"a\":1},\n{\"b\":2}]\n```"))

    @Test
    fun `an object over several lines is one object`() =
        assertEquals(listOf("{\n \"a\": 1\n}"), split("{\n \"a\": 1\n}\n"))

    @Test
    fun `an unfinished object is never returned`() =
        assertEquals(emptyList<String>(), split("""{"a":{"b":1}"""))

    @Test
    fun `the rest is the unfinished object, without the text before it`() {
        val objects = JsonObjects()
        objects.feed("""{"a":1} text {"b":""")
        assertEquals("""{"b":""", objects.rest())
    }

    @Test
    fun `no rest after complete objects`() {
        val objects = JsonObjects()
        objects.feed("""{"a":1} text""")
        assertEquals("", objects.rest())
    }
}
