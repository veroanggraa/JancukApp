package dev.veroanggra.jancukapp.domain.usecase

import dev.veroanggra.jancukapp.domain.model.MultiRideEstimateResult
import dev.veroanggra.jancukapp.domain.repository.RideRepository

class GetRideEstimateUseCase(private val repository: RideRepository) {
    operator fun invoke(origin: String, destination: String): MultiRideEstimateResult =
        repository.getRideEstimate(origin, destination)
}
