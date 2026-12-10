package dev.veroanggra.jancukapp.data.repository

import dev.veroanggra.jancukapp.data.network.DynamicFormRemoteDataSource
import dev.veroanggra.jancukapp.data.network.GoogleFormRemoteDataSource
import dev.veroanggra.jancukapp.data.network.NetworkResult
import dev.veroanggra.jancukapp.domain.model.DynamicFormSchemaResult
import dev.veroanggra.jancukapp.domain.model.DynamicFormSubmitResult
import dev.veroanggra.jancukapp.domain.repository.DynamicFormRepository
import org.json.JSONObject

class DynamicFormRepositoryImpl(
    private val remoteDataSource: DynamicFormRemoteDataSource
) : DynamicFormRepository {

    override suspend fun loadForm(formUrl: String): DynamicFormSchemaResult =
        when (val result = remoteDataSource.fetchSchema(formUrl)) {
            is NetworkResult.Success -> result.data
            is NetworkResult.Error -> DynamicFormSchemaResult(
                formUrl = formUrl,
                formTitle = "Form Feedback",
                fields = emptyList(),
                fetchSucceeded = false
            )
        }

    override suspend fun submitForm(formUrl: String, formTitle: String, answersJson: String): DynamicFormSubmitResult {
        val answers = parseAnswersJson(answersJson)
        val result = remoteDataSource.submitAnswers(formUrl, answers)
        return DynamicFormSubmitResult(
            success = result is NetworkResult.Success,
            formTitle = formTitle,
            submittedAt = GoogleFormRemoteDataSource.timestampNow()
        )
    }

    private fun parseAnswersJson(answersJson: String): Map<String, String> = try {
        val json = JSONObject(answersJson)
        json.keys().asSequence().associateWith { key -> json.optString(key) }
    } catch (e: Exception) {
        emptyMap()
    }
}
