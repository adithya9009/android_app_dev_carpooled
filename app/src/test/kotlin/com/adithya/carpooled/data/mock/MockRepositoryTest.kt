package com.adithya.carpooled.data.mock

import com.adithya.carpooled.domain.model.BookingRequestStatus
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.JourneyStatus
import com.adithya.carpooled.domain.model.VehicleCategory
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MockRepositoryTest {
    @Test
    fun appRepositories_publishAndObserveChangesThroughSharedContainer() = runBlocking {
        val journey = Journey(
            id = "journey-container-test",
            publisherId = "user-demo-publisher",
            origin = DemoFixtures.place("place-pallavaram"),
            destination = DemoFixtures.place("place-guindy"),
            departureAt = Instant.parse("2027-02-10T08:00:00Z"),
            vehicleCategory = VehicleCategory.CAR,
            seatCapacity = 2,
            availableSeats = 2,
            status = JourneyStatus.PUBLISHED
        )

        val published = AppRepositories.journeyRepository.publishJourney(journey)

        assertTrue(published.isSuccess)
        assertEquals(journey, AppRepositories.journeyRepository.getJourney(journey.id))
    }

    @Test
    fun mockRepositories_shareTheSameFixtureSource() = runBlocking {
        val source = DemoDataSource()
        val users = MockUserRepository(source)
        val journeys = MockJourneyRepository(source)
        val bookings = MockBookingRepository(source)

        assertEquals(2, users.observeUsers().value.size)
        assertEquals(7, journeys.observePlaces().value.size)
        assertEquals(5, journeys.observeJourneys().value.size)
        assertTrue(bookings.observeRequests().value.isEmpty())
    }

    @Test
    fun journeyRepository_publishesValidJourney() = runBlocking {
        val source = DemoDataSource()
        val repository = MockJourneyRepository(source)
        val journey = Journey(
            id = "journey-test",
            publisherId = "user-demo-publisher",
            origin = DemoFixtures.place("place-pallavaram"),
            destination = DemoFixtures.place("place-guindy"),
            departureAt = Instant.parse("2027-01-10T08:00:00Z"),
            vehicleCategory = VehicleCategory.CAR,
            seatCapacity = 2,
            availableSeats = 2,
            farePerSeat = 100,
            status = JourneyStatus.PUBLISHED
        )

        val result = repository.publishJourney(journey)

        assertTrue(result.isSuccess)
        assertEquals(journey, repository.getJourney(journey.id))
    }

    @Test
    fun bookingRepository_rejectsDuplicatePendingRequest() = runBlocking {
        val source = DemoDataSource()
        val bookings = MockBookingRepository(source)
        val journeyId = "journey-pallavaram-guindy"

        val first = bookings.createRequest(
            journeyId,
            "user-demo-rider",
            Instant.parse("2026-12-06T10:00:00Z")
        )
        val duplicate = bookings.createRequest(
            journeyId,
            "user-demo-rider",
            Instant.parse("2026-12-06T10:05:00Z")
        )

        assertTrue(first.isSuccess)
        assertTrue(duplicate.isFailure)
    }

    @Test
    fun bookingRepository_acceptsRequestAndUpdatesAvailableSeats() = runBlocking {
        val source = DemoDataSource()
        val journeys = MockJourneyRepository(source)
        val bookings = MockBookingRepository(source)
        val journeyId = "journey-pallavaram-guindy"
        val request = bookings.createRequest(
            journeyId,
            "user-demo-rider",
            Instant.parse("2026-12-06T10:00:00Z")
        ).getOrThrow()

        val response = bookings.respondToRequest(
            request.id,
            "user-demo-publisher",
            BookingRequestStatus.ACCEPTED
        )

        assertTrue(response.isSuccess)
        assertEquals(1, journeys.getJourney(journeyId)?.availableSeats)
    }

    @Test
    fun simultaneousDuplicateRequests_onlyOneSucceeds() = runBlocking {
        val source = DemoDataSource()
        val bookings = MockBookingRepository(source)
        val gate = CompletableDeferred<Unit>()

        val results = kotlinx.coroutines.coroutineScope {
            listOf(
                async(Dispatchers.Default) {
                    gate.await()
                    bookings.createRequest(
                        "journey-pallavaram-guindy",
                        "same-rider",
                        Instant.parse("2026-12-06T10:00:00Z"),
                        "request-duplicate"
                    )
                },
                async(Dispatchers.Default) {
                    gate.await()
                    bookings.createRequest(
                        "journey-pallavaram-guindy",
                        "same-rider",
                        Instant.parse("2026-12-06T10:00:00Z"),
                        "request-duplicate"
                    )
                }
            ).also { gate.complete(Unit) }.awaitAll()
        }

        assertEquals(1, results.count { it.isSuccess })
        assertEquals(1, results.count { it.isFailure })
    }

    @Test
    fun duplicateRequestIdIsRejected() = runBlocking {
        val source = DemoDataSource()
        val bookings = MockBookingRepository(source)
        val first = bookings.createRequest(
            "journey-pallavaram-guindy",
            "rider-one",
            Instant.parse("2026-12-06T10:00:00Z"),
            "request-fixed"
        )
        val second = bookings.createRequest(
            "journey-chromepet-guindy",
            "rider-two",
            Instant.parse("2026-12-06T10:10:00Z"),
            "request-fixed"
        )

        assertTrue(first.isSuccess)
        assertTrue(second.isFailure)
    }

    @Test
    fun simultaneousAcceptancesForFinalSeat_onlyOneSucceeds() = runBlocking {
        val source = DemoDataSource()
        val journeyRepository = MockJourneyRepository(source)
        val bookings = MockBookingRepository(source)
        val first = bookings.createRequest(
            "journey-airport-adambakkam",
            "rider-one",
            Instant.parse("2026-12-06T10:00:00Z"),
            "request-seat-one"
        ).getOrThrow()
        val second = bookings.createRequest(
            "journey-airport-adambakkam",
            "rider-two",
            Instant.parse("2026-12-06T10:01:00Z"),
            "request-seat-two"
        ).getOrThrow()
        val gate = CompletableDeferred<Unit>()

        val results = kotlinx.coroutines.coroutineScope {
            listOf(
                async(Dispatchers.Default) {
                    gate.await()
                    bookings.respondToRequest(
                        first.id,
                        "user-demo-publisher",
                        BookingRequestStatus.ACCEPTED
                    )
                },
                async(Dispatchers.Default) {
                    gate.await()
                    bookings.respondToRequest(
                        second.id,
                        "user-demo-publisher",
                        BookingRequestStatus.ACCEPTED
                    )
                }
            ).also { gate.complete(Unit) }.awaitAll()
        }

        assertEquals(1, results.count { it.isSuccess })
        assertEquals(0, journeyRepository.getJourney("journey-airport-adambakkam")?.availableSeats)
    }
}
