package dev.veroanggra.jancukapp.domain.model

import androidx.appfunctions.AppFunctionSerializable
import kotlinx.serialization.Serializable

@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class NoteSaveResult(
    val noteId: Long,
    val title: String,
    val points: List<String>,
    val isSaved: Boolean
)
