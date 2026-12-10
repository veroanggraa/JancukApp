package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.DynamicFormSchemaResult
import dev.veroanggra.jancukapp.domain.repository.DynamicFormRepository

class LoadFeedbackFormUseCase(private val repository: DynamicFormRepository) {
    suspend operator fun invoke(formUrl: String): DynamicFormSchemaResult = repository.loadForm(formUrl)
}
