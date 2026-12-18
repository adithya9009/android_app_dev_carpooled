package com.adithya.carpooled.domain.model

import java.time.Instant

data class BookingRequest(
    val id: String,
    val journeyId: String,
    val riderId: String,
    val requestedAt: Instant,
    val status: BookingRequestStatus
)
