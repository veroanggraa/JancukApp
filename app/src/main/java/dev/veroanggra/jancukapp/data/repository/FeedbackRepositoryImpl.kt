package dev.veroanggra.jancukapp.data.repository

import dev.veroanggra.jancukapp.data.network.GoogleFormRemoteDataSource
import dev.veroanggra.jancukapp.data.network.NetworkResult
import dev.veroanggra.jancukapp.domain.model.FeedbackResult
import dev.veroanggra.jancukapp.domain.repository.FeedbackRepository

class FeedbackRepositoryImpl(
    private val remoteDataSource: GoogleFormRemoteDataSource
) : FeedbackRepository {
    override suspend fun submitFeedback(sessionName: String, rating: Int, comment: String): FeedbackResult {
        val clampedRating = rating.coerceIn(1, 5)
        val result = remoteDataSource.postFeedback(sessionName, clampedRating, comment)
        return FeedbackResult(
            success = result is NetworkResult.Success,
            sessionName = sessionName,
            rating = clampedRating,
            submittedComment = comment,
            submittedAt = GoogleFormRemoteDataSource.timestampNow()
        )
    }
}
