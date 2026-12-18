package com.adithya.carpooled.data.mock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoFixturesTest {
    @Test
    fun places_includeRequiredChennaiCatalogue() {
        assertEquals(
            setOf(
                "Pallavaram",
                "Chromepet",
                "Pammal",
                "Guindy",
                "Velachery",
                "Chennai Airport",
                "Adambakkam"
            ),
            DemoFixtures.places.map { it.name }.toSet()
        )
        assertTrue(DemoFixtures.places.all { it.latitude != 0.0 && it.longitude != 0.0 })
    }

    @Test
    fun journeys_seedAllDocumentedExamples() {
        val routes = DemoFixtures.journeys.map {
            "${it.origin.name} to ${it.destination.name}"
        }.toSet()

        assertEquals(
            setOf(
                "Pallavaram to Guindy",
                "Chromepet to Velachery",
                "Pammal to Guindy",
                "Chennai Airport to Adambakkam",
                "Chromepet to Guindy"
            ),
            routes
        )
    }
}
