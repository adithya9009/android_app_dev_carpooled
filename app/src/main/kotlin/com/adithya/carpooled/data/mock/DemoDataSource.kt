package com.adithya.carpooled.data.mock

import com.adithya.carpooled.domain.model.BookingRequest
import com.adithya.carpooled.domain.model.Journey
import com.adithya.carpooled.domain.model.Place
import com.adithya.carpooled.domain.model.UserProfile
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DemoDataSource(
    users: List<UserProfile> = DemoFixtures.users,
    places: List<Place> = DemoFixtures.places,
    journeys: List<Journey> = DemoFixtures.journeys,
    bookingRequests: List<BookingRequest> = DemoFixtures.bookingRequests
) {
    private val _users = MutableStateFlow(users)
    val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

    private val _places = MutableStateFlow(places)
    val places: StateFlow<List<Place>> = _places.asStateFlow()

    private val _journeys = MutableStateFlow(journeys)
    val journeys: StateFlow<List<Journey>> = _journeys.asStateFlow()

    private val _bookingRequests = MutableStateFlow(bookingRequests)
    val bookingRequests: StateFlow<List<BookingRequest>> = _bookingRequests.asStateFlow()

    private val mutationMutex = Mutex()

    suspend fun <T> atomicMutation(block: () -> T): T =
        mutationMutex.withLock(action = block)

    fun upsertJourney(journey: Journey) {
        _journeys.update { current ->
            val index = current.indexOfFirst { it.id == journey.id }
            if (index == -1) current + journey
            else current.toMutableList().apply { set(index, journey) }
        }
    }

    fun upsertRequest(request: BookingRequest) {
        _bookingRequests.update { current ->
            val index = current.indexOfFirst { it.id == request.id }
            if (index == -1) current + request
            else current.toMutableList().apply { set(index, request) }
        }
    }

    fun publishAcceptedRequest(
        request: BookingRequest,
        journey: Journey
    ) {
        _bookingRequests.update { current ->
            val index = current.indexOfFirst { it.id == request.id }
            if (index == -1) current + request
            else current.toMutableList().apply { set(index, request) }
        }
        upsertJourney(journey)
    }

    fun hasJourneyId(id: String): Boolean =
        _journeys.value.any { it.id == id }

    fun hasRequestId(id: String): Boolean =
        _bookingRequests.value.any { it.id == id }
}

private inline fun <T> MutableStateFlow<List<T>>.update(transform: (List<T>) -> List<T>) {
    while (true) {
        val previous = value
        val next = transform(previous)
        if (compareAndSet(previous, next)) return
    }
}
