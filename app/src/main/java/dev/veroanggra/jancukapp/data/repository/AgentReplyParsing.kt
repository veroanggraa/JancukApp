package dev.veroanggra.jancukapp.data.repository

import dev.veroanggra.jancukapp.a2ui.A2UiComponent
import dev.veroanggra.jancukapp.a2ui.A2UiJson
import dev.veroanggra.jancukapp.domain.model.AgentReply
import kotlinx.serialization.decodeFromString

/**
 * Shared between the cloud (Firebase) and on-device (ML Kit Agent) data
 * sources: both end up with a raw model text turn that should be A2UI JSON
 * per `JANCUK_SYSTEM_PROMPT` rule 4, and both need the same graceful
 * fallback to plain text when a (smaller, on-device) model doesn't comply.
 */
fun parseAgentReplyText(text: String): AgentReply {
    val candidate = extractJsonObject(text) ?: text
    val component = try {
        A2UiJson.decodeFromString<A2UiComponent>(candidate)
    } catch (e: Exception) {
        null
    }
    return if (component != null) {
        AgentReply.Structured(component)
    } else {
        AgentReply.PlainText(text.ifBlank { "..." })
    }
}

/** Strips any stray prose/markdown fence around the model's JSON reply. */
private fun extractJsonObject(text: String): String? {
    val start = text.indexOf('{')
    val end = text.lastIndexOf('}')
    if (start < 0 || end < start) return null
    return text.substring(start, end + 1)
}
