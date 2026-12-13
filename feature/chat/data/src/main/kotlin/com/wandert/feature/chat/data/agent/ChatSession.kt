package com.wandert.feature.chat.data.agent

import kotlinx.coroutines.flow.Flow

/** One conversation with a model: it keeps the earlier turns. */
interface ChatSession {
    /**
     * Sends the next turn and streams the answer.
     *
     * @param message The turn's text: what the user typed, or an action or error as JSON.
     * @return The answer's text in chunks, as the model writes it. Fails if the model can't answer.
     */
    fun send(message: String): Flow<String>
}
