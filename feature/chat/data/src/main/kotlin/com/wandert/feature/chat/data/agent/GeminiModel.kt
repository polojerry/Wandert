package com.wandert.feature.chat.data.agent

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.withTimeout

/**
 * A Gemini [ChatSession] through Firebase AI Logic, the app's only Firebase code. Nothing is set up
 * before the first message, so an app without `google-services.json` fails there, and the chat
 * shows its fallback.
 *
 * @param systemInstruction Builds what the model is told before the first message. Called once, off the main thread,
 *   because reading the prompts and the catalog schema is slow.
 * @param model The Gemini model. The default is the fastest stable one that needs no billing account.
 * @param timeout How long one turn may take, from sending until the last chunk. A slower turn fails, and the chat
 *   shows its fallback instead of waiting forever on stage.
 */
class GeminiModel(
    systemInstruction: () -> String,
    model: String = "gemini-3.5-flash-lite",
    private val timeout: Duration = 20.seconds,
) : ChatSession {
    private val chat by lazy {
        Firebase
            .ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = model,
                systemInstruction = content { text(systemInstruction()) },
            ).startChat()
    }

    /** Sends [message] as the next turn and streams the answer's text. A turn longer than [timeout] fails. */
    override fun send(message: String): Flow<String> =
        flow {
            withTimeout(timeout) {
                emitAll(chat.sendMessageStream(message))
            }
        }.mapNotNull { it.text }
            .catch { e ->
                // The chat only shows the fallback, so this is where to see a bad App Check token,
                // a used-up quota or a timeout.
                Log.w("GeminiModel", "Agent failed", e)
                throw e
            }.flowOn(Dispatchers.Default)
}
