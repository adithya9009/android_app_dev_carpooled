package com.adithya.carpooled.domain.usecase

import com.adithya.carpooled.data.mock.DemoFixtures
import com.adithya.carpooled.domain.model.JourneySearchFilter
import com.adithya.carpooled.domain.model.VehicleCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JourneySearchTest {
    @Test
    fun filter_originAndDestination_returnsOnlyMatchingJourney() {
        val result = JourneySearch.filter(
            DemoFixtures.journeys,
            JourneySearchFilter(
                originId = "place-pallavaram",
                destinationId = "place-guindy"
            )
        )

        assertEquals(listOf("journey-pallavaram-guindy"), result.map { it.id })
    }

    @Test
    fun filter_vehicleAndMinimumSeats_returnsDeterministicOrderedResults() {
        val result = JourneySearch.filter(
            DemoFixtures.journeys,
            JourneySearchFilter(
                vehicleCategory = VehicleCategory.CAR,
                minimumSeats = 1
            )
        )

        assertEquals(
            listOf("journey-pallavaram-guindy", "journey-airport-adambakkam"),
            result.map { it.id }
        )
    }

    @Test
    fun filter_noMatches_returnsEmptyList() {
        val result = JourneySearch.filter(
            DemoFixtures.journeys,
            JourneySearchFilter(minimumSeats = 20)
        )

        assertTrue(result.isEmpty())
    }
}
