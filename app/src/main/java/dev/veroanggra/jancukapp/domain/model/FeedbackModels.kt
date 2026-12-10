package dev.veroanggra.jancukapp.domain.model

import androidx.appfunctions.AppFunctionSerializable
import kotlinx.serialization.Serializable

@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class FeedbackResult(
    val success: Boolean,
    val sessionName: String,
    val rating: Int,
    val submittedComment: String,
    val submittedAt: String
)
