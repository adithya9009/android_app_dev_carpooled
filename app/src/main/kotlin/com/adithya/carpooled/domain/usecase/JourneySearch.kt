package com.adithya.carpooled.domain.usecase

import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneySearchFilter
import com.adithya.carpooled.domain.model.JourneyStatus

object JourneySearch {
    fun filter(
        journeys: List<Journey>,
        filter: JourneySearchFilter
    ): List<Journey> {
        return journeys
            .asSequence()
            .filter { it.status == JourneyStatus.PUBLISHED }
            .filter { filter.originId == null || it.origin.id == filter.originId }
            .filter { filter.destinationId == null || it.destination.id == filter.destinationId }
            .filter { filter.departureFrom == null || !it.departureAt.isBefore(filter.departureFrom) }
            .filter { filter.departureTo == null || !it.departureAt.isAfter(filter.departureTo) }
            .filter { filter.vehicleCategory == null || it.vehicleCategory == filter.vehicleCategory }
            .filter { it.availableSeats >= filter.minimumSeats }
            .sortedBy { it.departureAt }
            .toList()
    }
}
