package dev.veroanggra.jancukapp.data.network

import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FunctionCallPart
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.content
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay

// Stop-gap: gemini-3.8-flash has a 0 free-tier daily quota on this project's
// Spark plan (see "generate_content_free_tier_requests, limit: 0" in the
// quota error). gemini-2.5-flash is deprecated for new callers (ServerException:
// "no longer available to new users"); the API itself points to this one.
// Switch back to gemini-3.8-flash once the project is on the Blaze plan.
private const val MODEL_NAME = "gemini-3.5-flash-lite"

// The free-tier Gemini Developer API sometimes rejects fast with "overloaded"
// (ServerException) and sometimes just sits there until our own NETWORK_TIMEOUT_MS
// fires (TimeoutCancellationException) — both are transient server-side load, not
// an app bug, so both get a few quick extra attempts instead of failing on the first.
private const val OVERLOAD_RETRY_ATTEMPTS = 2
private const val OVERLOAD_RETRY_BACKOFF_MS = 1_000L

/** One round of a Gemini chat turn: either it wants tools run, or it has a final answer. */
sealed interface GeminiTurn {
    data class FunctionCalls(val calls: List<FunctionCallPart>) : GeminiTurn
    data class FinalText(val text: String) : GeminiTurn
}

/**
 * Owns one Firebase AI Logic chat session. A fresh instance per "New Chat"
 * keeps conversations from bleeding into each other — see the `factory`
 * registration in the Koin module, not `single`.
 */
class GeminiRemoteDataSource {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
        modelName = MODEL_NAME,
        systemInstruction = content { text(JANCUK_SYSTEM_PROMPT) },
        tools = JANCUK_TOOLS
    )
    private val chat = model.startChat()

    suspend fun sendUserMessage(text: String, image: Bitmap?): NetworkResult<GeminiTurn> =
        withOverloadRetry {
            networkCall {
                val response = chat.sendMessage(
                    content("user") {
                        image?.let { image(it) }
                        if (text.isNotBlank()) text(text)
                    }
                )
                toTurn(response.functionCalls, response.text)
            }
        }

    suspend fun sendFunctionResults(results: List<FunctionResponsePart>): NetworkResult<GeminiTurn> =
        withOverloadRetry {
            networkCall {
                val response = chat.sendMessage(content("user") { results.forEach { part(it) } })
                toTurn(response.functionCalls, response.text)
            }
        }

    private fun toTurn(functionCalls: List<FunctionCallPart>, text: String?): GeminiTurn =
        if (functionCalls.isNotEmpty()) GeminiTurn.FunctionCalls(functionCalls)
        else GeminiTurn.FinalText(text?.trim().orEmpty())

    private suspend fun <T> withOverloadRetry(block: suspend () -> NetworkResult<T>): NetworkResult<T> {
        var result = block()
        var attempt = 0
        while (result is NetworkResult.Error && isRetryable(result.cause) && attempt < OVERLOAD_RETRY_ATTEMPTS) {
            attempt++
            delay(OVERLOAD_RETRY_BACKOFF_MS * attempt)
            result = block()
        }
        return result
    }

    private fun isRetryable(cause: Throwable?): Boolean =
        cause is ServerException || cause is TimeoutCancellationException
}
