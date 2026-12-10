package dev.veroanggra.jancukapp.ui.workspace

import android.net.Uri

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val pickedImageUri: Uri? = null,
    val isSending: Boolean = false
)
