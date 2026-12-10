package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.FeedbackResult
import dev.veroanggra.jancukapp.domain.repository.FeedbackRepository

class SubmitEventFeedbackUseCase(private val repository: FeedbackRepository) {
    suspend operator fun invoke(sessionName: String, rating: Int, comment: String): FeedbackResult =
        repository.submitFeedback(sessionName, rating, comment)
}
