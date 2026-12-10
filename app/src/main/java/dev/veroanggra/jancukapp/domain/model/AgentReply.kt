package dev.veroanggra.jancukapp.domain.model

import dev.veroanggra.jancukapp.a2ui.A2UiComponent

/** What a single round of talking to the agent resolved to. */
sealed interface AgentReply {
    data class Structured(val component: A2UiComponent) : AgentReply
    data class PlainText(val text: String) : AgentReply
}
