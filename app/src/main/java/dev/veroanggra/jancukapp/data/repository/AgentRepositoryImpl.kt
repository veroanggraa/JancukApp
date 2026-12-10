package dev.veroanggra.jancukapp.data.repository

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.ai.type.FunctionResponsePart
import dev.veroanggra.jancukapp.a2ui.A2UiJson
import dev.veroanggra.jancukapp.data.network.GeminiRemoteDataSource
import dev.veroanggra.jancukapp.data.network.GeminiTurn
import dev.veroanggra.jancukapp.data.network.NetworkResult
import dev.veroanggra.jancukapp.domain.model.AgentReply
import dev.veroanggra.jancukapp.domain.repository.AgentRepository
import dev.veroanggra.jancukapp.domain.usecase.GetRideEstimateUseCase
import dev.veroanggra.jancukapp.domain.usecase.GetSessionNotesUseCase
import dev.veroanggra.jancukapp.domain.usecase.LoadFeedbackFormUseCase
import dev.veroanggra.jancukapp.domain.usecase.SaveSessionNoteUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitDynamicFeedbackUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitEventFeedbackUseCase
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement

private const val TAG = "AgentRepositoryImpl"

/**
 * Wires Gemini (via [GeminiRemoteDataSource]) to the three domain use cases
 * through native function calling, then decodes the model's final turn as
 * A2UI JSON (see `JANCUK_SYSTEM_PROMPT` rule 5) so `JancukA2UICatalog` can
 * render it. One instance == one chat session (see its Koin `factory`
 * registration).
 */
class AgentRepositoryImpl(
    private val remoteDataSource: GeminiRemoteDataSource,
    private val getRideEstimate: GetRideEstimateUseCase,
    private val saveSessionNote: SaveSessionNoteUseCase,
    private val getSessionNotes: GetSessionNotesUseCase,
    private val submitEventFeedback: SubmitEventFeedbackUseCase,
    private val loadFeedbackForm: LoadFeedbackFormUseCase,
    private val submitDynamicFeedback: SubmitDynamicFeedbackUseCase
) : AgentRepository {

    override suspend fun sendMessage(text: String, image: Bitmap?): AgentReply {
        var turn = when (val result = remoteDataSource.sendUserMessage(text, image)) {
            is NetworkResult.Success -> result.data
            is NetworkResult.Error -> return errorReply(result)
        }

        var guard = 0
        while (turn is GeminiTurn.FunctionCalls && guard < 4) {
            guard++
            val responseParts = turn.calls.map { call ->
                val result = try {
                    executeFunctionCall(call.name, call.args)
                } catch (e: Exception) {
                    JsonObject(mapOf("error" to JsonPrimitive(e.message ?: "unknown error")))
                }
                FunctionResponsePart(call.name, result)
            }
            turn = when (val result = remoteDataSource.sendFunctionResults(responseParts)) {
                is NetworkResult.Success -> result.data
                is NetworkResult.Error -> return errorReply(result)
            }
        }

        val finalText = (turn as? GeminiTurn.FinalText)?.text.orEmpty()
        return parseAgentReplyText(finalText)
    }

    private suspend fun executeFunctionCall(name: String, args: Map<String, JsonElement>): JsonObject =
        when (name) {
            "getRideEstimate" -> A2UiJson.encodeToJsonElement(
                getRideEstimate(args.stringArg("origin"), args.stringArg("destination"))
            ) as JsonObject

            "saveSessionNote" -> A2UiJson.encodeToJsonElement(
                saveSessionNote(args.stringArg("sessionTitle"), args.stringListArg("keyPoints"))
            ) as JsonObject

            "getSessionNotes" -> JsonObject(
                mapOf("notes" to A2UiJson.encodeToJsonElement(getSessionNotes()))
            )

            "submitEventFeedback" -> A2UiJson.encodeToJsonElement(
                submitEventFeedback(
                    sessionName = args.stringArg("sessionName"),
                    rating = args.stringArg("rating").toIntOrNull() ?: 5,
                    comment = args.stringArg("comment")
                )
            ) as JsonObject

            "loadFeedbackForm" -> A2UiJson.encodeToJsonElement(
                loadFeedbackForm(args.stringArg("formUrl"))
            ) as JsonObject

            "submitDynamicFeedback" -> A2UiJson.encodeToJsonElement(
                submitDynamicFeedback(
                    formUrl = args.stringArg("formUrl"),
                    formTitle = args.stringArg("formTitle"),
                    answersJson = args.stringArg("answersJson")
                )
            ) as JsonObject

            else -> JsonObject(mapOf("error" to JsonPrimitive("unknown function $name")))
        }

    private fun errorReply(error: NetworkResult.Error): AgentReply {
        Log.e(TAG, "sendMessage failed", error.cause)
        return AgentReply.PlainText(
            "Waduh, lagi ono gangguan nyambung ke otakku, Cuk. Jajal maneh sedhelo yo. (${error.message})"
        )
    }
}

private fun Map<String, JsonElement>.stringArg(key: String): String =
    (this[key] as? JsonPrimitive)?.content.orEmpty()

private fun Map<String, JsonElement>.stringListArg(key: String): List<String> =
    (this[key] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.content }.orEmpty()
