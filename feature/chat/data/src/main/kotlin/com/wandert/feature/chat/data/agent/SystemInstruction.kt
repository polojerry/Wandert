package com.wandert.feature.chat.data.agent

import android.content.res.AssetManager

/**
 * The model's system prompt: rules, examples, then the components it may use.
 *
 * @param assets The app's assets, holding the rules and examples under `prompts/`.
 * @param catalogSchema JSON schema of the app's catalog.
 * @return The whole instruction, as Markdown.
 */
fun buildSystemInstruction(assets: AssetManager, catalogSchema: String): String =
    buildString {
        appendLine("# Wandert agent: system instruction")
        appendLine()
        appendLine("## Rules")
        appendLine(assets.readText("prompts/agent_instructions.txt").trim())
        appendLine()
        appendLine("## Examples")
        appendLine(assets.readText("prompts/example_requests.txt").trim())
        appendLine()
        appendLine("## Component catalog (JSON schema)")
        appendLine(catalogSchema)
    }

/** The whole text of the asset at [path]. */
internal fun AssetManager.readText(path: String): String =
    open(path).bufferedReader().use { it.readText() }
