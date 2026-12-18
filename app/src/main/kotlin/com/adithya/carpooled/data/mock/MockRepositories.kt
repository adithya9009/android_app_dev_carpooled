package com.adithya.carpooled.data.mock

import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.BookingRequestStatus
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.model.UserProfile
import com.adithya.carpooled.domain.repository.BookingRepository
import com.adithya.carpooled.domain.repository.JourneyRepository
import com.adithya.carpooled.domain.repository.UserRepository
import com.adithya.carpooled.domain.rule.BookingRules
import kotlinx.coroutines.flow.StateFlow
import java.time.Instant
import java.util.UUID

object AppRepositories {
    private val sharedSource = DemoDataSource()
    val userRepository: UserRepository = MockUserRepository(sharedSource)
    val journeyRepository: JourneyRepository = MockJourneyRepository(sharedSource)
    val bookingRepository: BookingRepository = MockBookingRepository(sharedSource)
}

internal class MockUserRepository(
    private val source: DemoDataSource
) : UserRepository {
    override fun observeUsers(): StateFlow<List<UserProfile>> = source.users

    override suspend fun getUser(id: String): UserProfile? =
        source.users.value.firstOrNull { it.id == id }
}

internal class MockJourneyRepository(
    private val source: DemoDataSource
) : JourneyRepository {
    override fun observePlaces(): StateFlow<List<Place>> = source.places

    override fun observeJourneys(): StateFlow<List<Journey>> = source.journeys

    override suspend fun getPlace(id: String): Place? =
        source.places.value.firstOrNull { it.id == id }

    override suspend fun getJourney(id: String): Journey? =
        source.journeys.value.firstOrNull { it.id == id }

    override suspend fun publishJourney(journey: Journey): Result<Journey> {
        return source.atomicMutation {
            if (source.hasJourneyId(journey.id)) {
                Result.failure(IllegalArgumentException("A journey with this ID already exists"))
            } else {
                val validatedOrigin = source.places.value.any { it.id == journey.origin.id }
                val validatedDestination = source.places.value.any { it.id == journey.destination.id }
                if (!validatedOrigin || !validatedDestination) {
                    Result.failure(IllegalArgumentException("Origin and destination must use a demo place"))
                } else if (journey.availableSeats > journey.seatCapacity || journey.availableSeats < 0) {
                    Result.failure(IllegalArgumentException("Available seats are inconsistent with seat capacity"))
                } else {
                    source.upsertJourney(journey)
                    Result.success(journey)
                }
            }
        }
    }
}

internal class MockBookingRepository(
    private val source: DemoDataSource
) : BookingRepository {
    override fun observeRequests(): StateFlow<List<BookingRequest>> = source.bookingRequests

    override suspend fun getRequest(id: String): BookingRequest? =
        source.bookingRequests.value.firstOrNull { it.id == id }

    suspend fun createRequest(
        journeyId: String,
        riderId: String,
        requestedAt: Instant
    ): Result<BookingRequest> =
        createRequest(journeyId, riderId, requestedAt, null)

    override suspend fun createRequest(
        journeyId: String,
        riderId: String,
        requestedAt: Instant,
        requestId: String?
    ): Result<BookingRequest> {
        return source.atomicMutation {
            val journey = source.journeys.value.firstOrNull { it.id == journeyId }
                ?: return@atomicMutation Result.failure(IllegalArgumentException("Journey not found"))

            val violation = BookingRules.canCreateRequest(
                journey = journey,
                riderId = riderId,
                existingRequests = source.bookingRequests.value
            )
            if (violation != null) {
                return@atomicMutation Result.failure(IllegalArgumentException(violation))
            }

            if (requestId != null && requestId.isBlank()) {
                return@atomicMutation Result.failure(IllegalArgumentException("Request ID cannot be blank"))
            }
            val id = requestId ?: "request-${UUID.randomUUID()}"
            if (source.hasRequestId(id)) {
                return@atomicMutation Result.failure(IllegalArgumentException("A request with this ID already exists"))
            }

            val request = BookingRequest(
                id = id,
                journeyId = journeyId,
                riderId = riderId,
                requestedAt = requestedAt,
                status = BookingRequestStatus.PENDING
            )
            source.upsertRequest(request)
            Result.success(request)
        }
    }

    override suspend fun cancelRequest(
        requestId: String,
        riderId: String
    ): Result<BookingRequest> {
        return source.atomicMutation {
            val request = source.bookingRequests.value.firstOrNull { it.id == requestId }
                ?: return@atomicMutation Result.failure(IllegalArgumentException("Request not found"))
            val violation = BookingRules.canCancel(request, riderId)
            if (violation != null) {
                return@atomicMutation Result.failure(IllegalArgumentException(violation))
            }
            val cancelled = request.copy(status = BookingRequestStatus.CANCELLED)
            source.upsertRequest(cancelled)
            Result.success(cancelled)
        }
    }

    override suspend fun respondToRequest(
        requestId: String,
        publisherId: String,
        status: BookingRequestStatus
    ): Result<BookingRequest> {
        return source.atomicMutation {
            val request = source.bookingRequests.value.firstOrNull { it.id == requestId }
                ?: return@atomicMutation Result.failure(IllegalArgumentException("Request not found"))
            val journey = source.journeys.value.firstOrNull { it.id == request.journeyId }
                ?: return@atomicMutation Result.failure(IllegalArgumentException("Journey not found"))
            val violation = BookingRules.canRespond(
                request = request,
                journey = journey,
                publisherId = publisherId,
                status = status,
                existingRequests = source.bookingRequests.value
            )
            if (violation != null) {
                return@atomicMutation Result.failure(IllegalArgumentException(violation))
            }

            val responded = request.copy(status = status)
            if (status == BookingRequestStatus.ACCEPTED) {
                val acceptedCount = source.bookingRequests.value.count {
                    it.journeyId == journey.id &&
                        it.status == BookingRequestStatus.ACCEPTED
                }
                val nextAvailableSeats = journey.availableSeats - 1
                if (acceptedCount >= journey.seatCapacity ||
                    nextAvailableSeats < 0 ||
                    acceptedCount + nextAvailableSeats > journey.seatCapacity
                ) {
                    return@atomicMutation Result.failure(IllegalArgumentException("Journey seat capacity is full"))
                }
                val updatedJourney = journey.copy(availableSeats = nextAvailableSeats)
                source.publishAcceptedRequest(responded, updatedJourney)
            } else {
                source.upsertRequest(responded)
            }
            Result.success(responded)
        }
    }
}
