package dev.veroanggra.jancukapp.domain.repository

import android.graphics.Bitmap
import dev.veroanggra.jancukapp.domain.model.AgentReply

/** One chat conversation with the agent. A fresh instance == a fresh "New Chat". */
interface AgentRepository {
    suspend fun sendMessage(text: String, image: Bitmap?): AgentReply
}
