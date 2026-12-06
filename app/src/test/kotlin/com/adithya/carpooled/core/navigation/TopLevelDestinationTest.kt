package com.adithya.carpooled.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TopLevelDestinationTest {
    @Test
    fun topLevelDestinations_haveUniqueRoutes() {
        val routes = TopLevelDestination.entries.map { it.route }

        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun topLevelDestinations_haveLabelsAndRoutes() {
        TopLevelDestination.entries.forEach { destination ->
            assertTrue(destination.label.isNotBlank())
            assertTrue(destination.route.isNotBlank())
        }
    }

    @Test
    fun topLevelDestinations_haveExpectedOrder() {
        assertEquals(
            listOf("Discover", "Publish", "My Journeys", "Profile"),
            TopLevelDestination.entries.map { it.label }
        )
    }
}
