package dev.veroanggra.jancukapp.ui.workspace

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.veroanggra.jancukapp.domain.model.AgentReply
import dev.veroanggra.jancukapp.domain.usecase.SendAgentMessageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatViewModel(
    private val sendAgentMessage: SendAgentMessageUseCase,
    initialInputText: String = ""
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState(inputText = initialInputText))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputTextChange(value: String) {
        _uiState.update { it.copy(inputText = value) }
    }

    fun onImagePicked(uri: Uri?) {
        _uiState.update { it.copy(pickedImageUri = uri) }
    }

    fun onClearImage() {
        _uiState.update { it.copy(pickedImageUri = null) }
    }

    /**
     * A QR scan doesn't go through the input bar, so it builds its own
     * agent-facing instruction text (asking the model to read the form)
     * while showing the user a short, clean chat bubble instead of that
     * raw instruction.
     */
    fun onFormUrlScanned(formUrl: String) {
        if (_uiState.value.isSending) return
        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage.UserText(System.nanoTime(), "📎 Scan QR: $formUrl"),
                isSending = true
            )
        }
        viewModelScope.launch {
            val instruction = "Saya baru scan QR code form feedback panitia, link-nya: $formUrl. " +
                "Tolong bacakan dulu pertanyaan form ini sebelum aku ceritakan pengalamanku."
            val reply = sendAgentMessage(instruction, null).toChatMessage()
            _uiState.update { it.copy(messages = it.messages + reply, isSending = false) }
        }
    }

    /**
     * A tap on a quick-action ActionTrigger (e.g. the greeting card's menu
     * rows) acts like the user typed [text] and hit send — same path as
     * [sendMessage], minus the image/input-bar bookkeeping it doesn't need.
     */
    fun sendQuickPrompt(text: String) {
        if (_uiState.value.isSending) return
        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage.UserText(System.nanoTime(), text),
                isSending = true
            )
        }
        viewModelScope.launch {
            val reply = sendAgentMessage(text, null).toChatMessage()
            _uiState.update { it.copy(messages = it.messages + reply, isSending = false) }
        }
    }

    fun sendMessage(context: Context) {
        val state = _uiState.value
        val text = state.inputText.trim()
        // Firebase's Chat serializes turns and throws if a second message is
        // sent before the first resolves, so guard against double-taps here
        // rather than relying on the UI alone to disable the button in time.
        if (state.isSending || (text.isEmpty() && state.pickedImageUri == null)) return

        val imageUri = state.pickedImageUri
        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage.UserText(System.nanoTime(), text, imageUri),
                inputText = "",
                pickedImageUri = null,
                isSending = true
            )
        }

        viewModelScope.launch {
            val bitmap = imageUri?.let { loadBitmapFromUri(context, it) }
            val reply = sendAgentMessage(text, bitmap).toChatMessage()
            _uiState.update { it.copy(messages = it.messages + reply, isSending = false) }
        }
    }
}

private fun AgentReply.toChatMessage(): ChatMessage = when (this) {
    is AgentReply.Structured -> ChatMessage.AgentComponent(id = System.nanoTime(), component = component)
    is AgentReply.PlainText -> ChatMessage.AgentText(id = System.nanoTime(), text = text)
}

private suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        null
    }
}
