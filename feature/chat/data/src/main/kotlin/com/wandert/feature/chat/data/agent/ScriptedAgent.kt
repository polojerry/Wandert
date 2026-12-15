package com.wandert.feature.chat.data.agent

import android.content.res.AssetManager
import com.wandert.feature.chat.domain.AgentSource
import com.wandert.feature.chat.domain.REPLY_SURFACE_PREFIX
import java.text.Normalizer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * The backup for a stage with no network: answers with canned A2UI from `assets/scripts/`, one line at a time so the
 * surface still streams in. A chip gets its script, a `select_hike` tap the script of that trail, and the "Rogue
 * agent" error its fix, on the same surface. Any other message or trail gets the off-topic note; any other action or
 * error gets nothing.
 *
 * Surfaces are `reply101`, `reply102`, …, so they never meet the live agent's `reply1`, `reply2`, … when the
 * presenter flips between the two.
 *
 * @param read Returns the text of an asset, such as `scripts/easy.jsonl`; the tests read the files directly.
 */
class ScriptedAgent internal constructor(private val read: (String) -> String, private val catalogId: String) :
    AgentSource {
        /** Reads the scripts from `scripts/` in [assets]. */
        constructor(
            assets: AssetManager,
            catalogId: String,
        ) : this({ assets.readText(it) }, catalogId)

        // Starts past the live agent's reply<n>, so scripted surfaces never meet live ones.
        // shortcut: clashes after 100 live replies; share one counter if a talk ever gets there.
        private var replies = FIRST_REPLY - 1

        /** The surface of the "Rogue agent" reply that still waits for its fix. */
        private var rogue: String? = null

        override fun sendMessage(text: String): Flow<String> {
            val script = CHIPS[text.trim().lowercase()] ?: OFF_TOPIC
            return play(script, newSurface().also { if (script == "rogue") rogue = it })
        }

        override fun sendAction(actionJson: String): Flow<String> {
            val action = Json
                .parseToJsonElement(actionJson)
                .jsonObject
                .getValue("action")
                .jsonObject
            if (action["name"]?.jsonPrimitive?.contentOrNull != "select_hike") return emptyFlow()
            // After a flip the tap can come from a live card, so the model chose what "trail" holds.
            val trail = (action["context"] as? JsonObject)?.get("trail") as? JsonPrimitive
            return play("select/${slug(trail?.contentOrNull.orEmpty())}", newSurface())
        }

        override fun sendError(surfaceId: String, errorJson: String): Flow<String> {
            if (surfaceId != rogue) return emptyFlow()
            rogue = null
            return play("rogue-fix", surfaceId)
        }

        private fun newSurface() =
            "$REPLY_SURFACE_PREFIX${++replies}"

        private fun play(script: String, surfaceId: String): Flow<String> =
            flow {
                val lines = (
                    runCatching { read("scripts/$script.jsonl") }.getOrNull()
                        ?: read("scripts/$OFF_TOPIC.jsonl")
                ).lines()
                    .filter { it.isNotBlank() }
                lines.forEachIndexed { i, line ->
                    if (i > 0) delay(LINE_DELAY_MS)
                    emit(line.replace("<SURFACE_ID>", surfaceId).replace("<CATALOG_ID>", catalogId))
                }
            }

        private companion object {
            const val OFF_TOPIC = "off-topic"
            const val LINE_DELAY_MS = 150L

            val CHIPS = mapOf(
                "easy 2-hour hike, u-bahn, dog-friendly" to "easy",
                "kahlenberg or hermannskogel?" to "compare",
                "rogue agent" to "rogue",
            )

            /** `Steinhofgründe` → `steinhofgrunde`, the name of its script. */
            fun slug(name: String) =
                Normalizer
                    .normalize(name, Normalizer.Form.NFD)
                    .replace(Regex("\\p{M}+"), "")
                    .lowercase()
                    .replace(Regex("[^a-z0-9]+"), "-")
                    .trim('-')
        }
    }

private const val FIRST_REPLY = 101
