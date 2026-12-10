package dev.veroanggra.jancukapp.domain.repository

import dev.veroanggra.jancukapp.domain.model.MultiRideEstimateResult

interface RideRepository {
    fun getRideEstimate(origin: String, destination: String): MultiRideEstimateResult
}
