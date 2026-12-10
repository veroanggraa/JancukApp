package dev.veroanggra.jancukapp.domain.usecase

import android.graphics.Bitmap
import dev.veroanggra.jancukapp.domain.model.AgentReply
import dev.veroanggra.jancukapp.domain.repository.AgentRepository

class SendAgentMessageUseCase(private val repository: AgentRepository) {
    suspend operator fun invoke(text: String, image: Bitmap?): AgentReply =
        repository.sendMessage(text, image)
}
