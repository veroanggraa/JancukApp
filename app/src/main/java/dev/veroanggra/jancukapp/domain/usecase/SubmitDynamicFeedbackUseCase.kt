package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.DynamicFormSubmitResult
import dev.veroanggra.jancukapp.domain.repository.DynamicFormRepository

class SubmitDynamicFeedbackUseCase(private val repository: DynamicFormRepository) {
    suspend operator fun invoke(formUrl: String, formTitle: String, answersJson: String): DynamicFormSubmitResult =
        repository.submitForm(formUrl, formTitle, answersJson)
}
