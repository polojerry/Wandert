package com.wandert.feature.chat.data.agent

import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.REPLY_SURFACE_PREFIX
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The model answers in A2UI messages, one surface per reply (`reply1`, `reply2`, …). It never fails: a failed or
 * empty reply becomes an `unavailable` surface that says so. An error the app reports on a reply goes back to the
 * model once, to fix it; a second one replaces the reply with the `unavailable` surface.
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

        /** An error went back to the model. */
        var repaired = false

        /** The model's fix has started to arrive. */
        var repairArrived = false

        /** Replaced by the `unavailable` surface: later errors are ignored. */
        var closed = false
    }

    private val replies = mutableListOf<Reply>()

    /** One turn at a time: the model refuses a new message while it is still answering one. */
    private val turns = Mutex()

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

    /**
     * A parse error has no surface (`__global__`), so it goes to the latest reply that reached the app;
     * the app's own surfaces are ignored.
     */
    override fun sendError(surfaceId: String, errorJson: String): Flow<String> =
        flow {
            val reply = replies.find { it.surfaceId == surfaceId }
                ?: replies.lastOrNull { it.shown }?.takeIf { surfaceId == GLOBAL_SURFACE_ID }
                ?: return@flow
            when {
                reply.closed -> {
                    Unit
                }
                !reply.repaired -> {
                    reply.repaired = true
                    answer(reply, errorJson)
                }
                // One broken answer can cause several errors; the ones before its fix are the same mistake.
                !reply.repairArrived -> {
                    Unit
                }
                else -> {
                    giveUp(reply)
                }
            }
        }

    private suspend fun FlowCollector<String>.answer(reply: Reply, turn: String) =
        turns.withLock {
            // The answer an error waited for can fail, which already replaced the reply.
            if (reply.closed) return@withLock
            // Read now: an error can arrive while the first answer still streams, and its rest is not the fix.
            val fixing = reply.repaired
            val objects = JsonObjects()
            var failed = false
            var answered = false

            suspend fun show(json: String) {
                answered = true
                if (reply.closed) return
                reply.shown = true
                if (fixing) reply.repairArrived = true
                emit(json.withIds(reply.surfaceId, catalogId))
            }
            session
                .send(turn)
                .catch { failed = true }
                .collect { chunk -> objects.feed(chunk).forEach { show(it) } }
            // A missing closing brace swallows the rest of the answer.
            // Send it anyway: the app reports it, and the model fixes it.
            if (!failed && objects.rest().isNotEmpty()) show(objects.rest())
            if (failed || !answered) giveUp(reply)
        }

    private suspend fun FlowCollector<String>.giveUp(reply: Reply) {
        if (reply.closed) return
        reply.closed = true
        // The half-built reply goes, so the chat doesn't keep a broken surface above the notice.
        if (reply.shown) emit(deleteSurface(reply.surfaceId))

        // Its own id per reply: a recreated surface id can crash the old surface's composition.
        emit(createSurface("unavailable${reply.n}", catalogId))
        emit(unavailableText("unavailable${reply.n}"))
    }

    private companion object {
        const val VERSION = "v0.9.1"

        /** Where alpha02 reports a message it couldn't parse. The library's own constant is internal. */
        const val GLOBAL_SURFACE_ID = "__global__"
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
