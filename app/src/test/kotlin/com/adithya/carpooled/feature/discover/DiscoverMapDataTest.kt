package com.adithya.carpooled.feature.discover

import com.adithya.carpooled.data.mock.DemoFixtures
import com.adithya.carpooled.domain.model.Journey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscoverMapDataTest {
    @Test
    fun markersReferenceFixturePlacesForEveryJourneyEndpoint() {
        val markers = DiscoverMapData.markersFor(DemoFixtures.journeys)

        assertEquals(DemoFixtures.journeys.size * 2, markers.size)
        markers.forEach { marker ->
            val journey = DemoFixtures.journeys.first { it.id == marker.journeyId }
            val place = when (marker.endpoint) {
                JourneyEndpoint.ORIGIN -> journey.origin
                JourneyEndpoint.DESTINATION -> journey.destination
            }
            assertEquals(place, DemoFixtures.place(marker.placeId))
            assertEquals(place.latitude, marker.latitude, 0.0)
            assertEquals(place.longitude, marker.longitude, 0.0)
        }
    }

    @Test
    fun invalidEndpointCoordinatesAreOmittedWithoutDroppingOtherEndpoint() {
        val journey = DemoFixtures.journeys.first().copy(
            origin = DemoFixtures.journeys.first().origin.copy(latitude = Double.NaN),
            destination = DemoFixtures.journeys.first().destination.copy(longitude = 181.0)
        )

        assertTrue(DiscoverMapData.markersFor(listOf(journey)).isEmpty())

        val validOriginOnly = journey.copy(
            origin = journey.origin.copy(latitude = 13.0),
            destination = journey.destination.copy(longitude = Double.POSITIVE_INFINITY)
        )
        val markers = DiscoverMapData.markersFor(listOf(validOriginOnly))
        assertEquals(1, markers.size)
        assertEquals(JourneyEndpoint.ORIGIN, markers.single().endpoint)
    }

    @Test
    fun emptyJourneyCollectionProducesNoMarkers() {
        assertTrue(DiscoverMapData.markersFor(emptyList<Journey>()).isEmpty())
    }
}
