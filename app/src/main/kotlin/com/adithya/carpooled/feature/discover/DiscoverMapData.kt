package com.adithya.carpooled.feature.discover

import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.Place

enum class JourneyEndpoint {
    ORIGIN,
    DESTINATION
}

object DiscoverMapColors {
    val origin = 0xFF006C51.toInt()
    val destination = 0xFFB3261E.toInt()
}

data class JourneyMapMarker(
    val journeyId: String,
    val endpoint: JourneyEndpoint,
    val placeId: String,
    val placeName: String,
    val latitude: Double,
    val longitude: Double
)

object DiscoverMapData {
    fun markersFor(journeys: List<Journey>): List<JourneyMapMarker> =
        journeys.flatMap { journey ->
            buildList {
                markerFor(journey.id, JourneyEndpoint.ORIGIN, journey.origin)?.let(::add)
                markerFor(journey.id, JourneyEndpoint.DESTINATION, journey.destination)?.let(::add)
            }
        }

    private fun markerFor(
        journeyId: String,
        endpoint: JourneyEndpoint,
        place: Place
    ): JourneyMapMarker? {
        if (!place.latitude.isFinite() || !place.longitude.isFinite()) return null
        if (place.latitude !in -90.0..90.0 || place.longitude !in -180.0..180.0) return null

        return JourneyMapMarker(
            journeyId = journeyId,
            endpoint = endpoint,
            placeId = place.id,
            placeName = place.name,
            latitude = place.latitude,
            longitude = place.longitude
        )
    }
}
