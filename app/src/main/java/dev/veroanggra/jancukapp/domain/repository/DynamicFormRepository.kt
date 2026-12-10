package dev.veroanggra.jancukapp.domain.repository

import dev.veroanggra.jancukapp.domain.model.DynamicFormSchemaResult
import dev.veroanggra.jancukapp.domain.model.DynamicFormSubmitResult

interface DynamicFormRepository {
    suspend fun loadForm(formUrl: String): DynamicFormSchemaResult
    suspend fun submitForm(formUrl: String, formTitle: String, answersJson: String): DynamicFormSubmitResult
}
