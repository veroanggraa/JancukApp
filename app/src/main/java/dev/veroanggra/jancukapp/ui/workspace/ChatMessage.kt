package dev.veroanggra.jancukapp.ui.workspace

import android.net.Uri
import dev.veroanggra.jancukapp.a2ui.A2UiComponent

sealed interface ChatMessage {
    val id: Long

    data class UserText(
        override val id: Long,
        val text: String,
        val imageUri: Uri? = null
    ) : ChatMessage

    data class AgentText(
        override val id: Long,
        val text: String
    ) : ChatMessage

    data class AgentComponent(
        override val id: Long,
        val component: A2UiComponent
    ) : ChatMessage
}
