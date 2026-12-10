package dev.veroanggra.jancukapp.data.ondevice

import android.graphics.Bitmap
import com.google.mlkit.genai.agent.Agent
import com.google.mlkit.genai.agent.AgentEvent
import com.google.mlkit.genai.agent.AgentRunner
import com.google.mlkit.genai.prompt.Content
import dev.veroanggra.jancukapp.data.network.JANCUK_SYSTEM_PROMPT
import dev.veroanggra.jancukapp.data.repository.parseAgentReplyText
import dev.veroanggra.jancukapp.domain.model.AgentReply
import java.util.UUID

/**
 * Runs the agent loop fully on-device via ML Kit's Agent API (AICore /
 * Gemini Nano, Developer Preview). Unlike the cloud path, tool execution is
 * handled internally by the SDK once [JancukOnDeviceTools] is registered —
 * we never see the function-call/function-response round trip ourselves.
 *
 * `agent`/`runner` are lazy so a device that can't run this (no AICore, no
 * downloaded model, emulator) fails inside [sendMessage] — where
 * `HybridAgentRepositoryImpl` can catch it — instead of at DI-graph
 * construction time.
 */
class OnDeviceAgentDataSource(
    tools: JancukOnDeviceTools
) {
    private val agent: Agent by lazy {
        Agent.builder()
            .setName("JancukOnDeviceAgent")
            .setInstructions(JANCUK_SYSTEM_PROMPT)
            .enableAppFunctions(true)
            .addAppFunctionIds(
                "getRideEstimate", "saveSessionNote", "getSessionNotes", "submitEventFeedback",
                "loadFeedbackForm", "submitDynamicFeedback"
            )
            .build()
    }

    private val runner: AgentRunner by lazy { AgentRunner(agent) }
    private val sessionId = UUID.randomUUID().toString()

    suspend fun sendMessage(text: String, image: Bitmap?): AgentReply {
        val contentBuilder = Content.builder().text(text)
        image?.let { contentBuilder.image(it) }

        val session = runner.getOrCreateSession(sessionId)
        var lastText = ""
        session.runAsync(contentBuilder.build()).collect { event ->
            if (event is AgentEvent.TextMessage) lastText = event.text
        }
        return parseAgentReplyText(lastText)
    }

    fun close() {
        runner.close()
    }
}
