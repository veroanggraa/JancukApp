package dev.veroanggra.jancukapp.domain.model

import androidx.appfunctions.AppFunctionSerializable
import kotlinx.serialization.Serializable

/**
 * One question discovered on an arbitrary public Google Form. [fieldType]
 * is "TEXT" (free text the agent should paraphrase from the user's
 * description), or "CHOICE"/"SCALE" (the agent must pick one value verbatim
 * from [options] — these came straight off the form, not invented).
 */
@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class DynamicFormField(
    val entryId: String,
    val questionText: String,
    val fieldType: String,
    val options: List<String> = emptyList()
)

/**
 * Result of scanning a committee QR code's URL and reading whatever form it
 * points to. [fetchSucceeded] is false when the page couldn't be reached or
 * its (unofficial, Google-undocumented) structure couldn't be parsed — the
 * agent should then apologize and point the user to [formUrl] to fill
 * manually instead of guessing field IDs.
 */
@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class DynamicFormSchemaResult(
    val formUrl: String,
    val formTitle: String,
    val fields: List<DynamicFormField>,
    val fetchSucceeded: Boolean
)

@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class DynamicFormSubmitResult(
    val success: Boolean,
    val formTitle: String,
    val submittedAt: String
)
