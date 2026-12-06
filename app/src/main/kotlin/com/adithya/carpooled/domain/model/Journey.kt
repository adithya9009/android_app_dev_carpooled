package com.adithya.carpooled.domain.model

import java.time.Instant

data class Journey(
    val id: String,
    val publisherId: String,
    val origin: Place,
    val destination: Place,
    val departureAt: Instant,
    val vehicleCategory: VehicleCategory,
    val seatCapacity: Int,
    val availableSeats: Int,
    val farePerSeat: Int? = null,
    val note: String? = null,
    val status: JourneyStatus = JourneyStatus.PUBLISHED
) {
    init {
        require(id.isNotBlank())
        require(publisherId.isNotBlank())
        require(origin.id != destination.id) { "Origin and destination must differ" }
        require(seatCapacity > 0)
        require(availableSeats in 0..seatCapacity)
        require(farePerSeat == null || farePerSeat >= 0)
    }
}
