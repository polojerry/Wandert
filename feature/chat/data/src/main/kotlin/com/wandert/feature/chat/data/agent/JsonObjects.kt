package com.wandert.feature.chat.data.agent

/**
 * Cuts streamed model output into its top-level JSON objects, dropping what is around them:
 * code fences, prose, array brackets. Models don't reliably keep to one object per line,
 * so this follows braces instead of line breaks.
 */
internal class JsonObjects {
    private val current = StringBuilder()
    private var depth = 0
    private var inString = false
    private var escaped = false

    /** The objects that [chunk], the text since the last call, completes, in order. */
    fun feed(chunk: String): List<String> =
        buildList {
            for (c in chunk) {
                // Outside an object only an opening brace matters, so quotes in prose can't confuse the scan.
                if (depth == 0 && c != '{') continue
                current.append(c)
                when {
                    escaped -> escaped = false
                    inString -> if (c == '\\') {
                        escaped = true
                    } else if (c == '"') {
                        inString = false
                    }
                    c == '"' -> inString = true
                    c == '{' -> depth++
                    c == '}' -> if (--depth == 0) {
                        add(current.toString())
                        current.clear()
                    }
                }
            }
        }

    /** The object still open when the stream ends, cut off; empty if none. */
    fun rest(): String =
        current.toString()
}
