package com.wandert.feature.chat.domain

import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AgentSwitchTest {
    private fun agent(name: String) =
        object : AgentSource {
            override fun sendMessage(text: String) =
                flowOf("$name message $text")

            override fun sendAction(actionJson: String) =
                flowOf("$name action")

            override fun sendError(surfaceId: String, errorJson: String) =
                flowOf("$name error $surfaceId")
        }

    private val switch = AgentSwitch(live = agent("live"), script = agent("script"))

    @Test
    fun `live answers until the presenter picks the script`() =
        runTest {
            assertFalse(switch.scripted.value)
            assertEquals(listOf("live message hi"), switch.sendMessage("hi").toList())
            assertEquals(listOf("live action"), switch.sendAction("{}").toList())

            switch.scripted.value = true
            assertEquals(listOf("script message hi"), switch.sendMessage("hi").toList())
            assertEquals(listOf("script action"), switch.sendAction("{}").toList())
        }

    @Test
    fun `an error reaches both agents, whichever is picked`() =
        runTest {
            switch.scripted.value = false
            assertEquals(
                setOf("live error reply1", "script error reply1"),
                switch.sendError("reply1", "{}").toList().toSet(),
            )
        }
}
