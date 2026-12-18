package com.adithya.carpooled.data.mock

import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.DemoVerificationStatus
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneyStatus
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.model.UserProfile
import com.adithya.carpooled.domain.model.VehicleCategory
import java.time.Instant

object DemoFixtures {
    val places: List<Place> = listOf(
        Place("place-pallavaram", "Pallavaram", "Chennai", 12.9675, 80.1491),
        Place("place-chromepet", "Chromepet", "Chennai", 12.9516, 80.1405),
        Place("place-pammal", "Pammal", "Chennai", 12.9738, 80.1500),
        Place("place-guindy", "Guindy", "Chennai", 13.0067, 80.2206),
        Place("place-velachery", "Velachery", "Chennai", 12.9750, 80.2212),
        Place("place-chennai-airport", "Chennai Airport", "Chennai", 12.9941, 80.1709),
        Place("place-adambakkam", "Adambakkam", "Chennai", 12.9812, 80.2073)
    )

    val users: List<UserProfile> = listOf(
        UserProfile(
            id = "user-demo-rider",
            displayName = "Demo Rider",
            demoVerificationStatus = DemoVerificationStatus.DEMO_VERIFIED
        ),
        UserProfile(
            id = "user-demo-publisher",
            displayName = "Demo Publisher",
            demoVerificationStatus = DemoVerificationStatus.DEMO_VERIFIED
        )
    )

    val journeys: List<Journey> = listOf(
        Journey(
            id = "journey-pallavaram-guindy",
            publisherId = "user-demo-publisher",
            origin = place("place-pallavaram"),
            destination = place("place-guindy"),
            departureAt = Instant.parse("2026-12-20T08:30:00Z"),
            vehicleCategory = VehicleCategory.CAR,
            seatCapacity = 3,
            availableSeats = 2,
            farePerSeat = 120,
            note = "Morning shared journey",
            status = JourneyStatus.PUBLISHED
        ),
        Journey(
            id = "journey-chromepet-velachery",
            publisherId = "user-demo-publisher",
            origin = place("place-chromepet"),
            destination = place("place-velachery"),
            departureAt = Instant.parse("2026-12-20T09:15:00Z"),
            vehicleCategory = VehicleCategory.VAN,
            seatCapacity = 6,
            availableSeats = 4,
            farePerSeat = 180,
            status = JourneyStatus.PUBLISHED
        ),
        Journey(
            id = "journey-pammal-guindy",
            publisherId = "user-demo-publisher",
            origin = place("place-pammal"),
            destination = place("place-guindy"),
            departureAt = Instant.parse("2026-12-21T09:00:00Z"),
            vehicleCategory = VehicleCategory.PROFESSIONAL_TAXI,
            seatCapacity = 4,
            availableSeats = 3,
            farePerSeat = 220,
            status = JourneyStatus.PUBLISHED
        ),
        Journey(
            id = "journey-airport-adambakkam",
            publisherId = "user-demo-publisher",
            origin = place("place-chennai-airport"),
            destination = place("place-adambakkam"),
            departureAt = Instant.parse("2026-12-21T11:30:00Z"),
            vehicleCategory = VehicleCategory.CAR,
            seatCapacity = 3,
            availableSeats = 1,
            farePerSeat = 150,
            status = JourneyStatus.PUBLISHED
        ),
        Journey(
            id = "journey-chromepet-guindy",
            publisherId = "user-demo-publisher",
            origin = place("place-chromepet"),
            destination = place("place-guindy"),
            departureAt = Instant.parse("2026-12-22T17:45:00Z"),
            vehicleCategory = VehicleCategory.BUS,
            seatCapacity = 8,
            availableSeats = 5,
            farePerSeat = 100,
            status = JourneyStatus.PUBLISHED
        )
    )

    val bookingRequests: List<BookingRequest> = emptyList()

    fun place(id: String): Place =
        places.first { it.id == id }
}
