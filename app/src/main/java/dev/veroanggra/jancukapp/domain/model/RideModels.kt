package dev.veroanggra.jancukapp.domain.model

import androidx.appfunctions.AppFunctionSerializable
import kotlinx.serialization.Serializable

// @Serializable: cloud path (Firebase function-call JSON). @AppFunctionSerializable:
// on-device path (ML Kit Agent API tool results). Same domain model, two serializers.
@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class RideProviderOption(
    val providerName: String,
    val serviceType: String,
    val estimatedPriceRp: Int,
    val etaMinutes: Int,
    val badge: String? = null,
    val packageName: String,
    val deepLinkUri: String
)

@Serializable
@AppFunctionSerializable(isDescribedByKDoc = false)
data class MultiRideEstimateResult(
    val origin: String,
    val destination: String,
    val distanceKm: Double,
    val options: List<RideProviderOption>
)
