package dev.veroanggra.jancukapp.data.repository

import dev.veroanggra.jancukapp.domain.model.MultiRideEstimateResult
import dev.veroanggra.jancukapp.domain.model.RideProviderOption
import dev.veroanggra.jancukapp.domain.repository.RideRepository

class RideRepositoryImpl : RideRepository {
    /**
     * Deterministic mock pricing per NFR-01 — no third-party pricing API, so
     * this stays reliable even if the demo venue has shaky wifi.
     */
    override fun getRideEstimate(origin: String, destination: String): MultiRideEstimateResult =
        MultiRideEstimateResult(
            origin = origin.ifBlank { "Lokasimu" },
            destination = destination.ifBlank { "Venue DevFest Surabaya" },
            distanceKm = 4.2,
            options = listOf(
                RideProviderOption(
                    providerName = "Gojek",
                    serviceType = "GoRide",
                    estimatedPriceRp = 16000,
                    etaMinutes = 12,
                    badge = "Paling Cepat",
                    packageName = "com.gojek.app",
                    deepLinkUri = "gojek://goride?destination=-7.2575,112.7521"
                ),
                RideProviderOption(
                    providerName = "Grab",
                    serviceType = "GrabBike",
                    estimatedPriceRp = 17500,
                    etaMinutes = 14,
                    badge = null,
                    packageName = "com.grabtaxi.passenger",
                    deepLinkUri = "grab://open"
                ),
                RideProviderOption(
                    providerName = "Maxim",
                    serviceType = "Maxim Bike",
                    estimatedPriceRp = 12000,
                    etaMinutes = 16,
                    badge = "Paling Hemat",
                    packageName = "com.taxsee.taxsee",
                    deepLinkUri = "maxim://open"
                ),
                RideProviderOption(
                    providerName = "Bluebird",
                    serviceType = "MyBluebird Fixed Price",
                    estimatedPriceRp = 42000,
                    etaMinutes = 20,
                    badge = "Nyaman & AC",
                    packageName = "com.seatech.bluebird",
                    deepLinkUri = "mybluebird://open"
                )
            )
        )
}
