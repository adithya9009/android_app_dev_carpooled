package com.adithya.carpooled.domain.model

import java.time.Instant

data class JourneySearchFilter(
    val originId: String? = null,
    val destinationId: String? = null,
    val departureFrom: Instant? = null,
    val departureTo: Instant? = null,
    val vehicleCategory: VehicleCategory? = null,
    val minimumSeats: Int = 1
) {
    init {
        require(minimumSeats >= 0)
        if (departureFrom != null && departureTo != null) {
            require(!departureTo.isBefore(departureFrom))
        }
    }
}
