package dev.veroanggra.jancukapp.data.repository

import android.graphics.Bitmap
import android.util.Log
import dev.veroanggra.jancukapp.data.ondevice.OnDeviceAgentDataSource
import dev.veroanggra.jancukapp.demo.DemoModeController
import dev.veroanggra.jancukapp.demo.DemoScript
import dev.veroanggra.jancukapp.domain.model.AgentReply
import dev.veroanggra.jancukapp.domain.repository.AgentRepository

private const val TAG = "HybridAgentRepository"

/**
 * The brief's "Hybrid Smart Router": tries Gemini Nano on-device first
 * (AICore, via [OnDeviceAgentDataSource]) and only falls back to Firebase's
 * cloud Gemini ([AgentRepositoryImpl]) when on-device genuinely can't serve
 * the request — unsupported hardware, model not downloaded, AICore busy, or
 * any other on-device failure. Once it fails once in a session, we stop
 * retrying on-device (no point paying its latency every turn on a device
 * that clearly can't run it).
 *
 * When [DemoModeController] is on, [DemoScript] gets first refusal on every
 * message — a rehearsed stage demo shouldn't be able to fail to a Wi-Fi
 * hiccup or an emulator's AICore ineligibility. Anything outside its script
 * (null) falls through to the real agent, same as Demo Mode being off.
 */
class HybridAgentRepositoryImpl(
    private val onDeviceDataSource: OnDeviceAgentDataSource,
    private val cloudFallback: AgentRepositoryImpl,
    private val demoScript: DemoScript
) : AgentRepository {

    private var onDeviceUsable = true

    override suspend fun sendMessage(text: String, image: Bitmap?): AgentReply {
        if (DemoModeController.enabled.value) {
            demoScript.match(text)?.let { return it }
        }
        if (onDeviceUsable) {
            try {
                return onDeviceDataSource.sendMessage(text, image)
            } catch (e: Throwable) {
                // NoSuchMethodError/LinkageError (ML Kit GenAI Agent / AppFunctions API
                // mismatch on devices without AICore) are Errors, not Exceptions - must
                // be caught here too, or the whole app crashes instead of falling back.
                Log.w(TAG, "On-device agent unavailable, falling back to cloud for this chat", e)
                onDeviceUsable = false
            }
        }
        return cloudFallback.sendMessage(text, image)
    }
}
