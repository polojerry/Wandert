package com.wandert.feature.chat.data.agent

import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.REPLY_SURFACE_PREFIX
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

/**
 * The model answers in A2UI messages, one surface per reply (`reply1`, `reply2`, …). It never fails: a failed or
 * empty reply becomes an `unavailable` surface that says so.
 *
 * Replaces every `surfaceId` and `catalogId` the model writes; missing ones are not added. Collect all flows on one
 * thread.
 *
 * @param session The conversation with the model, told the rules in its system instruction.
 */
class A2uiAgent(private val session: ChatSession, private val catalogId: String) : AgentSource {
    private class Reply(val n: Int) {
        val surfaceId = "$REPLY_SURFACE_PREFIX$n"

        /** Something reached the app, so there is a surface to delete. */
        var shown = false
    }

    private val replies = mutableListOf<Reply>()

    override fun sendMessage(text: String): Flow<String> =
        flow {
            val reply = Reply(replies.size + 1).also { replies += it }
            answer(reply, text)
        }

    /**
     * The model reads the action JSON as its next turn; the system instruction says what
     * an action means.
     */
    override fun sendAction(actionJson: String): Flow<String> =
        sendMessage(actionJson)

    private suspend fun FlowCollector<String>.answer(reply: Reply, turn: String) {
        val objects = JsonObjects()
        var failed = false
        var answered = false

        suspend fun show(json: String) {
            answered = true
            reply.shown = true
            emit(json.withIds(reply.surfaceId, catalogId))
        }
        session
            .send(turn)
            .catch { failed = true }
            .collect { chunk -> objects.feed(chunk).forEach { show(it) } }
        if (failed || !answered) giveUp(reply)
    }

    private suspend fun FlowCollector<String>.giveUp(reply: Reply) {
        // The half-built reply goes, so the chat doesn't keep a broken surface above the notice.
        if (reply.shown) emit(deleteSurface(reply.surfaceId))

        // Its own id per reply: a recreated surface id can crash the old surface's composition.
        emit(createSurface("unavailable${reply.n}", catalogId))
        emit(unavailableText("unavailable${reply.n}"))
    }

    private companion object {
        const val VERSION = "v0.9.1"
        val SURFACE_ID = Regex("\"surfaceId\"\\s*:\\s*\"[^\"]*\"")
        val CATALOG_ID = Regex("\"catalogId\"\\s*:\\s*\"[^\"]*\"")

        fun String.withIds(surfaceId: String, catalogId: String): String =
            replace(SURFACE_ID) { "\"surfaceId\":\"$surfaceId\"" }
                .replace(CATALOG_ID) { "\"catalogId\":\"$catalogId\"" }

        fun createSurface(surfaceId: String, catalogId: String) =
            """{"version":"$VERSION","createSurface":{"surfaceId":"$surfaceId","catalogId":"$catalogId"}}"""

        fun deleteSurface(surfaceId: String) =
            """{"version":"$VERSION","deleteSurface":{"surfaceId":"$surfaceId"}}"""

        fun unavailableText(surfaceId: String) =
            """{"version":"$VERSION","updateComponents":{"surfaceId":"$surfaceId","components":[""" +
                """{"id":"root","component":"Text",""" +
                """"text":"Agent unavailable. Check the connection and ask again."}]}}"""
    }
}
