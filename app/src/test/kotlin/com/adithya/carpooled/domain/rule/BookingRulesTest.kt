package com.adithya.carpooled.domain.rule

import com.adithya.carpooled.data.mock.DemoFixtures
import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.BookingRequestStatus
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class BookingRulesTest {
    @Test
    fun publisherCannotRequestOwnJourney() {
        val journey = DemoFixtures.journeys.first()

        val violation = BookingRules.canCreateRequest(
            journey,
            journey.publisherId,
            emptyList()
        )

        assertNotNull(violation)
    }

    @Test
    fun duplicateActiveRequestIsRejected() {
        val journey = DemoFixtures.journeys.first()
        val existing = BookingRequest(
            id = "request-existing",
            journeyId = journey.id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:00:00Z"),
            status = BookingRequestStatus.PENDING
        )

        val violation = BookingRules.canCreateRequest(
            journey,
            "user-demo-rider",
            listOf(existing)
        )

        assertNotNull(violation)
    }

    @Test
    fun acceptedRequestIsStillActive() {
        val journey = DemoFixtures.journeys.first()
        val existing = BookingRequest(
            id = "request-existing",
            journeyId = journey.id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:00:00Z"),
            status = BookingRequestStatus.ACCEPTED
        )

        val violation = BookingRules.canCreateRequest(
            journey,
            "user-demo-rider",
            listOf(existing)
        )

        assertNotNull(violation)
    }

    @Test
    fun acceptedRequestCannotExceedCapacity() {
        val journey = DemoFixtures.journeys.first().copy(seatCapacity = 1, availableSeats = 1)
        val existing = BookingRequest(
            id = "request-existing",
            journeyId = journey.id,
            riderId = "another-rider",
            requestedAt = Instant.parse("2026-12-06T10:00:00Z"),
            status = BookingRequestStatus.ACCEPTED
        )
        val pending = BookingRequest(
            id = "request-pending",
            journeyId = journey.id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:05:00Z"),
            status = BookingRequestStatus.PENDING
        )

        val violation = BookingRules.canRespond(
            pending,
            journey,
            journey.publisherId,
            BookingRequestStatus.ACCEPTED,
            listOf(existing, pending)
        )

        assertNotNull(violation)
    }

    @Test
    fun onlyPublisherAndPendingRequestCanAccept() {
        val journey = DemoFixtures.journeys.first()
        val pending = BookingRequest(
            id = "request-pending",
            journeyId = journey.id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:05:00Z"),
            status = BookingRequestStatus.PENDING
        )

        assertNotNull(
            BookingRules.canRespond(
                pending,
                journey,
                "wrong-publisher",
                BookingRequestStatus.ACCEPTED,
                listOf(pending)
            )
        )
        assertNull(
            BookingRules.canRespond(
                pending,
                journey,
                journey.publisherId,
                BookingRequestStatus.ACCEPTED,
                listOf(pending)
            )
        )
    }

    @Test
    fun onlyRequestingRiderCanCancelPendingRequest() {
        val pending = BookingRequest(
            id = "request-pending",
            journeyId = DemoFixtures.journeys.first().id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:05:00Z"),
            status = BookingRequestStatus.PENDING
        )

        assertNull(BookingRules.canCancel(pending, "user-demo-rider"))
        assertNotNull(BookingRules.canCancel(pending, "wrong-rider"))
    }

    @Test
    fun publisherCanDeclinePendingRequestWithoutChangingCapacity() {
        val journey = DemoFixtures.journeys.first()
        val pending = BookingRequest(
            id = "request-pending",
            journeyId = journey.id,
            riderId = "user-demo-rider",
            requestedAt = Instant.parse("2026-12-06T10:05:00Z"),
            status = BookingRequestStatus.PENDING
        )

        assertNull(
            BookingRules.canRespond(
                pending,
                journey,
                journey.publisherId,
                BookingRequestStatus.DECLINED,
                listOf(pending)
            )
        )
        assertEquals(2, journey.availableSeats)
    }
}
