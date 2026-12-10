package dev.veroanggra.jancukapp.domain.repository

import dev.veroanggra.jancukapp.domain.model.FeedbackResult

interface FeedbackRepository {
    suspend fun submitFeedback(sessionName: String, rating: Int, comment: String): FeedbackResult
}
